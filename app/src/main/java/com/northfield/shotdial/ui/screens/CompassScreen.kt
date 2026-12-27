package com.northfield.shotdial.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.northfield.shotdial.R
import com.northfield.shotdial.ui.CompassUiState
import com.northfield.shotdial.ui.ShotDialUiState
import com.northfield.shotdial.ui.components.ExtractionCompassCanvas
import java.util.Locale

@Composable
fun CompassScreen(
    uiState: ShotDialUiState,
    onCompassTap: (Float, Float) -> Unit,
    onUpdateMetrics: (Double, Double, Double) -> Unit,
    onApplyMicronDelta: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val compass = uiState.compass
    val activeBeanId = uiState.activeBean?.id
    val beanShots = uiState.shots.filter { it.beanId == activeBeanId }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        ExtractionCompassCanvas(
            compassX = compass.compassX,
            compassY = compass.compassY,
            historicalShots = beanShots,
            onCompassTap = onCompassTap,
        )
        Spacer(modifier = Modifier.height(12.dp))
        CompassMetricsRow(compass)
        Spacer(modifier = Modifier.height(12.dp))
        CompassAdviceCard(compass = compass, onApplyMicronDelta = onApplyMicronDelta)
        Spacer(modifier = Modifier.height(12.dp))
        RefractometerSolverCard(compass = compass, onUpdateMetrics = onUpdateMetrics)
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun CompassMetricsRow(compass: CompassUiState) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        MetricSummaryBox(
            label = stringResource(R.string.compass_label_ey),
            value = "${String.format(Locale.US, "%.2f", compass.eyPercent)}%",
            modifier = Modifier.weight(1f).testTag("ey_value_text"),
        )
        MetricSummaryBox(
            label = stringResource(R.string.compass_label_ratio),
            value = "1:${String.format(Locale.US, "%.2f", compass.brewRatio)}",
            modifier = Modifier.weight(1f).testTag("ratio_value_text"),
        )
        MetricSummaryBox(
            label = stringResource(R.string.compass_label_tds),
            value = "${String.format(Locale.US, "%.2f", compass.tdsPercent)}%",
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun CompassAdviceCard(
    compass: CompassUiState,
    onApplyMicronDelta: (Int) -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().testTag("compass_advice_card"),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = compass.advice.headline,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = compass.advice.guidance,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
            if (compass.advice.suggestedMicronDelta != 0) {
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = { onApplyMicronDelta(compass.advice.suggestedMicronDelta) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("btn_apply_grinder_delta"),
                ) {
                    Icon(imageVector = Icons.Outlined.Tune, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    val sign = if (compass.advice.suggestedMicronDelta > 0) "+" else ""
                    val deltaText = "$sign${compass.advice.suggestedMicronDelta}"
                    Text(stringResource(R.string.compass_apply_micron_fmt, deltaText))
                }
            }
        }
    }
}

@Composable
private fun RefractometerSolverCard(
    compass: CompassUiState,
    onUpdateMetrics: (Double, Double, Double) -> Unit,
) {
    var doseText by rememberSaveable { mutableStateOf(String.format(Locale.US, "%.1f", compass.doseGrams)) }
    var yieldText by rememberSaveable { mutableStateOf(String.format(Locale.US, "%.1f", compass.yieldGrams)) }
    var tdsText by rememberSaveable { mutableStateOf(String.format(Locale.US, "%.2f", compass.tdsPercent)) }
    var lastMetricKey by rememberSaveable {
        mutableStateOf("${compass.doseGrams}:${compass.yieldGrams}:${compass.tdsPercent}")
    }

    LaunchedEffect(compass.doseGrams, compass.yieldGrams, compass.tdsPercent) {
        val nextKey = "${compass.doseGrams}:${compass.yieldGrams}:${compass.tdsPercent}"
        if (nextKey != lastMetricKey) {
            lastMetricKey = nextKey
            doseText = String.format(Locale.US, "%.1f", compass.doseGrams)
            yieldText = String.format(Locale.US, "%.1f", compass.yieldGrams)
            tdsText = String.format(Locale.US, "%.2f", compass.tdsPercent)
        }
    }

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = stringResource(R.string.compass_formula),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            SolverInputsGrid(
                doseText = doseText,
                yieldText = yieldText,
                tdsText = tdsText,
                onDoseChange = { doseText = it },
                onYieldChange = { yieldText = it },
                onTdsChange = { tdsText = it },
            )
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = {
                    val d = doseText.toDoubleOrNull() ?: compass.doseGrams
                    val y = yieldText.toDoubleOrNull() ?: compass.yieldGrams
                    val t = tdsText.toDoubleOrNull() ?: compass.tdsPercent
                    onUpdateMetrics(d, y, t)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("btn_solve_ey"),
            ) {
                Text(stringResource(R.string.compass_solve_btn))
            }
        }
    }
}

@Composable
private fun SolverInputsGrid(
    doseText: String,
    yieldText: String,
    tdsText: String,
    onDoseChange: (String) -> Unit,
    onYieldChange: (String) -> Unit,
    onTdsChange: (String) -> Unit,
) {
    val isLargeFont = LocalDensity.current.fontScale > 1.2f
    if (isLargeFont) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SolverNumberField(
                value = doseText,
                onValueChange = onDoseChange,
                labelRes = R.string.compass_input_dose,
                tag = "input_dose_grams",
                modifier = Modifier.fillMaxWidth(),
            )
            SolverNumberField(
                value = yieldText,
                onValueChange = onYieldChange,
                labelRes = R.string.compass_input_yield,
                tag = "input_yield_grams",
                modifier = Modifier.fillMaxWidth(),
            )
            SolverNumberField(
                value = tdsText,
                onValueChange = onTdsChange,
                labelRes = R.string.compass_input_tds,
                tag = "input_tds_percent",
                modifier = Modifier.fillMaxWidth(),
            )
        }
    } else {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SolverNumberField(
                value = doseText,
                onValueChange = onDoseChange,
                labelRes = R.string.compass_input_dose,
                tag = "input_dose_grams",
                modifier = Modifier.weight(1f),
            )
            SolverNumberField(
                value = yieldText,
                onValueChange = onYieldChange,
                labelRes = R.string.compass_input_yield,
                tag = "input_yield_grams",
                modifier = Modifier.weight(1f),
            )
            SolverNumberField(
                value = tdsText,
                onValueChange = onTdsChange,
                labelRes = R.string.compass_input_tds,
                tag = "input_tds_percent",
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun SolverNumberField(
    value: String,
    onValueChange: (String) -> Unit,
    labelRes: Int,
    tag: String,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(stringResource(labelRes)) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = modifier.testTag(tag),
    )
}

@Composable
private fun MetricSummaryBox(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(14.dp),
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
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}
