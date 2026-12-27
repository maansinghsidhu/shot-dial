package com.northfield.shotdial.ui

import android.app.Activity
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
import com.northfield.shotdial.ui.screens.VaultScreen
import com.northfield.shotdial.ui.theme.ShotDialTheme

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

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) viewModel.scanBagImage(uri)
    }

    val csvExporter = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv"),
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(viewModel.buildCsvExport().toByteArray(Charsets.UTF_8))
                }
            }
        }
    }

    val jsonExporter = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(viewModel.buildBackupJsonExport().toByteArray(Charsets.UTF_8))
                }
            }
        }
    }

    val jsonImporter = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.use { input ->
                    val limited = input.readNBytes(ShotExportCodec.MAX_IMPORT_BYTES + 1)
                    if (limited.size > ShotExportCodec.MAX_IMPORT_BYTES) {
                        viewModel.importBackupJson("")
                    } else {
                        viewModel.importBackupJson(limited.toString(Charsets.UTF_8))
                    }
                }
            }
        }
    }

    val pdfExporter = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf"),
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.let { out ->
                    viewModel.exportSopPdf(out)
                }
            }
        }
    }

    ShotDialTheme(
        themeMode = uiState.preferences.themeMode,
        useDynamicColor = uiState.preferences.useDynamicColor,
    ) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .semantics { testTagsAsResourceId = true },
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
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
                        onLaunchPhotoScan = {
                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        onExportCsv = { csvExporter.launch("shotdial-shots.csv") },
                        onShareMarkdownCard = {
                            val card = viewModel.buildActiveMarkdownCard()
                            if (card.isNotBlank()) {
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, card)
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Share ShotDial Recipe Card"))
                            }
                        },
                        onExportJson = { jsonExporter.launch("shotdial-backup.json") },
                        onImportJson = { jsonImporter.launch(arrayOf("application/json", "text/plain")) },
                        onExportPdf = { pdfExporter.launch("shotdial-barista-sop.pdf") },
                    )
                }

                CircularDialDock(
                    selectedStation = uiState.station,
                    onSelectStation = viewModel::selectStation,
                )
            }
        }

        if (uiState.showPaywallSheet) {
            ProStudioSheet(
                entitlement = uiState.entitlement,
                onSelectPlan = { plan -> activity?.let { viewModel.launchPurchase(it, plan) } },
                onRestorePurchases = viewModel::restorePurchases,
                onTogglePreviewPro = viewModel::setPreviewProEnabled,
                onDismiss = viewModel::closePaywall,
            )
        }

        if (uiState.showSettingsSheet) {
            SettingsSyncSheet(
                uiState = uiState,
                onSetThemeMode = viewModel::setThemeMode,
                onSetDynamicColor = viewModel::setDynamicColor,
                onSetAutoHaptics = viewModel::setAutoHaptics,
                onGoogleSignIn = { activity?.let { viewModel.signInWithGoogle(it) } },
                onSignOut = viewModel::signOutCloud,
                onSyncNow = viewModel::syncCloudNow,
                onDismiss = viewModel::closeSettings,
            )
        }
    }
}

@Composable
private fun StationViewport(
    uiState: ShotDialUiState,
    viewModel: ShotDialViewModel,
    onLaunchPhotoScan: () -> Unit,
    onExportCsv: () -> Unit,
    onShareMarkdownCard: () -> Unit,
    onExportJson: () -> Unit,
    onImportJson: () -> Unit,
    onExportPdf: () -> Unit,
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
                onSelectBean = viewModel::selectBean,
                onAddBean = viewModel::saveBean,
                onDeleteBean = viewModel::deleteBean,
                onDeleteShot = viewModel::deleteShot,
                onLaunchPhotoScan = onLaunchPhotoScan,
                onRunPreviewScan = viewModel::runPreviewBagScan,
                onSaveScannedBag = viewModel::saveScannedBagToVault,
                onDismissScan = viewModel::dismissScanResult,
                onExportCsv = onExportCsv,
                onShareMarkdownCard = onShareMarkdownCard,
                onExportJsonBackup = onExportJson,
                onImportJsonBackup = onImportJson,
                onExportPdfSop = onExportPdf,
                onOpenPaywall = viewModel::openPaywall,
            )
        }
    }
}
