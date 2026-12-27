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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.shotdial.R
import com.northfield.shotdial.domain.model.BagScanResult
import com.northfield.shotdial.domain.model.CoffeeBean
import com.northfield.shotdial.domain.model.RoastLevel
import com.northfield.shotdial.domain.model.ShotLog
import com.northfield.shotdial.ui.ShotDialUiState
import java.time.LocalDate
import java.util.Locale

@Composable
fun VaultScreen(
    uiState: ShotDialUiState,
    actions: VaultActions,
    modifier: Modifier = Modifier,
) {
    var showAddBeanDialog by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        AiBagScannerCard(uiState = uiState, actions = actions)
        Spacer(modifier = Modifier.height(14.dp))
        BeanVaultSection(
            beans = uiState.beans,
            onOpenAddDialog = { showAddBeanDialog = true },
            onSelectBean = actions.onSelectBean,
            onDeleteBean = actions.onDeleteBean,
        )
        Spacer(modifier = Modifier.height(10.dp))
        ExtractionTrendCard(
            shots = uiState.shots,
            isProUnlocked = uiState.entitlement.isProUnlocked,
            onOpenPaywall = actions.onOpenPaywall,
        )
        Spacer(modifier = Modifier.height(12.dp))
        ExportStudioSection(isProUnlocked = uiState.entitlement.isProUnlocked, actions = actions)
        Spacer(modifier = Modifier.height(14.dp))
        ShotLogsSection(shots = uiState.shots, onDeleteShot = actions.onDeleteShot)
        Spacer(modifier = Modifier.height(18.dp))
    }

    if (showAddBeanDialog) {
        AddBeanDialog(
            onDismiss = { showAddBeanDialog = false },
            onSave = { name, roaster, origin, process, roast, daysAgo, notes, microns ->
                actions.onAddBean(name, roaster, origin, process, roast, daysAgo, 1850, notes, microns)
                showAddBeanDialog = false
            },
        )
    }
}

@Composable
private fun BeanVaultSection(
    beans: List<CoffeeBean>,
    onOpenAddDialog: () -> Unit,
    onSelectBean: (String) -> Unit,
    onDeleteBean: (String) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.vault_beans_header_fmt, beans.size),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FilledTonalButton(
            onClick = onOpenAddDialog,
            modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("btn_add_bean"),
        ) {
            Icon(imageVector = Icons.Outlined.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(4.dp))
            Text(stringResource(R.string.vault_add_bean_btn))
        }
    }
    Spacer(modifier = Modifier.height(8.dp))
    beans.forEach { bean ->
        BeanVaultCard(
            bean = bean,
            canDelete = beans.size > 1,
            onSelect = { onSelectBean(bean.id) },
            onDelete = { onDeleteBean(bean.id) },
        )
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExportStudioSection(isProUnlocked: Boolean, actions: VaultActions) {
    Text(
        text = stringResource(R.string.vault_export_header),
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
            onClick = actions.onExportCsv,
            modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("btn_export_csv"),
        ) {
            Icon(imageVector = Icons.Outlined.Download, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.vault_export_csv))
        }
        OutlinedButton(
            onClick = actions.onShareMarkdownCard,
            modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("btn_share_card"),
        ) {
            Icon(imageVector = Icons.Outlined.Share, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.vault_share_card))
        }
        OutlinedButton(
            onClick = actions.onExportJsonBackup,
            modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("btn_export_json"),
        ) {
            Icon(imageVector = Icons.Outlined.Description, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.vault_export_json))
        }
        OutlinedButton(
            onClick = actions.onImportJsonBackup,
            modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("btn_import_json"),
        ) {
            Icon(imageVector = Icons.Outlined.Upload, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.vault_import_json))
        }
        Button(
            onClick = { if (isProUnlocked) actions.onExportPdfSop() else actions.onOpenPaywall() },
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary,
            ),
            modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("btn_export_pdf"),
        ) {
            Icon(imageVector = Icons.Outlined.PictureAsPdf, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            val pdfRes = if (isProUnlocked) R.string.vault_export_pdf_pro else R.string.vault_export_pdf_locked
            Text(stringResource(pdfRes))
        }
    }
}

@Composable
private fun ShotLogsSection(shots: List<ShotLog>, onDeleteShot: (String) -> Unit) {
    Text(
        text = stringResource(R.string.vault_logs_header_fmt, shots.size),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(modifier = Modifier.height(8.dp))
    if (shots.isEmpty()) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = stringResource(R.string.vault_no_shots_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(14.dp),
            )
        }
    } else {
        shots.take(20).forEach { shot ->
            ShotHistoryRow(shot = shot, onDelete = { onDeleteShot(shot.id) })
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun AiBagScannerCard(uiState: ShotDialUiState, actions: VaultActions) {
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
                    text = stringResource(R.string.vault_ai_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                )
                val badgeRes = if (uiState.entitlement.isProUnlocked) {
                    R.string.vault_ai_pro_active
                } else {
                    R.string.vault_ai_pro_badge
                }
                Text(
                    text = stringResource(badgeRes),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.vault_ai_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Spacer(modifier = Modifier.height(10.dp))
            AiScannerControls(
                isScanning = scanner.isScanning,
                isProUnlocked = uiState.entitlement.isProUnlocked,
                actions = actions,
            )
            scanner.errorMessage?.let { err ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = err, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }
            scanner.lastScan?.let { scan ->
                Spacer(modifier = Modifier.height(10.dp))
                ScannedBagResultCard(scan = scan, onSave = { actions.onSaveScannedBag(scan) }, onDismiss = actions.onDismissScan)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AiScannerControls(isScanning: Boolean, isProUnlocked: Boolean, actions: VaultActions) {
    if (isScanning) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CircularProgressIndicator(strokeWidth = 2.dp)
            Spacer(modifier = Modifier.width(10.dp))
            Text(stringResource(R.string.vault_ai_scanning))
        }
        return
    }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(
            onClick = { if (isProUnlocked) actions.onLaunchPhotoScan() else actions.onOpenPaywall() },
            modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("btn_ai_photo_scan"),
        ) {
            Icon(imageVector = Icons.Outlined.CameraAlt, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.vault_ai_scan_photo))
        }
        FilledTonalButton(
            onClick = { if (isProUnlocked) actions.onRunPreviewScan() else actions.onOpenPaywall() },
            modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("btn_ai_preview_scan"),
        ) {
            Text(stringResource(R.string.vault_ai_sample_scan))
        }
    }
}

@Composable
private fun ScannedBagResultCard(
    scan: BagScanResult,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().testTag("ai_scan_result_card"),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text = "${scan.roaster} — ${scan.beanName}", style = MaterialTheme.typography.titleMedium)
            val meta = "${scan.origin} · ${scan.process} · ${scan.altitudeMeters}m · Start ${scan.recommendedMicrons} µm"
            Text(text = meta, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (scan.tastingNotes.isNotBlank()) {
                Text(
                    text = stringResource(R.string.vault_ai_notes_fmt, scan.tastingNotes),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onSave,
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("btn_save_scanned_bean"),
                ) {
                    Text(stringResource(R.string.vault_ai_save_bean))
                }
                TextButton(onClick = onDismiss, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                    Text(stringResource(R.string.vault_ai_dismiss))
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
    val bg = if (bean.isActive) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerLow
    val border = if (bean.isActive) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant

    Surface(
        color = bg,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(width = if (bean.isActive) 1.5.dp else 1.dp, color = border),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onSelect).testTag("bean_card_${bean.id}"),
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = bean.name,
                    style = MaterialTheme.typography.titleMedium,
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
                    text = stringResource(
                        R.string.vault_bean_meta_fmt,
                        ageDays,
                        bean.roastLevel.label,
                        bean.recommendedMicrons,
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            if (canDelete) {
                IconButton(onClick = onDelete, modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = stringResource(R.string.vault_cd_delete_bean_fmt, bean.name),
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
                    text = stringResource(R.string.vault_trend_header),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                )
                if (!isProUnlocked) {
                    TextButton(onClick = onOpenPaywall) { Text(stringResource(R.string.vault_unlock_pro)) }
                }
            }
            if (isProUnlocked && points.size >= 2) {
                Canvas(modifier = Modifier.fillMaxWidth().height(84.dp).padding(top = 8.dp).testTag("ey_trend_chart")) {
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
                    drawPath(path, color = secondary, style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round))
                }
            } else {
                val msgRes = if (isProUnlocked) R.string.vault_trend_need_two else R.string.vault_trend_pro_upsell
                Text(
                    text = stringResource(msgRes),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun ShotHistoryRow(shot: ShotLog, onDelete: () -> Unit) {
    val eyStr = shot.extractionYieldPercent?.let { "EY ${String.format(Locale.US, "%.1f", it)}%" } ?: "EY —"
    val dose = String.format(Locale.US, "%.1f", shot.doseGrams)
    val yld = String.format(Locale.US, "%.0f", shot.yieldGrams)
    val secs = String.format(Locale.US, "%.1f", shot.brewTimeSeconds)
    val click = String.format(Locale.US, "%.1f", shot.grinderClick)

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
                Text(text = "${shot.method.name} · ${dose}g -> ${yld}g · ${secs}s", style = MaterialTheme.typography.labelLarge)
                Text(
                    text = "${shot.grinderMicrons} µm ($click clicks) · $eyStr",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = onDelete, modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = stringResource(R.string.vault_cd_delete_shot),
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
    var name by rememberSaveable { mutableStateOf("") }
    var roaster by rememberSaveable { mutableStateOf("") }
    var origin by rememberSaveable { mutableStateOf("") }
    var process by rememberSaveable { mutableStateOf("Washed") }
    var daysAgo by rememberSaveable { mutableStateOf("7") }
    var microns by rememberSaveable { mutableStateOf("270") }
    var notes by rememberSaveable { mutableStateOf("") }
    var roast by rememberSaveable { mutableStateOf(RoastLevel.MEDIUM_LIGHT) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.vault_dialog_add_bean_title)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.vault_field_bean_name)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("input_bean_name"),
                )
                OutlinedTextField(
                    value = roaster,
                    onValueChange = { roaster = it },
                    label = { Text(stringResource(R.string.vault_field_roaster)) },
                )
                OutlinedTextField(
                    value = origin,
                    onValueChange = { origin = it },
                    label = { Text(stringResource(R.string.vault_field_origin)) },
                )
                OutlinedTextField(
                    value = process,
                    onValueChange = { process = it },
                    label = { Text(stringResource(R.string.vault_field_process)) },
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = daysAgo,
                        onValueChange = { daysAgo = it },
                        label = { Text(stringResource(R.string.vault_field_days)) },
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = microns,
                        onValueChange = { microns = it },
                        label = { Text(stringResource(R.string.vault_field_target_microns)) },
                        modifier = Modifier.weight(1f),
                    )
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    RoastLevel.entries.forEach { level ->
                        FilterChip(selected = roast == level, onClick = { roast = level }, label = { Text(level.label) })
                    }
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(stringResource(R.string.vault_field_notes)) },
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(name, roaster, origin, process, roast, daysAgo.toIntOrNull() ?: 7, notes, microns.toIntOrNull() ?: 270)
                },
                enabled = name.isNotBlank(),
                modifier = Modifier.testTag("btn_confirm_add_bean"),
            ) {
                Text(stringResource(R.string.vault_dialog_save))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.vault_dialog_cancel)) } },
    )
}
