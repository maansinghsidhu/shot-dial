package com.northfield.shotdial.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.northfield.shotdial.domain.model.BrewMethod
import com.northfield.shotdial.domain.model.TimerPhase
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ShotTimerDialCanvas(
    method: BrewMethod,
    elapsedSeconds: Double,
    phase: TimerPhase,
    hapticsEnabled: Boolean,
    doseGrams: Double,
    targetYieldGrams: Double,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    LaunchedEffect(phase, hapticsEnabled) {
        if (hapticsEnabled && phase != TimerPhase.IDLE) {
            val feedback = if (phase == TimerPhase.FIRST_DROP || phase == TimerPhase.BLOOM) {
                HapticFeedbackType.LongPress
            } else {
                HapticFeedbackType.TextHandleMove
            }
            haptics.performHapticFeedback(feedback)
        }
    }

    val cycleSeconds = if (method == BrewMethod.ESPRESSO) 36f else 180f
    val rawFraction = (elapsedSeconds.toFloat() / cycleSeconds).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = rawFraction,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "timerDialProgress",
    )

    val colors = DialColors(
        primary = MaterialTheme.colorScheme.primary,
        secondary = MaterialTheme.colorScheme.secondary,
        tertiary = MaterialTheme.colorScheme.tertiary,
        track = MaterialTheme.colorScheme.surfaceContainerHigh,
        tick = MaterialTheme.colorScheme.outlineVariant,
    )

    val formattedTime = String.format(Locale.US, "%04.1fs", elapsedSeconds)
    val phaseLabel = phaseLabel(phase)
    val ratioText = String.format(Locale.US, "1:%.1f", targetYieldGrams / doseGrams.coerceAtLeast(1.0))

    Box(
        modifier = modifier
            .fillMaxWidth()
            .sizeIn(maxWidth = 320.dp)
            .aspectRatio(1f)
            .testTag("shot_timer_dial_canvas")
            .semantics {
                contentDescription = "Shot timer $formattedTime, phase $phaseLabel, target ratio $ratioText"
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(12.dp)) {
            drawDialRings(method, animatedProgress, colors)
        }
        DialCenterReadout(
            phaseLabel = phaseLabel,
            formattedTime = formattedTime,
            doseGrams = doseGrams,
            targetYieldGrams = targetYieldGrams,
            ratioText = ratioText,
        )
    }
}

private fun DrawScope.drawDialRings(
    method: BrewMethod,
    animatedProgress: Float,
    colors: DialColors,
) {
    val center = Offset(size.width / 2f, size.height / 2f)
    val outerRadius = size.minDimension / 2f
    val strokePx = 18.dp.toPx()

    drawRadialTicks(center, outerRadius, colors.primary, colors.tick)

    val ringRadius = outerRadius - 24.dp.toPx()
    val arcTopLeft = Offset(center.x - ringRadius, center.y - ringRadius)
    val arcSize = Size(ringRadius * 2f, ringRadius * 2f)

    drawArc(
        color = colors.track,
        startAngle = -90f,
        sweepAngle = 360f,
        useCenter = false,
        topLeft = arcTopLeft,
        size = arcSize,
        style = Stroke(width = strokePx, cap = StrokeCap.Round),
    )

    val windowStart = if (method == BrewMethod.ESPRESSO) {
        -90f + (24f / 36f) * 360f
    } else {
        -90f + (135f / 180f) * 360f
    }
    val windowSweep = if (method == BrewMethod.ESPRESSO) (8f / 36f) * 360f else (35f / 180f) * 360f
    drawArc(
        color = colors.secondary.copy(alpha = 0.35f),
        startAngle = windowStart,
        sweepAngle = windowSweep,
        useCenter = false,
        topLeft = arcTopLeft,
        size = arcSize,
        style = Stroke(width = strokePx, cap = StrokeCap.Butt),
    )

    if (animatedProgress > 0.005f) {
        drawActiveProgressArc(center, ringRadius, arcTopLeft, arcSize, strokePx, animatedProgress, colors)
    }

    drawCircle(
        color = colors.tick.copy(alpha = 0.55f),
        radius = ringRadius - 22.dp.toPx(),
        center = center,
        style = Stroke(width = 1.5.dp.toPx()),
    )
}

private fun DrawScope.drawRadialTicks(center: Offset, outerRadius: Float, primary: Color, tick: Color) {
    for (i in 0 until 60) {
        val angleRad = Math.toRadians((i * 6.0) - 90.0)
        val isMajor = i % 5 == 0
        val innerR = outerRadius - if (isMajor) 14.dp.toPx() else 8.dp.toPx()
        val start = Offset(
            x = center.x + (innerR * cos(angleRad)).toFloat(),
            y = center.y + (innerR * sin(angleRad)).toFloat(),
        )
        val end = Offset(
            x = center.x + (outerRadius * cos(angleRad)).toFloat(),
            y = center.y + (outerRadius * sin(angleRad)).toFloat(),
        )
        drawLine(
            color = if (isMajor) primary.copy(alpha = 0.65f) else tick,
            start = start,
            end = end,
            strokeWidth = if (isMajor) 2.dp.toPx() else 1.dp.toPx(),
        )
    }
}

private fun DrawScope.drawActiveProgressArc(
    center: Offset,
    ringRadius: Float,
    arcTopLeft: Offset,
    arcSize: Size,
    strokePx: Float,
    animatedProgress: Float,
    colors: DialColors,
) {
    drawArc(
        brush = Brush.sweepGradient(
            0.0f to colors.tertiary,
            0.5f to colors.primary,
            1.0f to colors.secondary,
            center = center,
        ),
        startAngle = -90f,
        sweepAngle = animatedProgress * 360f,
        useCenter = false,
        topLeft = arcTopLeft,
        size = arcSize,
        style = Stroke(width = strokePx, cap = StrokeCap.Round),
    )

    val tipAngle = Math.toRadians((-90f + animatedProgress * 360f).toDouble())
    val tipOffset = Offset(
        x = center.x + (ringRadius * cos(tipAngle)).toFloat(),
        y = center.y + (ringRadius * sin(tipAngle)).toFloat(),
    )
    drawCircle(color = colors.primary, radius = 7.dp.toPx(), center = tipOffset)
}

@Composable
private fun DialCenterReadout(
    phaseLabel: String,
    formattedTime: String,
    doseGrams: Double,
    targetYieldGrams: Double,
    ratioText: String,
) {
    val doseStr = String.format(Locale.US, "%.1f", doseGrams)
    val yieldStr = String.format(Locale.US, "%.0f", targetYieldGrams)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Surface(
            color = MaterialTheme.colorScheme.secondaryContainer,
            shape = MaterialTheme.shapes.small,
        ) {
            Text(
                text = phaseLabel,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        val timerTextStyle = if (LocalDensity.current.fontScale > 1.25f) {
            MaterialTheme.typography.headlineLarge
        } else {
            MaterialTheme.typography.displayLarge
        }
        Text(
            text = formattedTime,
            style = timerTextStyle,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            modifier = Modifier.testTag("timer_elapsed_text"),
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "${doseStr}g -> ${yieldStr}g ($ratioText)",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private data class DialColors(
    val primary: Color,
    val secondary: Color,
    val tertiary: Color,
    val track: Color,
    val tick: Color,
)

fun phaseLabel(phase: TimerPhase): String = when (phase) {
    TimerPhase.IDLE -> "READY"
    TimerPhase.PRE_INFUSION -> "PRE-INFUSION"
    TimerPhase.RAMP -> "PRESSURE RAMP"
    TimerPhase.FIRST_DROP -> "FIRST DROP"
    TimerPhase.PULL -> "EXTRACTION PULL"
    TimerPhase.BLOOM -> "CO2 BLOOM"
    TimerPhase.POUR_PULSE_1 -> "POUR PULSE 1"
    TimerPhase.POUR_PULSE_2 -> "POUR PULSE 2"
    TimerPhase.DRAWDOWN -> "DRAWDOWN"
    TimerPhase.COMPLETE -> "SHOT COMPLETE"
}
