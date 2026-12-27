package com.northfield.shotdial.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.northfield.shotdial.R
import com.northfield.shotdial.domain.model.BrewMethod
import com.northfield.shotdial.domain.model.TimerPhase
import com.northfield.shotdial.ui.ShotDialUiState
import com.northfield.shotdial.ui.TimerState
import com.northfield.shotdial.ui.components.ShotTimerDialCanvas
import java.util.Locale

@Composable
fun TimerHudScreen(
    uiState: ShotDialUiState,
    onSelectMethod: (BrewMethod) -> Unit,
    onToggleTimer: () -> Unit,
    onMarkStage: () -> Unit,
    onResetTimer: () -> Unit,
    onAdjustDose: (Double) -> Unit,
    onAdjustYield: (Double) -> Unit,
    onAdjustTemp: (Int) -> Unit,
    onLogShot: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val method = uiState.preferences.activeMethod
    val timer = uiState.timer

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        BrewMethodSelector(method = method, onSelectMethod = onSelectMethod)
        Spacer(modifier = Modifier.height(8.dp))
        ShotTimerDialCanvas(
            method = method,
            elapsedSeconds = timer.elapsedSeconds,
            phase = timer.phase,
            hapticsEnabled = uiState.preferences.autoHapticsEnabled,
            doseGrams = timer.doseGrams,
            targetYieldGrams = timer.targetYieldGrams,
        )
        Spacer(modifier = Modifier.height(10.dp))
        TimerControlsRow(
            method = method,
            timer = timer,
            onToggleTimer = onToggleTimer,
            onMarkStage = onMarkStage,
            onResetTimer = onResetTimer,
        )
        Spacer(modifier = Modifier.height(14.dp))
        TimerParameterSteppers(
            method = method,
            timer = timer,
            onAdjustDose = onAdjustDose,
            onAdjustYield = onAdjustYield,
            onAdjustTemp = onAdjustTemp,
        )
        Spacer(modifier = Modifier.height(12.dp))
        StageSplitBanner(timer)
        Button(
            onClick = onLogShot,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .testTag("btn_log_shot"),
        ) {
            Icon(imageVector = Icons.Outlined.Save, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(stringResource(R.string.btn_log_shot_and_compass))
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BrewMethodSelector(method: BrewMethod, onSelectMethod: (BrewMethod) -> Unit) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
    ) {
        FilterChip(
            selected = method == BrewMethod.ESPRESSO,
            onClick = { onSelectMethod(BrewMethod.ESPRESSO) },
            label = { Text(stringResource(R.string.method_espresso)) },
            modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("method_espresso"),
        )
        FilterChip(
            selected = method == BrewMethod.POUR_OVER,
            onClick = { onSelectMethod(BrewMethod.POUR_OVER) },
            label = { Text(stringResource(R.string.method_pourover)) },
            modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("method_pourover"),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TimerControlsRow(
    method: BrewMethod,
    timer: TimerState,
    onToggleTimer: () -> Unit,
    onMarkStage: () -> Unit,
    onResetTimer: () -> Unit,
) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Button(
            onClick = onToggleTimer,
            modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("btn_timer_toggle"),
        ) {
            Icon(
                imageVector = if (timer.phase.isRunning) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                contentDescription = null,
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                when {
                    timer.phase.isRunning -> stringResource(R.string.btn_stop_shot)
                    timer.phase == TimerPhase.COMPLETE -> stringResource(R.string.btn_resume_shot)
                    else -> stringResource(R.string.btn_start_shot)
                },
            )
        }
        FilledTonalButton(
            onClick = onMarkStage,
            enabled = timer.phase.isRunning,
            modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("btn_timer_mark"),
        ) {
            Icon(imageVector = Icons.Outlined.Flag, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                if (method == BrewMethod.ESPRESSO) {
                    stringResource(R.string.btn_mark_first_drop)
                } else {
                    stringResource(R.string.btn_next_pour)
                },
            )
        }
        OutlinedButton(
            onClick = onResetTimer,
            modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("btn_timer_reset"),
        ) {
            Icon(imageVector = Icons.Outlined.Refresh, contentDescription = null)
            Spacer(modifier = Modifier.width(4.dp))
            Text(stringResource(R.string.btn_reset))
        }
    }
}

@Composable
private fun TimerParameterSteppers(
    method: BrewMethod,
    timer: TimerState,
    onAdjustDose: (Double) -> Unit,
    onAdjustYield: (Double) -> Unit,
    onAdjustTemp: (Int) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        StepperMetricCard(
            label = stringResource(R.string.timer_label_dose),
            value = "${String.format(Locale.US, "%.1f", timer.doseGrams)}g",
            onMinus = { onAdjustDose(-0.5) },
            onPlus = { onAdjustDose(0.5) },
            modifier = Modifier.weight(1f),
        )
        StepperMetricCard(
            label = stringResource(R.string.timer_label_target_yield),
            value = "${String.format(Locale.US, "%.0f", timer.targetYieldGrams)}g",
            onMinus = { onAdjustYield(if (method == BrewMethod.ESPRESSO) -2.0 else -10.0) },
            onPlus = { onAdjustYield(if (method == BrewMethod.ESPRESSO) 2.0 else 10.0) },
            modifier = Modifier.weight(1f),
        )
        StepperMetricCard(
            label = stringResource(R.string.timer_label_temp),
            value = "${timer.waterTempCelsius}°C",
            onMinus = { onAdjustTemp(-1) },
            onPlus = { onAdjustTemp(1) },
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun StageSplitBanner(timer: TimerState) {
    if (timer.preInfusionEndSeconds <= 0.0 && timer.firstDropSeconds <= 0.0) return
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            val preInfusionStr = String.format(Locale.US, "%.1fs", timer.preInfusionEndSeconds)
            val firstDropStr = String.format(Locale.US, "%.1fs", timer.firstDropSeconds)
            Text(
                text = stringResource(R.string.timer_pre_infusion_fmt, preInfusionStr),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = stringResource(R.string.timer_first_drop_fmt, firstDropStr),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary,
            )
        }
    }
    Spacer(modifier = Modifier.height(12.dp))
}

@Composable
private fun StepperMetricCard(
    label: String,
    value: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = value, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilledTonalButton(
                    onClick = onMinus,
                    modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                    contentPadding = PaddingValues(0.dp),
                ) {
                    Text("-")
                }
                FilledTonalButton(
                    onClick = onPlus,
                    modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                    contentPadding = PaddingValues(0.dp),
                ) {
                    Text("+")
                }
            }
        }
    }
}
