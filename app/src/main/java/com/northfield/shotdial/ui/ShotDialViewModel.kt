package com.northfield.shotdial.ui

import android.app.Activity
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.northfield.shotdial.ShotDialApp
import com.northfield.shotdial.data.ai.BagLabelScannerRepository
import com.northfield.shotdial.data.billing.EntitlementRepository
import com.northfield.shotdial.data.export.PdfSopExporter
import com.northfield.shotdial.data.prefs.ThemeMode
import com.northfield.shotdial.data.prefs.UserPreferences
import com.northfield.shotdial.data.prefs.UserPreferencesStore
import com.northfield.shotdial.data.repository.ShotDialRepository
import com.northfield.shotdial.data.sync.CloudSyncRepository
import com.northfield.shotdial.data.sync.CloudSyncStatus
import com.northfield.shotdial.domain.engine.DialAdjustmentAdvice
import com.northfield.shotdial.domain.engine.ExtractionEngine
import com.northfield.shotdial.domain.engine.GrinderEngine
import com.northfield.shotdial.domain.export.ShotExportCodec
import com.northfield.shotdial.domain.model.BagScanResult
import com.northfield.shotdial.domain.model.BillingPlan
import com.northfield.shotdial.domain.model.BrewMethod
import com.northfield.shotdial.domain.model.CoffeeBean
import com.northfield.shotdial.domain.model.EntitlementState
import com.northfield.shotdial.domain.model.GrinderProfile
import com.northfield.shotdial.domain.model.RoastLevel
import com.northfield.shotdial.domain.model.ShotLog
import com.northfield.shotdial.domain.model.TimerPhase
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.OutputStream
import java.time.LocalDate
import java.util.UUID

enum class HudStation {
    TIMER,
    COMPASS,
    GRINDER,
    VAULT,
}

data class TimerState(
    val elapsedMillis: Long = 0L,
    val phase: TimerPhase = TimerPhase.IDLE,
    val preInfusionEndSeconds: Double = 0.0,
    val firstDropSeconds: Double = 0.0,
    val doseGrams: Double = 18.0,
    val targetYieldGrams: Double = 38.0,
    val waterTempCelsius: Int = 93,
    val lastHapticCuePhase: TimerPhase = TimerPhase.IDLE,
) {
    val elapsedSeconds: Double
        get() = elapsedMillis / 1000.0
}

data class CompassUiState(
    val compassX: Float = -0.08f,
    val compassY: Float = 0.04f,
    val doseGrams: Double = 18.0,
    val yieldGrams: Double = 38.0,
    val tdsPercent: Double = 9.4,
    val eyPercent: Double = 19.84,
    val brewRatio: Double = 2.11,
    val advice: DialAdjustmentAdvice = ExtractionEngine.assessExtraction(BrewMethod.ESPRESSO, -0.08f, 0.04f),
)

data class BagScannerState(
    val isScanning: Boolean = false,
    val lastScan: BagScanResult? = null,
    val errorMessage: String? = null,
)

data class ShotDialUiState(
    val station: HudStation = HudStation.TIMER,
    val beans: List<CoffeeBean> = emptyList(),
    val grinders: List<GrinderProfile> = emptyList(),
    val shots: List<ShotLog> = emptyList(),
    val preferences: UserPreferences = UserPreferences(),
    val entitlement: EntitlementState = EntitlementState(),
    val cloudSync: CloudSyncStatus = CloudSyncStatus(),
    val timer: TimerState = TimerState(),
    val compass: CompassUiState = CompassUiState(),
    val bagScanner: BagScannerState = BagScannerState(),
    val compareGrinderId: String? = null,
    val statusBanner: String? = null,
    val showPaywallSheet: Boolean = false,
    val showSettingsSheet: Boolean = false,
) {
    val activeBean: CoffeeBean?
        get() = beans.firstOrNull { it.isActive } ?: beans.firstOrNull()

    val activeGrinder: GrinderProfile?
        get() = grinders.firstOrNull { it.isActive } ?: grinders.firstOrNull()

    val activeGrinderMicrons: Int
        get() = activeGrinder?.let { GrinderEngine.clicksToMicrons(it, it.currentClick) } ?: 270
}

private data class TransientHudState(
    val station: HudStation = HudStation.TIMER,
    val timer: TimerState = TimerState(),
    val compass: CompassUiState = CompassUiState(),
    val bagScanner: BagScannerState = BagScannerState(),
    val compareGrinderId: String? = null,
    val statusBanner: String? = null,
    val showPaywallSheet: Boolean = false,
    val showSettingsSheet: Boolean = false,
)

class ShotDialViewModel(
    private val repository: ShotDialRepository,
    private val prefsStore: UserPreferencesStore,
    private val entitlementRepository: EntitlementRepository,
    private val scannerRepository: BagLabelScannerRepository,
    private val cloudSyncRepository: CloudSyncRepository,
    private val pdfSopExporter: PdfSopExporter,
    private val nowProvider: () -> Long = { System.currentTimeMillis() },
) : ViewModel() {

    private val transient = MutableStateFlow(TransientHudState())
    private var timerJob: Job? = null

    val uiState: StateFlow<ShotDialUiState> = combine(
        combine(
            repository.beansFlow,
            repository.grindersFlow,
            repository.shotsFlow,
            prefsStore.preferencesFlow,
        ) { beans, grinders, shots, prefs ->
            Quad(beans, grinders, shots, prefs)
        },
        entitlementRepository.state,
        cloudSyncRepository.status,
        transient,
    ) { core, entitlement, sync, local ->
        val beans = core.a
        val grinders = core.b
        val shots = core.c
        val prefs = core.d
        val compareId = local.compareGrinderId ?: grinders.firstOrNull { !it.isActive }?.id ?: grinders.firstOrNull()?.id
        ShotDialUiState(
            station = local.station,
            beans = beans,
            grinders = grinders,
            shots = shots,
            preferences = prefs,
            entitlement = entitlement,
            cloudSync = sync,
            timer = local.timer,
            compass = local.compass,
            bagScanner = local.bagScanner,
            compareGrinderId = compareId,
            statusBanner = local.statusBanner,
            showPaywallSheet = local.showPaywallSheet,
            showSettingsSheet = local.showSettingsSheet,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = ShotDialUiState(),
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun handleLaunchAction(action: String?) {
        when (action) {
            "com.northfield.shotdial.INSTANT_TIMER" -> {
                selectStation(HudStation.TIMER)
                setBrewMethod(BrewMethod.ESPRESSO)
                if (!transient.value.timer.phase.isRunning) {
                    toggleTimer()
                }
            }
            "com.northfield.shotdial.OPEN_COMPASS" -> {
                selectStation(HudStation.COMPASS)
            }
        }
    }

    fun selectStation(station: HudStation) {
        transient.update { it.copy(station = station) }
    }

    fun setBrewMethod(method: BrewMethod) {
        viewModelScope.launch {
            prefsStore.setActiveMethod(method)
        }
        val defaultDose = if (method == BrewMethod.ESPRESSO) 18.0 else 15.0
        val defaultYield = if (method == BrewMethod.ESPRESSO) 38.0 else 250.0
        val defaultTds = if (method == BrewMethod.ESPRESSO) 9.4 else 1.36
        transient.update { state ->
            val ey = ExtractionEngine.calculateExtractionYield(defaultTds, defaultYield, defaultDose)
            val ratio = ExtractionEngine.calculateBrewRatio(defaultYield, defaultDose)
            val pt = ExtractionEngine.compassCoordinatesFromMetrics(method, ey, defaultTds)
            state.copy(
                timer = state.timer.copy(
                    doseGrams = defaultDose,
                    targetYieldGrams = defaultYield,
                    elapsedMillis = 0L,
                    phase = TimerPhase.IDLE,
                ),
                compass = CompassUiState(
                    compassX = pt.x,
                    compassY = pt.y,
                    doseGrams = defaultDose,
                    yieldGrams = defaultYield,
                    tdsPercent = defaultTds,
                    eyPercent = ey,
                    brewRatio = ratio,
                    advice = ExtractionEngine.assessExtraction(method, pt.x, pt.y),
                ),
            )
        }
        timerJob?.cancel()
    }

    fun adjustTimerDose(delta: Double) {
        transient.update { state ->
            val next = (state.timer.doseGrams + delta).coerceIn(5.0, 60.0)
            state.copy(timer = state.timer.copy(doseGrams = ((next * 10.0).toInt()) / 10.0))
        }
    }

    fun adjustTimerTargetYield(delta: Double) {
        transient.update { state ->
            val next = (state.timer.targetYieldGrams + delta).coerceIn(10.0, 1000.0)
            state.copy(timer = state.timer.copy(targetYieldGrams = ((next * 10.0).toInt()) / 10.0))
        }
    }

    fun adjustWaterTemp(delta: Int) {
        transient.update { state ->
            val next = (state.timer.waterTempCelsius + delta).coerceIn(80, 100)
            state.copy(timer = state.timer.copy(waterTempCelsius = next))
        }
    }

    fun toggleTimer() {
        val current = transient.value.timer
        if (current.phase.isRunning) {
            timerJob?.cancel()
            transient.update { it.copy(timer = it.timer.copy(phase = TimerPhase.COMPLETE)) }
            return
        }

        val method = uiState.value.preferences.activeMethod
        val initialPhase = if (method == BrewMethod.ESPRESSO) TimerPhase.PRE_INFUSION else TimerPhase.BLOOM
        val startOffset = if (current.phase == TimerPhase.COMPLETE) 0L else current.elapsedMillis
        val startedAt = nowProvider() - startOffset

        transient.update {
            it.copy(
                timer = it.timer.copy(
                    elapsedMillis = startOffset,
                    phase = initialPhase,
                    lastHapticCuePhase = initialPhase,
                ),
            )
        }

        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                val elapsed = (nowProvider() - startedAt).coerceAtLeast(0L)
                val sec = elapsed / 1000.0
                val activeMethod = uiState.value.preferences.activeMethod
                val nextPhase = autoStageForElapsed(activeMethod, sec, transient.value.timer)
                transient.update { st ->
                    st.copy(
                        timer = st.timer.copy(
                            elapsedMillis = elapsed,
                            phase = nextPhase,
                        ),
                    )
                }
                delay(50L)
            }
        }
    }

    fun markTimerStage() {
        val method = uiState.value.preferences.activeMethod
        val current = transient.value.timer
        if (!current.phase.isRunning) return
        val sec = current.elapsedSeconds
        val updated = if (method == BrewMethod.ESPRESSO) {
            when (current.phase) {
                TimerPhase.PRE_INFUSION, TimerPhase.RAMP -> current.copy(
                    preInfusionEndSeconds = sec,
                    firstDropSeconds = sec,
                    phase = TimerPhase.FIRST_DROP,
                    lastHapticCuePhase = TimerPhase.FIRST_DROP,
                )
                else -> current.copy(
                    phase = TimerPhase.PULL,
                    lastHapticCuePhase = TimerPhase.PULL,
                )
            }
        } else {
            val next = when (current.phase) {
                TimerPhase.BLOOM -> TimerPhase.POUR_PULSE_1
                TimerPhase.POUR_PULSE_1 -> TimerPhase.POUR_PULSE_2
                else -> TimerPhase.DRAWDOWN
            }
            current.copy(phase = next, lastHapticCuePhase = next)
        }
        transient.update { it.copy(timer = updated) }
    }

    fun resetTimer() {
        timerJob?.cancel()
        transient.update {
            it.copy(
                timer = it.timer.copy(
                    elapsedMillis = 0L,
                    phase = TimerPhase.IDLE,
                    preInfusionEndSeconds = 0.0,
                    firstDropSeconds = 0.0,
                    lastHapticCuePhase = TimerPhase.IDLE,
                ),
            )
        }
    }

    fun logCurrentShotAndOpenCompass(tdsOverride: Double? = null, rating: Int = 4, notes: String = "") {
        timerJob?.cancel()
        val state = uiState.value
        val bean = state.activeBean
        val grinder = state.activeGrinder
        val method = state.preferences.activeMethod
        val timeSec = state.timer.elapsedSeconds.coerceAtLeast(1.0)
        val dose = state.timer.doseGrams
        val yieldG = state.timer.targetYieldGrams
        val ratio = ExtractionEngine.calculateBrewRatio(yieldG, dose)
        val tds = tdsOverride ?: if (method == BrewMethod.ESPRESSO) 9.4 else 1.36
        val ey = ExtractionEngine.calculateExtractionYield(tds, yieldG, dose)
        val pt = ExtractionEngine.compassCoordinatesFromMetrics(method, ey, tds)
        val advice = ExtractionEngine.assessExtraction(method, pt.x, pt.y)

        if (bean != null && grinder != null) {
            val shot = ShotLog(
                id = "shot_${UUID.randomUUID().toString().take(8)}",
                beanId = bean.id,
                grinderId = grinder.id,
                method = method,
                doseGrams = dose,
                yieldGrams = yieldG,
                brewTimeSeconds = ((timeSec * 10.0).toInt()) / 10.0,
                preInfusionSeconds = state.timer.preInfusionEndSeconds,
                firstDropSeconds = state.timer.firstDropSeconds,
                tdsPercent = tds,
                extractionYieldPercent = ey,
                brewRatio = ratio,
                compassX = pt.x,
                compassY = pt.y,
                grinderClick = grinder.currentClick,
                grinderMicrons = GrinderEngine.clicksToMicrons(grinder, grinder.currentClick),
                waterTempCelsius = state.timer.waterTempCelsius,
                rating = rating.coerceIn(1, 5),
                notes = notes,
                timestampMillis = nowProvider(),
            )
            viewModelScope.launch { repository.saveShot(shot) }
        }

        transient.update {
            it.copy(
                station = HudStation.COMPASS,
                timer = it.timer.copy(phase = TimerPhase.COMPLETE),
                compass = CompassUiState(
                    compassX = pt.x,
                    compassY = pt.y,
                    doseGrams = dose,
                    yieldGrams = yieldG,
                    tdsPercent = tds,
                    eyPercent = ey,
                    brewRatio = ratio,
                    advice = advice,
                ),
                statusBanner = "Logged ${String.format(java.util.Locale.US, "%.1f", timeSec)}s shot · EY ${ey}%",
            )
        }
    }

    fun updateCompassMetrics(doseGrams: Double, yieldGrams: Double, tdsPercent: Double) {
        val method = uiState.value.preferences.activeMethod
        val ey = ExtractionEngine.calculateExtractionYield(tdsPercent, yieldGrams, doseGrams)
        val ratio = ExtractionEngine.calculateBrewRatio(yieldGrams, doseGrams)
        val pt = ExtractionEngine.compassCoordinatesFromMetrics(method, ey, tdsPercent)
        val advice = ExtractionEngine.assessExtraction(method, pt.x, pt.y)
        transient.update {
            it.copy(
                compass = CompassUiState(
                    compassX = pt.x,
                    compassY = pt.y,
                    doseGrams = doseGrams,
                    yieldGrams = yieldGrams,
                    tdsPercent = tdsPercent,
                    eyPercent = ey,
                    brewRatio = ratio,
                    advice = advice,
                ),
            )
        }
    }

    fun updateCompassTap(x: Float, y: Float) {
        val method = uiState.value.preferences.activeMethod
        val clampedX = x.coerceIn(-1f, 1f)
        val clampedY = y.coerceIn(-1f, 1f)
        val advice = ExtractionEngine.assessExtraction(method, clampedX, clampedY)
        transient.update {
            it.copy(
                compass = it.compass.copy(
                    compassX = clampedX,
                    compassY = clampedY,
                    advice = advice,
                ),
            )
        }
    }

    fun selectGrinder(grinderId: String) {
        viewModelScope.launch {
            repository.selectActiveGrinder(grinderId)
        }
    }

    fun selectCompareGrinder(grinderId: String) {
        transient.update { it.copy(compareGrinderId = grinderId) }
    }

    fun stepGrinderClick(delta: Float) {
        val grinder = uiState.value.activeGrinder ?: return
        val step = if (grinder.isStepless) delta * 0.5f else delta
        val next = (grinder.currentClick + step).coerceIn(grinder.minClick, grinder.maxClick)
        val rounded = if (grinder.isStepless) ((next * 2f).toInt() / 2f) else next.toInt().toFloat()
        viewModelScope.launch {
            repository.updateGrinderClick(grinder.id, rounded)
        }
    }

    fun setGrinderClickExact(click: Float) {
        val grinder = uiState.value.activeGrinder ?: return
        val clamped = click.coerceIn(grinder.minClick, grinder.maxClick)
        val snapped = if (grinder.isStepless) ((clamped * 2f).toInt() / 2f) else clamped.toInt().toFloat()
        viewModelScope.launch {
            repository.updateGrinderClick(grinder.id, snapped)
        }
    }

    fun applyMicronDeltaToActiveGrinder(deltaMicrons: Int) {
        val grinder = uiState.value.activeGrinder ?: return
        val currentMicrons = GrinderEngine.clicksToMicrons(grinder, grinder.currentClick)
        val nextClick = GrinderEngine.micronsToClicks(grinder, currentMicrons + deltaMicrons)
        viewModelScope.launch {
            repository.updateGrinderClick(grinder.id, nextClick)
        }
        transient.update {
            it.copy(statusBanner = "${grinder.name} dialed to $nextClick clicks (${currentMicrons + deltaMicrons} µm)")
        }
    }

    fun selectBean(beanId: String) {
        viewModelScope.launch {
            repository.selectActiveBean(beanId)
        }
    }

    fun saveBean(
        name: String,
        roaster: String,
        origin: String,
        process: String,
        roastLevel: RoastLevel,
        roastDaysAgo: Int,
        altitudeMeters: Int,
        tastingNotes: String,
        recommendedMicrons: Int,
        activateImmediately: Boolean = true,
    ) {
        if (name.isBlank()) return
        val today = LocalDate.now().toEpochDay()
        val bean = CoffeeBean(
            id = "bean_${UUID.randomUUID().toString().take(8)}",
            name = name.trim(),
            roaster = roaster.trim().ifBlank { "House Roaster" },
            origin = origin.trim().ifBlank { "Single Origin" },
            process = process.trim().ifBlank { "Washed" },
            roastDateEpochDays = today - roastDaysAgo.coerceIn(0, 120).toLong(),
            altitudeMeters = altitudeMeters.coerceIn(400, 2800),
            tastingNotes = tastingNotes.trim(),
            roastLevel = roastLevel,
            recommendedMicrons = recommendedMicrons.coerceIn(180, 1100),
            isActive = activateImmediately,
            updatedAtMillis = nowProvider(),
        )
        viewModelScope.launch {
            repository.saveBean(bean)
        }
        transient.update { it.copy(statusBanner = "Saved ${bean.name} to Vault") }
    }

    fun deleteBean(beanId: String) {
        viewModelScope.launch {
            repository.deleteBean(beanId)
        }
    }

    fun deleteShot(shotId: String) {
        viewModelScope.launch {
            repository.deleteShot(shotId)
        }
    }

    fun scanBagImage(uri: Uri) {
        if (!uiState.value.entitlement.isProUnlocked) {
            openPaywall()
            return
        }
        transient.update {
            it.copy(bagScanner = BagScannerState(isScanning = true, errorMessage = null))
        }
        viewModelScope.launch {
            val result = scannerRepository.scanBagLabel(uri)
            result.onSuccess { scan ->
                transient.update {
                    it.copy(bagScanner = BagScannerState(isScanning = false, lastScan = scan))
                }
            }.onFailure { err ->
                transient.update {
                    it.copy(
                        bagScanner = BagScannerState(
                            isScanning = false,
                            errorMessage = err.message ?: "Failed to parse coffee bag label.",
                        ),
                    )
                }
            }
        }
    }

    fun runPreviewBagScan() {
        if (!uiState.value.entitlement.isProUnlocked) {
            openPaywall()
            return
        }
        val scan = scannerRepository.previewSampleScan()
        transient.update {
            it.copy(bagScanner = BagScannerState(isScanning = false, lastScan = scan))
        }
    }

    fun saveScannedBagToVault(scan: BagScanResult) {
        val parsedDate = runCatching { LocalDate.parse(scan.roastDateIso) }.getOrElse { LocalDate.now().minusDays(7) }
        val daysAgo = (LocalDate.now().toEpochDay() - parsedDate.toEpochDay()).toInt().coerceIn(0, 120)
        val roast = RoastLevel.entries.firstOrNull { it.name == scan.roastLevel.uppercase() } ?: RoastLevel.MEDIUM_LIGHT
        saveBean(
            name = scan.beanName,
            roaster = scan.roaster,
            origin = scan.origin,
            process = scan.process,
            roastLevel = roast,
            roastDaysAgo = daysAgo,
            altitudeMeters = scan.altitudeMeters,
            tastingNotes = scan.tastingNotes,
            recommendedMicrons = scan.recommendedMicrons,
            activateImmediately = true,
        )
        transient.update { it.copy(bagScanner = BagScannerState()) }
    }

    fun dismissScanResult() {
        transient.update { it.copy(bagScanner = BagScannerState()) }
    }

    fun buildCsvExport(): String {
        val s = uiState.value
        return ShotExportCodec.exportShotsToCsv(
            shots = s.shots,
            beansById = s.beans.associateBy { it.id },
            grindersById = s.grinders.associateBy { it.id },
        )
    }

    fun buildBackupJsonExport(): String {
        val s = uiState.value
        return ShotExportCodec.exportBackupJson(s.beans, s.grinders, s.shots, nowProvider())
    }

    fun buildActiveMarkdownCard(): String {
        val s = uiState.value
        val bean = s.activeBean ?: return ""
        val grinder = s.activeGrinder ?: return ""
        val latest = s.shots.firstOrNull { it.beanId == bean.id }
        return ShotExportCodec.exportDialInCardMarkdown(bean, grinder, latest)
    }

    fun importBackupJson(rawJson: String) {
        ShotExportCodec.importBackupJson(rawJson).onSuccess { backup ->
            viewModelScope.launch {
                repository.importBackup(backup)
            }
            transient.update {
                it.copy(statusBanner = "Imported ${backup.beans.size} beans & ${backup.shots.size} shots")
            }
        }.onFailure { err ->
            transient.update {
                it.copy(statusBanner = err.message ?: "Invalid ShotDial backup JSON")
            }
        }
    }

    fun exportSopPdf(outputStream: OutputStream) {
        val s = uiState.value
        val bean = s.activeBean ?: return
        val grinder = s.activeGrinder ?: return
        val beanShots = s.shots.filter { it.beanId == bean.id }
        val age = (LocalDate.now().toEpochDay() - bean.roastDateEpochDays).toInt().coerceAtLeast(0)
        viewModelScope.launch {
            pdfSopExporter.writeSopPdf(outputStream, bean, grinder, beanShots, age)
                .onSuccess {
                    transient.update { it.copy(statusBanner = "Saved Cafe SOP PDF for ${bean.name}") }
                }
                .onFailure { err ->
                    transient.update { it.copy(statusBanner = err.message ?: "PDF export failed") }
                }
        }
    }

    fun openPaywall() {
        transient.update { it.copy(showPaywallSheet = true) }
    }

    fun closePaywall() {
        transient.update { it.copy(showPaywallSheet = false) }
        entitlementRepository.clearMessage()
    }

    fun openSettings() {
        transient.update { it.copy(showSettingsSheet = true) }
    }

    fun closeSettings() {
        transient.update { it.copy(showSettingsSheet = false) }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { prefsStore.setThemeMode(mode) }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch { prefsStore.setDynamicColor(enabled) }
    }

    fun setAutoHaptics(enabled: Boolean) {
        viewModelScope.launch { prefsStore.setAutoHaptics(enabled) }
    }

    fun setPreviewProEnabled(enabled: Boolean) {
        viewModelScope.launch { entitlementRepository.setPreviewProEnabled(enabled) }
    }

    fun launchPurchase(activity: Activity, plan: BillingPlan) {
        entitlementRepository.launchPurchase(activity, plan)
    }

    fun restorePurchases() {
        entitlementRepository.restorePurchases()
    }

    fun refreshPurchases() {
        entitlementRepository.refreshPurchases()
    }

    fun signInWithGoogle(activity: Activity) {
        viewModelScope.launch {
            cloudSyncRepository.signInWithGoogle(activity)
        }
    }

    fun signOutCloud() {
        cloudSyncRepository.signOut()
    }

    fun syncCloudNow() {
        val s = uiState.value
        if (!s.entitlement.isProUnlocked) {
            openPaywall()
            return
        }
        viewModelScope.launch {
            cloudSyncRepository.syncRecordsToFirestore(s.beans, s.grinders, s.shots)
        }
    }

    fun clearBanner() {
        transient.update { it.copy(statusBanner = null) }
    }

    private fun autoStageForElapsed(method: BrewMethod, sec: Double, timer: TimerState): TimerPhase {
        return if (method == BrewMethod.ESPRESSO) {
            when {
                sec < 5.0 -> TimerPhase.PRE_INFUSION
                sec < 9.0 -> TimerPhase.RAMP
                timer.firstDropSeconds > 0.0 && sec < timer.firstDropSeconds + 2.0 -> TimerPhase.FIRST_DROP
                else -> TimerPhase.PULL
            }
        } else {
            when {
                sec < 45.0 -> TimerPhase.BLOOM
                sec < 90.0 -> TimerPhase.POUR_PULSE_1
                sec < 135.0 -> TimerPhase.POUR_PULSE_2
                else -> TimerPhase.DRAWDOWN
            }
        }
    }

    class Factory(private val app: ShotDialApp) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ShotDialViewModel(
                repository = app.repository,
                prefsStore = app.preferencesStore,
                entitlementRepository = app.entitlementRepository,
                scannerRepository = app.scannerRepository,
                cloudSyncRepository = app.cloudSyncRepository,
                pdfSopExporter = app.pdfSopExporter,
            ) as T
        }
    }
}

private data class Quad<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)
