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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.shotdial.domain.engine.GrinderEngine
import com.northfield.shotdial.domain.model.RoastLevel
import com.northfield.shotdial.ui.ShotDialUiState
import com.northfield.shotdial.ui.components.DegassingCurveCanvas
import java.time.LocalDate
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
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
    val activeMicrons = uiState.activeGrinderMicrons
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
        Text(
            text = "ACTIVE BURR PROFILE",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(6.dp))

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            uiState.grinders.forEach { grinder ->
                FilterChip(
                    selected = grinder.id == activeGrinder?.id,
                    onClick = { onSelectGrinder(grinder.id) },
                    label = { Text(grinder.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("grinder_chip_${grinder.id}"),
                )
            }
        }

        if (activeGrinder != null) {
            Spacer(modifier = Modifier.height(12.dp))
            GrinderDialCard(
                grinderName = activeGrinder.name,
                burrType = activeGrinder.burrType,
                currentClick = activeGrinder.currentClick,
                minClick = activeGrinder.minClick,
                maxClick = activeGrinder.maxClick,
                activeMicrons = activeMicrons,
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

        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "${degasStatus.readiness.label} · ${degasStatus.co2RetentionPercent}% CO2",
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
                        Text("Compensate ${sign}${degasStatus.recommendedMicronShift} µm for Roast Age")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun GrinderDialCard(
    grinderName: String,
    burrType: String,
    currentClick: Float,
    minClick: Float,
    maxClick: Float,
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
            Text(
                text = grinderName,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = burrType,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = String.format(Locale.US, "%.1f clicks", currentClick),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.testTag("grinder_click_text"),
                    )
                    Text(
                        text = "$activeMicrons µm particle target",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.testTag("grinder_microns_text"),
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(
                        onClick = { onStepClick(-1f) },
                        modifier = Modifier
                            .defaultMinSize(minWidth = 56.dp, minHeight = 48.dp)
                            .testTag("btn_click_minus"),
                    ) {
                        Text("-1")
                    }
                    Button(
                        onClick = { onStepClick(1f) },
                        modifier = Modifier
                            .defaultMinSize(minWidth = 56.dp, minHeight = 48.dp)
                            .testTag("btn_click_plus"),
                    ) {
                        Text("+1")
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Slider(
                value = currentClick.coerceIn(minClick, maxClick),
                onValueChange = onSetClickExact,
                valueRange = minClick..maxClick,
                modifier = Modifier.fillMaxWidth().testTag("grinder_click_slider"),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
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
                    text = "BURR STEP TRANSLATOR",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (!uiState.entitlement.isProUnlocked) {
                    Text(
                        text = "1:1 Free · Matrix Pro",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))

            if (uiState.entitlement.isProUnlocked) {
                others.forEach { target ->
                    val tr = GrinderEngine.translateGrindAcrossGrinders(active, active.currentClick, target)
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = target.name,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${String.format(Locale.US, "%.1f", tr.targetClick)} clicks (${tr.targetMicrons} µm)",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                    }
                }
            } else if (selectedCompare != null) {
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
                Text(
                    text = "${selectedCompare.name} equivalent: ${String.format(Locale.US, "%.1f", tr.targetClick)} clicks (${tr.targetMicrons} µm)",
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
                    Text("Unlock Full 6-Grinder Matrix (Pro)")
                }
            }
        }
    }
}
