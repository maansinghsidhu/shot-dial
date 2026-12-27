package com.northfield.shotdial.ui.screens

import com.northfield.shotdial.domain.model.BagScanResult
import com.northfield.shotdial.domain.model.RoastLevel

data class VaultActions(
    val onSelectBean: (String) -> Unit,
    val onAddBean: (String, String, String, String, RoastLevel, Int, Int, String, Int) -> Unit,
    val onDeleteBean: (String) -> Unit,
    val onDeleteShot: (String) -> Unit,
    val onLaunchPhotoScan: () -> Unit,
    val onRunPreviewScan: () -> Unit,
    val onSaveScannedBag: (BagScanResult) -> Unit,
    val onDismissScan: () -> Unit,
    val onExportCsv: () -> Unit,
    val onShareMarkdownCard: () -> Unit,
    val onExportJsonBackup: () -> Unit,
    val onImportJsonBackup: () -> Unit,
    val onExportPdfSop: () -> Unit,
    val onOpenPaywall: () -> Unit,
)
