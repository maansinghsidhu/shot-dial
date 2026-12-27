package com.northfield.shotdial.ui

import android.app.Activity
import android.content.Context
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.shotdial.domain.export.ShotExportCodec
import com.northfield.shotdial.ui.components.CircularDialDock
import com.northfield.shotdial.ui.components.TelemetryHudHeader
import com.northfield.shotdial.ui.screens.CompassScreen
import com.northfield.shotdial.ui.screens.GrinderScreen
import com.northfield.shotdial.ui.screens.ProStudioSheet
import com.northfield.shotdial.ui.screens.SettingsSyncSheet
import com.northfield.shotdial.ui.screens.TimerHudScreen
import com.northfield.shotdial.ui.screens.VaultActions
import com.northfield.shotdial.ui.screens.VaultScreen
import com.northfield.shotdial.ui.theme.ShotDialTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream
import java.io.InputStream

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun ShotDialRoot(viewModel: ShotDialViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val activity = context as? Activity
    val snackbarHostState = remember { SnackbarHostState() }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refreshPurchases()
    }

    LaunchedEffect(uiState.statusBanner) {
        val msg = uiState.statusBanner ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearBanner()
    }

    BackHandler(enabled = uiState.showPaywallSheet || uiState.showSettingsSheet || uiState.station != HudStation.TIMER) {
        when {
            uiState.showPaywallSheet -> viewModel.closePaywall()
            uiState.showSettingsSheet -> viewModel.closeSettings()
            else -> viewModel.selectStation(HudStation.TIMER)
        }
    }

    val ioLaunchers = rememberIoLaunchers(context = context, viewModel = viewModel)

    ShotDialTheme(
        themeMode = uiState.preferences.themeMode,
        useDynamicColor = uiState.preferences.useDynamicColor,
    ) {
        Box(modifier = Modifier.fillMaxSize().semantics { testTagsAsResourceId = true }) {
            when {
                uiState.showPaywallSheet -> ProStudioSheet(
                    entitlement = uiState.entitlement,
                    onSelectPlan = { plan -> activity?.let { viewModel.launchPurchase(it, plan) } },
                    onRestorePurchases = viewModel::restorePurchases,
                    onTogglePreviewPro = viewModel::setPreviewProEnabled,
                    onDismiss = viewModel::closePaywall,
                )
                uiState.showSettingsSheet -> SettingsSyncSheet(
                    uiState = uiState,
                    onSetThemeMode = viewModel::setThemeMode,
                    onSetDynamicColor = viewModel::setDynamicColor,
                    onSetAutoHaptics = viewModel::setAutoHaptics,
                    onGoogleSignIn = { activity?.let { viewModel.signInWithGoogle(it) } },
                    onSignOut = viewModel::signOutCloud,
                    onSyncNow = viewModel::syncCloudNow,
                    onDismiss = viewModel::closeSettings,
                )
                else -> MainHudScaffold(
                    uiState = uiState,
                    viewModel = viewModel,
                    snackbarHostState = snackbarHostState,
                    ioLaunchers = ioLaunchers,
                    context = context,
                )
            }
        }
    }
}

@Composable
private fun MainHudScaffold(
    uiState: ShotDialUiState,
    viewModel: ShotDialViewModel,
    snackbarHostState: SnackbarHostState,
    ioLaunchers: IoLaunchers,
    context: Context,
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            TelemetryHudHeader(
                activeBean = uiState.activeBean,
                activeGrinder = uiState.activeGrinder,
                activeMicrons = uiState.activeGrinderMicrons,
                isProUnlocked = uiState.entitlement.isProUnlocked,
                onOpenPaywall = viewModel::openPaywall,
                onOpenSettings = viewModel::openSettings,
                onBeanTap = { viewModel.selectStation(HudStation.VAULT) },
                onGrinderTap = { viewModel.selectStation(HudStation.GRINDER) },
            )
            Box(modifier = Modifier.weight(1f)) {
                StationViewport(
                    uiState = uiState,
                    viewModel = viewModel,
                    ioLaunchers = ioLaunchers,
                    context = context,
                )
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.align(Alignment.BottomCenter),
                )
            }
            CircularDialDock(selectedStation = uiState.station, onSelectStation = viewModel::selectStation)
        }
    }
}

@Composable
private fun rememberIoLaunchers(context: Context, viewModel: ShotDialViewModel): IoLaunchers {
    val scope = rememberCoroutineScope()
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) viewModel.scanBagImage(uri)
    }
    val csvExporter = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        if (uri != null) {
            scope.launch(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openOutputStream(uri)?.use {
                        it.write(viewModel.buildCsvExport().toByteArray(Charsets.UTF_8))
                    }
                }
            }
        }
    }
    val jsonExporter = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            scope.launch(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openOutputStream(uri)?.use {
                        it.write(viewModel.buildBackupJsonExport().toByteArray(Charsets.UTF_8))
                    }
                }
            }
        }
    }
    val jsonImporter = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        val payload = readBoundedUtf8(input, ShotExportCodec.MAX_IMPORT_BYTES)
                        viewModel.importBackupJson(payload)
                    }
                }
            }
        }
    }
    val pdfExporter = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.let { viewModel.exportSopPdf(it) }
            }
        }
    }
    return remember {
        IoLaunchers(
            launchPhoto = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
            launchCsv = { csvExporter.launch("shotdial-shots.csv") },
            launchJsonExport = { jsonExporter.launch("shotdial-backup.json") },
            launchJsonImport = { jsonImporter.launch(arrayOf("application/json", "text/plain")) },
            launchPdf = { pdfExporter.launch("shotdial-barista-sop.pdf") },
        )
    }
}

private data class IoLaunchers(
    val launchPhoto: () -> Unit,
    val launchCsv: () -> Unit,
    val launchJsonExport: () -> Unit,
    val launchJsonImport: () -> Unit,
    val launchPdf: () -> Unit,
)

private fun readBoundedUtf8(input: InputStream, maxBytes: Int): String {
    val out = ByteArrayOutputStream()
    val buf = ByteArray(4096)
    var total = 0
    while (total <= maxBytes) {
        val read = input.read(buf)
        if (read == -1) break
        total += read
        if (total > maxBytes) return ""
        out.write(buf, 0, read)
    }
    return out.toByteArray().toString(Charsets.UTF_8)
}

@Composable
private fun StationViewport(
    uiState: ShotDialUiState,
    viewModel: ShotDialViewModel,
    ioLaunchers: IoLaunchers,
    context: Context,
) {
    Crossfade(targetState = uiState.station, label = "hudStation") { station ->
        when (station) {
            HudStation.TIMER -> TimerHudScreen(
                uiState = uiState,
                onSelectMethod = viewModel::setBrewMethod,
                onToggleTimer = viewModel::toggleTimer,
                onMarkStage = viewModel::markTimerStage,
                onResetTimer = viewModel::resetTimer,
                onAdjustDose = viewModel::adjustTimerDose,
                onAdjustYield = viewModel::adjustTimerTargetYield,
                onAdjustTemp = viewModel::adjustWaterTemp,
                onLogShot = { viewModel.logCurrentShotAndOpenCompass() },
            )
            HudStation.COMPASS -> CompassScreen(
                uiState = uiState,
                onCompassTap = viewModel::updateCompassTap,
                onUpdateMetrics = viewModel::updateCompassMetrics,
                onApplyMicronDelta = viewModel::applyMicronDeltaToActiveGrinder,
            )
            HudStation.GRINDER -> GrinderScreen(
                uiState = uiState,
                onSelectGrinder = viewModel::selectGrinder,
                onSelectCompareGrinder = viewModel::selectCompareGrinder,
                onStepClick = viewModel::stepGrinderClick,
                onSetClickExact = viewModel::setGrinderClickExact,
                onApplyDegasCompensation = viewModel::applyMicronDeltaToActiveGrinder,
                onOpenPaywall = viewModel::openPaywall,
            )
            HudStation.VAULT -> VaultScreen(
                uiState = uiState,
                actions = VaultActions(
                    onSelectBean = viewModel::selectBean,
                    onAddBean = viewModel::saveBean,
                    onDeleteBean = viewModel::deleteBean,
                    onDeleteShot = viewModel::deleteShot,
                    onLaunchPhotoScan = ioLaunchers.launchPhoto,
                    onRunPreviewScan = viewModel::runPreviewBagScan,
                    onSaveScannedBag = viewModel::saveScannedBagToVault,
                    onDismissScan = viewModel::dismissScanResult,
                    onExportCsv = ioLaunchers.launchCsv,
                    onShareMarkdownCard = { shareRecipeCard(context, viewModel) },
                    onExportJsonBackup = ioLaunchers.launchJsonExport,
                    onImportJsonBackup = ioLaunchers.launchJsonImport,
                    onExportPdfSop = ioLaunchers.launchPdf,
                    onOpenPaywall = viewModel::openPaywall,
                ),
            )
        }
    }
}

private fun shareRecipeCard(context: Context, viewModel: ShotDialViewModel) {
    val card = viewModel.buildActiveMarkdownCard()
    if (card.isNotBlank()) {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, card)
        }
        context.startActivity(Intent.createChooser(sendIntent, "Share ShotDial Recipe Card"))
    }
}
