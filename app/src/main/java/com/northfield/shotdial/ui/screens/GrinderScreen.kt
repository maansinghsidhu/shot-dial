package com.northfield.shotdial.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.shotdial.R
import com.northfield.shotdial.domain.engine.DegasStatus
import com.northfield.shotdial.domain.engine.GrinderEngine
import com.northfield.shotdial.domain.model.GrinderProfile
import com.northfield.shotdial.domain.model.RoastLevel
import com.northfield.shotdial.ui.ShotDialUiState
import com.northfield.shotdial.ui.components.DegassingCurveCanvas
import java.time.LocalDate
import java.util.Locale

@Composable
fun GrinderScreen(
    uiState: ShotDialUiState,
    onSelectGrinder: (String) -> Unit,
    onSelectCompareGrinder: (String) -> Unit,
    onStepClick: (Float) -> Unit,
    onSetClickExact: (Float) -> Unit,
    onApplyDegasCompensation: (Int) -> Unit,
    onOpenPaywall: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeGrinder = uiState.activeGrinder
    val activeBean = uiState.activeBean
    val today = LocalDate.now().toEpochDay()
    val daysOffRoast = activeBean?.let { (today - it.roastDateEpochDays).toInt().coerceAtLeast(0) } ?: 12
    val roastLevel = activeBean?.roastLevel ?: RoastLevel.MEDIUM_LIGHT
    val degasStatus = GrinderEngine.degassingCurve(daysOffRoast, roastLevel)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        GrinderSelectorChips(
            grinders = uiState.grinders,
            activeGrinderId = activeGrinder?.id,
            onSelectGrinder = onSelectGrinder,
        )
        if (activeGrinder != null) {
            Spacer(modifier = Modifier.height(12.dp))
            GrinderDialCard(
                grinder = activeGrinder,
                activeMicrons = uiState.activeGrinderMicrons,
                onStepClick = onStepClick,
                onSetClickExact = onSetClickExact,
            )
            Spacer(modifier = Modifier.height(12.dp))
            CrossGrinderTranslatorCard(
                uiState = uiState,
                onSelectCompareGrinder = onSelectCompareGrinder,
                onOpenPaywall = onOpenPaywall,
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        DegassingCurveCanvas(roastLevel = roastLevel, daysOffRoast = daysOffRoast)
        Spacer(modifier = Modifier.height(10.dp))
        DegasStatusCard(degasStatus = degasStatus, onApplyDegasCompensation = onApplyDegasCompensation)
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GrinderSelectorChips(
    grinders: List<GrinderProfile>,
    activeGrinderId: String?,
    onSelectGrinder: (String) -> Unit,
) {
    Text(
        text = stringResource(R.string.grinder_active_section),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(modifier = Modifier.height(6.dp))
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        grinders.forEach { grinder ->
            FilterChip(
                selected = grinder.id == activeGrinderId,
                onClick = { onSelectGrinder(grinder.id) },
                label = { Text(grinder.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("grinder_chip_${grinder.id}"),
            )
        }
    }
}

@Composable
private fun DegasStatusCard(
    degasStatus: DegasStatus,
    onApplyDegasCompensation: (Int) -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = stringResource(
                    R.string.grinder_degas_co2_fmt,
                    degasStatus.readiness.label,
                    degasStatus.co2RetentionPercent,
                ),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = degasStatus.summary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (degasStatus.recommendedMicronShift != 0) {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { onApplyDegasCompensation(degasStatus.recommendedMicronShift) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("btn_apply_degas_shift"),
                ) {
                    val sign = if (degasStatus.recommendedMicronShift > 0) "+" else ""
                    Text(stringResource(R.string.grinder_compensate_degas_fmt, "$sign${degasStatus.recommendedMicronShift}"))
                }
            }
        }
    }
}

@Composable
private fun GrinderDialCard(
    grinder: GrinderProfile,
    activeMicrons: Int,
    onStepClick: (Float) -> Unit,
    onSetClickExact: (Float) -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = grinder.name, style = MaterialTheme.typography.titleLarge)
            Text(
                text = grinder.burrType,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    val clicksText = String.format(Locale.US, "%.1f", grinder.currentClick)
                    Text(
                        text = stringResource(R.string.grinder_clicks_fmt, clicksText),
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.testTag("grinder_click_text"),
                    )
                    Text(
                        text = stringResource(R.string.grinder_particle_target_fmt, activeMicrons),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.testTag("grinder_microns_text"),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(
                        onClick = { onStepClick(-1f) },
                        modifier = Modifier.defaultMinSize(minWidth = 56.dp, minHeight = 48.dp).testTag("btn_click_minus"),
                    ) {
                        Text("-1")
                    }
                    Button(
                        onClick = { onStepClick(1f) },
                        modifier = Modifier.defaultMinSize(minWidth = 56.dp, minHeight = 48.dp).testTag("btn_click_plus"),
                    ) {
                        Text("+1")
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            val minClick = minOf(grinder.minClick, grinder.maxClick)
            val maxClick = maxOf(grinder.minClick, grinder.maxClick).coerceAtLeast(minClick + 1f)
            Slider(
                value = grinder.currentClick.coerceIn(minClick, maxClick),
                onValueChange = onSetClickExact,
                valueRange = minClick..maxClick,
                modifier = Modifier.fillMaxWidth().testTag("grinder_click_slider"),
            )
        }
    }
}

@Composable
private fun CrossGrinderTranslatorCard(
    uiState: ShotDialUiState,
    onSelectCompareGrinder: (String) -> Unit,
    onOpenPaywall: () -> Unit,
) {
    val active = uiState.activeGrinder ?: return
    val others = uiState.grinders.filter { it.id != active.id }
    val selectedCompare = others.firstOrNull { it.id == uiState.compareGrinderId } ?: others.firstOrNull()

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.grinder_translator_title),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                )
                if (!uiState.entitlement.isProUnlocked) {
                    Text(
                        text = stringResource(R.string.grinder_translator_badge),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            if (uiState.entitlement.isProUnlocked) {
                ProGrinderMatrixRows(active = active, others = others)
            } else if (selectedCompare != null) {
                FreeGrinderCompareSection(
                    active = active,
                    others = others,
                    selectedCompare = selectedCompare,
                    onSelectCompareGrinder = onSelectCompareGrinder,
                    onOpenPaywall = onOpenPaywall,
                )
            }
        }
    }
}

@Composable
private fun ProGrinderMatrixRows(active: GrinderProfile, others: List<GrinderProfile>) {
    others.forEach { target ->
        val tr = GrinderEngine.translateGrindAcrossGrinders(active, active.currentClick, target)
        val clickFormatted = String.format(Locale.US, "%.1f", tr.targetClick)
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = target.name,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(R.string.grinder_translator_row_fmt, clickFormatted, tr.targetMicrons),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.secondary,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FreeGrinderCompareSection(
    active: GrinderProfile,
    others: List<GrinderProfile>,
    selectedCompare: GrinderProfile,
    onSelectCompareGrinder: (String) -> Unit,
    onOpenPaywall: () -> Unit,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        others.take(3).forEach { target ->
            FilterChip(
                selected = target.id == selectedCompare.id,
                onClick = { onSelectCompareGrinder(target.id) },
                label = { Text(target.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
            )
        }
    }
    Spacer(modifier = Modifier.height(8.dp))
    val tr = GrinderEngine.translateGrindAcrossGrinders(active, active.currentClick, selectedCompare)
    val clickFormatted = String.format(Locale.US, "%.1f", tr.targetClick)
    Text(
        text = stringResource(R.string.grinder_equivalent_fmt, selectedCompare.name, clickFormatted, tr.targetMicrons),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.secondary,
        modifier = Modifier.testTag("translator_result_text"),
    )
    Spacer(modifier = Modifier.height(8.dp))
    OutlinedButton(
        onClick = onOpenPaywall,
        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp),
    ) {
        Icon(imageVector = Icons.Outlined.LockOpen, contentDescription = null)
        Spacer(modifier = Modifier.width(6.dp))
        Text(stringResource(R.string.grinder_unlock_matrix_btn))
    }
}
