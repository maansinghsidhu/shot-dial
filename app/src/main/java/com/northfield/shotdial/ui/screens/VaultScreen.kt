package com.northfield.shotdial.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.shotdial.domain.model.BagScanResult
import com.northfield.shotdial.domain.model.CoffeeBean
import com.northfield.shotdial.domain.model.RoastLevel
import com.northfield.shotdial.domain.model.ShotLog
import com.northfield.shotdial.ui.ShotDialUiState
import java.time.LocalDate
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VaultScreen(
    uiState: ShotDialUiState,
    onSelectBean: (String) -> Unit,
    onAddBean: (String, String, String, String, RoastLevel, Int, Int, String, Int) -> Unit,
    onDeleteBean: (String) -> Unit,
    onDeleteShot: (String) -> Unit,
    onLaunchPhotoScan: () -> Unit,
    onRunPreviewScan: () -> Unit,
    onSaveScannedBag: (BagScanResult) -> Unit,
    onDismissScan: () -> Unit,
    onExportCsv: () -> Unit,
    onShareMarkdownCard: () -> Unit,
    onExportJsonBackup: () -> Unit,
    onImportJsonBackup: () -> Unit,
    onExportPdfSop: () -> Unit,
    onOpenPaywall: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showAddBeanDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        AiBagScannerCard(
            uiState = uiState,
            onLaunchPhotoScan = onLaunchPhotoScan,
            onRunPreviewScan = onRunPreviewScan,
            onSaveScannedBag = onSaveScannedBag,
            onDismissScan = onDismissScan,
            onOpenPaywall = onOpenPaywall,
        )

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "BEAN VAULT (${uiState.beans.size})",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FilledTonalButton(
                onClick = { showAddBeanDialog = true },
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("btn_add_bean"),
            ) {
                Icon(imageVector = Icons.Outlined.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add Bean")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        uiState.beans.forEach { bean ->
            BeanVaultCard(
                bean = bean,
                canDelete = uiState.beans.size > 1,
                onSelect = { onSelectBean(bean.id) },
                onDelete = { onDeleteBean(bean.id) },
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        Spacer(modifier = Modifier.height(10.dp))

        ExtractionTrendCard(
            shots = uiState.shots,
            isProUnlocked = uiState.entitlement.isProUnlocked,
            onOpenPaywall = onOpenPaywall,
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "EXPORT & SOP STUDIO",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(8.dp))

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = onExportCsv,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("btn_export_csv"),
            ) {
                Icon(imageVector = Icons.Outlined.Download, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("CSV Shots")
            }
            OutlinedButton(
                onClick = onShareMarkdownCard,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("btn_share_card"),
            ) {
                Icon(imageVector = Icons.Outlined.Share, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Recipe Card")
            }
            OutlinedButton(
                onClick = onExportJsonBackup,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("btn_export_json"),
            ) {
                Icon(imageVector = Icons.Outlined.Description, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Backup JSON")
            }
            OutlinedButton(
                onClick = onImportJsonBackup,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("btn_import_json"),
            ) {
                Icon(imageVector = Icons.Outlined.Upload, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Import JSON")
            }
            Button(
                onClick = { if (uiState.entitlement.isProUnlocked) onExportPdfSop() else onOpenPaywall() },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary,
                ),
                modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("btn_export_pdf"),
            ) {
                Icon(imageVector = Icons.Outlined.PictureAsPdf, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (uiState.entitlement.isProUnlocked) "Cafe SOP PDF" else "SOP PDF (Pro)")
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "SHOT LOGS (${uiState.shots.size})",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(8.dp))

        if (uiState.shots.isEmpty()) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "No shots recorded yet. Pull a shot in Timer HUD to log telemetry.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(14.dp),
                )
            }
        } else {
            uiState.shots.take(20).forEach { shot ->
                ShotHistoryRow(shot = shot, onDelete = { onDeleteShot(shot.id) })
                Spacer(modifier = Modifier.height(6.dp))
            }
        }

        Spacer(modifier = Modifier.height(18.dp))
    }

    if (showAddBeanDialog) {
        AddBeanDialog(
            onDismiss = { showAddBeanDialog = false },
            onSave = { name, roaster, origin, process, roast, daysAgo, notes, microns ->
                onAddBean(name, roaster, origin, process, roast, daysAgo, 1850, notes, microns)
                showAddBeanDialog = false
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AiBagScannerCard(
    uiState: ShotDialUiState,
    onLaunchPhotoScan: () -> Unit,
    onRunPreviewScan: () -> Unit,
    onSaveScannedBag: (BagScanResult) -> Unit,
    onDismissScan: () -> Unit,
    onOpenPaywall: () -> Unit,
) {
    val scanner = uiState.bagScanner
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "AI Bag Label Scanner (Gemini 2.5)",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                    text = if (uiState.entitlement.isProUnlocked) "PRO ACTIVE" else "PRO",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Extract roaster, origin, process, roast date & starting grind microns from any bag photo.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Spacer(modifier = Modifier.height(10.dp))

            if (scanner.isScanning) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Scanning label with Gemini 2.5 Flash...")
                }
            } else {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = { if (uiState.entitlement.isProUnlocked) onLaunchPhotoScan() else onOpenPaywall() },
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("btn_ai_photo_scan"),
                    ) {
                        Icon(imageVector = Icons.Outlined.CameraAlt, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Scan Bag Photo")
                    }
                    FilledTonalButton(
                        onClick = { if (uiState.entitlement.isProUnlocked) onRunPreviewScan() else onOpenPaywall() },
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("btn_ai_preview_scan"),
                    ) {
                        Text("Load Sample Scan")
                    }
                }
            }

            scanner.errorMessage?.let { err ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = err,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }

            scanner.lastScan?.let { scan ->
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("ai_scan_result_card"),
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "${scan.roaster} — ${scan.beanName}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "${scan.origin} · ${scan.process} · ${scan.altitudeMeters}m · Start ${scan.recommendedMicrons} µm",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (scan.tastingNotes.isNotBlank()) {
                            Text(
                                text = "Notes: ${scan.tastingNotes}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onSaveScannedBag(scan) },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("btn_save_scanned_bean"),
                            ) {
                                Text("Save Bean to Vault")
                            }
                            TextButton(
                                onClick = onDismissScan,
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                            ) {
                                Text("Dismiss")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BeanVaultCard(
    bean: CoffeeBean,
    canDelete: Boolean,
    onSelect: () -> Unit,
    onDelete: () -> Unit,
) {
    val ageDays = (LocalDate.now().toEpochDay() - bean.roastDateEpochDays).toInt().coerceAtLeast(0)
    Surface(
        color = if (bean.isActive) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            width = if (bean.isActive) 1.5.dp else 1.dp,
            color = if (bean.isActive) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onSelect)
            .testTag("bean_card_${bean.id}"),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = bean.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${bean.roaster} · ${bean.origin} (${bean.process})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${ageDays}d off roast · ${bean.roastLevel.label} · Target ${bean.recommendedMicrons} µm",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            if (canDelete) {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = "Delete ${bean.name}",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun ExtractionTrendCard(
    shots: List<ShotLog>,
    isProUnlocked: Boolean,
    onOpenPaywall: () -> Unit,
) {
    val points = shots.mapNotNull { it.extractionYieldPercent }.reversed()
    val secondary = MaterialTheme.colorScheme.secondary
    val grid = MaterialTheme.colorScheme.outlineVariant

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, grid),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "HISTORICAL EY% TREND",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (!isProUnlocked) {
                    TextButton(onClick = onOpenPaywall) {
                        Text("Unlock Pro")
                    }
                }
            }

            if (isProUnlocked && points.size >= 2) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(84.dp)
                        .padding(top = 8.dp)
                        .testTag("ey_trend_chart"),
                ) {
                    val path = Path()
                    val minEy = (points.minOrNull() ?: 16.0).coerceAtMost(17.0)
                    val maxEy = (points.maxOrNull() ?: 23.0).coerceAtLeast(22.0)
                    val span = (maxEy - minEy).coerceAtLeast(1.0)
                    points.forEachIndexed { idx, ey ->
                        val x = if (points.size == 1) size.width / 2f else (idx.toFloat() / (points.size - 1)) * size.width
                        val y = size.height - (((ey - minEy) / span).toFloat() * size.height * 0.85f)
                        if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                        drawCircle(color = secondary, radius = 4.dp.toPx(), center = Offset(x, y))
                    }
                    drawPath(
                        path = path,
                        color = secondary,
                        style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round),
                    )
                }
            } else {
                Text(
                    text = if (isProUnlocked) {
                        "Log at least 2 shots with TDS% to plot your extraction trend curve."
                    } else {
                        "Upgrade to ShotDial Pro to unlock historical EY% trend analytics & multi-bean archiving."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun ShotHistoryRow(
    shot: ShotLog,
    onDelete: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                val eyStr = shot.extractionYieldPercent?.let {
                    "EY ${String.format(Locale.US, "%.1f", it)}%"
                } ?: "EY —"
                Text(
                    text = "${shot.method.name} · ${String.format(Locale.US, "%.1f", shot.doseGrams)}g -> " +
                        "${String.format(Locale.US, "%.0f", shot.yieldGrams)}g · ${String.format(Locale.US, "%.1f", shot.brewTimeSeconds)}s",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "${shot.grinderMicrons} µm (${String.format(Locale.US, "%.1f", shot.grinderClick)} clicks) · $eyStr",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = "Delete shot",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddBeanDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, RoastLevel, Int, String, Int) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var roaster by remember { mutableStateOf("") }
    var origin by remember { mutableStateOf("") }
    var process by remember { mutableStateOf("Washed") }
    var daysAgo by remember { mutableStateOf("7") }
    var microns by remember { mutableStateOf("270") }
    var notes by remember { mutableStateOf("") }
    var roast by remember { mutableStateOf(RoastLevel.MEDIUM_LIGHT) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Coffee Bean") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Bean / Lot Name*") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("input_bean_name"),
                )
                OutlinedTextField(
                    value = roaster,
                    onValueChange = { roaster = it },
                    label = { Text("Roaster") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = origin,
                    onValueChange = { origin = it },
                    label = { Text("Origin") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = process,
                    onValueChange = { process = it },
                    label = { Text("Process") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = daysAgo,
                        onValueChange = { daysAgo = it },
                        label = { Text("Days Roasted") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = microns,
                        onValueChange = { microns = it },
                        label = { Text("Target µm") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    RoastLevel.entries.forEach { level ->
                        FilterChip(
                            selected = roast == level,
                            onClick = { roast = level },
                            label = { Text(level.label) },
                        )
                    }
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Tasting Notes") },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        name,
                        roaster,
                        origin,
                        process,
                        roast,
                        daysAgo.toIntOrNull() ?: 7,
                        notes,
                        microns.toIntOrNull() ?: 270,
                    )
                },
                enabled = name.isNotBlank(),
                modifier = Modifier.testTag("btn_confirm_add_bean"),
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}
