package com.northfield.shotdial.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.northfield.shotdial.domain.engine.GrinderEngine
import com.northfield.shotdial.domain.model.RoastLevel

@Composable
fun DegassingCurveCanvas(
    roastLevel: RoastLevel,
    daysOffRoast: Int,
    modifier: Modifier = Modifier,
) {
    val points = GrinderEngine.degasCurvePoints(roastLevel)
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val grid = MaterialTheme.colorScheme.outlineVariant

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = MaterialTheme.shapes.medium,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "CO2 DEGASSING & PEAK WINDOW",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "Day $daysOffRoast (${roastLevel.label})",
                    style = MaterialTheme.typography.labelMedium,
                    color = primary,
                )
            }
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .padding(top = 8.dp),
            ) {
                val w = size.width
                val h = size.height
                val peakStartX = (roastLevel.peakStartDay / 40f).coerceIn(0f, 1f) * w
                val peakEndX = (roastLevel.peakEndDay / 40f).coerceIn(0f, 1f) * w

                drawRect(
                    color = secondary.copy(alpha = 0.16f),
                    topLeft = Offset(peakStartX, 0f),
                    size = androidx.compose.ui.geometry.Size(peakEndX - peakStartX, h),
                )

                drawLine(
                    color = grid,
                    start = Offset(0f, h - 1.dp.toPx()),
                    end = Offset(w, h - 1.dp.toPx()),
                    strokeWidth = 1.dp.toPx(),
                )

                val co2Path = Path()
                val flavorPath = Path()
                points.forEachIndexed { index, pt ->
                    val x = (pt.day / 40f).coerceIn(0f, 1f) * w
                    val co2Y = h - (pt.co2RetentionPercent / 100f) * (h * 0.88f)
                    val flY = h - (pt.flavorScorePercent / 100f) * (h * 0.88f)
                    if (index == 0) {
                        co2Path.moveTo(x, co2Y)
                        flavorPath.moveTo(x, flY)
                    } else {
                        co2Path.lineTo(x, co2Y)
                        flavorPath.lineTo(x, flY)
                    }
                }

                drawPath(
                    path = co2Path,
                    color = primary.copy(alpha = 0.6f),
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
                )
                drawPath(
                    path = flavorPath,
                    color = secondary,
                    style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round),
                )

                val markerX = (daysOffRoast.coerceIn(0, 40) / 40f) * w
                drawLine(
                    color = primary,
                    start = Offset(markerX, 0f),
                    end = Offset(markerX, h),
                    strokeWidth = 2.dp.toPx(),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("0d", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Peak ${roastLevel.peakStartDay}-${roastLevel.peakEndDay}d", style = MaterialTheme.typography.labelSmall, color = secondary)
                Text("40d", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
