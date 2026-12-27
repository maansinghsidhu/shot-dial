package com.northfield.shotdial.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.northfield.shotdial.domain.model.ShotLog
import java.util.Locale

@Composable
fun ExtractionCompassCanvas(
    compassX: Float,
    compassY: Float,
    historicalShots: List<ShotLog>,
    onCompassTap: (Float, Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    var zoom by remember { mutableFloatStateOf(1f) }
    var panX by remember { mutableFloatStateOf(0f) }
    var panY by remember { mutableFloatStateOf(0f) }

    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary = MaterialTheme.colorScheme.tertiary
    val surfaceColor = MaterialTheme.colorScheme.surfaceContainerLow
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val inkMuted = MaterialTheme.colorScheme.onSurfaceVariant

    Box(
        modifier = modifier
            .fillMaxWidth()
            .sizeIn(maxWidth = 340.dp)
            .aspectRatio(1f)
            .testTag("extraction_compass_canvas")
            .semantics {
                contentDescription = "2D Extraction Compass at X ${String.format(Locale.US, "%.2f", compassX)} " +
                    "and Y ${String.format(Locale.US, "%.2f", compassY)}. Tap to adjust taste target."
            },
    ) {
        Surface(
            color = surfaceColor,
            shape = MaterialTheme.shapes.large,
            modifier = Modifier.fillMaxSize(),
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectTransformGestures { _, pan, zoomChange, _ ->
                                val nextZoom = (zoom * zoomChange).coerceIn(1f, 2.4f)
                                val maxPan = (size.width * (nextZoom - 1f)) / 2f
                                zoom = nextZoom
                                panX = (panX + pan.x).coerceIn(-maxPan, maxPan)
                                panY = (panY + pan.y).coerceIn(-maxPan, maxPan)
                            }
                        }
                        .pointerInput(zoom, panX, panY) {
                            detectTapGestures { offset ->
                                val cx = size.width / 2f + panX
                                val cy = size.height / 2f + panY
                                val halfSpan = (minOf(size.width, size.height) * 0.42f) * zoom
                                if (halfSpan > 1f) {
                                    val nx = ((offset.x - cx) / halfSpan).coerceIn(-1f, 1f)
                                    val ny = (-(offset.y - cy) / halfSpan).coerceIn(-1f, 1f)
                                    onCompassTap(nx, ny)
                                }
                            }
                        },
                ) {
                    val cx = size.width / 2f + panX
                    val cy = size.height / 2f + panY
                    val halfSpan = (size.minDimension * 0.42f) * zoom

                    // Outer calibration frame
                    drawCircle(
                        color = gridColor,
                        radius = halfSpan,
                        center = Offset(cx, cy),
                        style = Stroke(width = 1.5.dp.toPx()),
                    )
                    drawCircle(
                        color = gridColor.copy(alpha = 0.55f),
                        radius = halfSpan * 0.62f,
                        center = Offset(cx, cy),
                        style = Stroke(width = 1.dp.toPx()),
                    )

                    // Sweet spot bullseye
                    drawCircle(
                        color = secondary.copy(alpha = 0.22f),
                        radius = halfSpan * 0.28f,
                        center = Offset(cx, cy),
                    )
                    drawCircle(
                        color = secondary,
                        radius = halfSpan * 0.28f,
                        center = Offset(cx, cy),
                        style = Stroke(width = 2.dp.toPx()),
                    )

                    // Orthogonal Sour/Bitter & Weak/Strong axes
                    drawLine(
                        color = gridColor,
                        start = Offset(cx - halfSpan, cy),
                        end = Offset(cx + halfSpan, cy),
                        strokeWidth = 1.5.dp.toPx(),
                    )
                    drawLine(
                        color = gridColor,
                        start = Offset(cx, cy - halfSpan),
                        end = Offset(cx, cy + halfSpan),
                        strokeWidth = 1.5.dp.toPx(),
                    )

                    // Historical shot points
                    historicalShots.take(12).forEach { shot ->
                        val sx = cx + shot.compassX * halfSpan
                        val sy = cy - shot.compassY * halfSpan
                        drawCircle(
                            color = tertiary.copy(alpha = 0.7f),
                            radius = 4.5.dp.toPx(),
                            center = Offset(sx, sy),
                        )
                    }

                    // Active reticle & correction vector toward center sweet spot
                    val px = cx + compassX * halfSpan
                    val py = cy - compassY * halfSpan
                    drawLine(
                        color = primary.copy(alpha = 0.75f),
                        start = Offset(px, py),
                        end = Offset(cx, cy),
                        strokeWidth = 2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f),
                    )
                    drawCircle(
                        color = primary.copy(alpha = 0.25f),
                        radius = 15.dp.toPx(),
                        center = Offset(px, py),
                    )
                    drawCircle(
                        color = primary,
                        radius = 7.dp.toPx(),
                        center = Offset(px, py),
                    )
                }

                // Compass cardinal labels
                Text(
                    text = "STRONG",
                    style = MaterialTheme.typography.labelSmall,
                    color = inkMuted,
                    modifier = Modifier.align(Alignment.TopCenter).padding(top = 8.dp),
                )
                Text(
                    text = "WEAK",
                    style = MaterialTheme.typography.labelSmall,
                    color = inkMuted,
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.Center)
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("SOUR", style = MaterialTheme.typography.labelSmall, color = inkMuted)
                    Text("BITTER", style = MaterialTheme.typography.labelSmall, color = inkMuted)
                }

                if (zoom > 1.05f) {
                    TextButton(
                        onClick = {
                            zoom = 1f
                            panX = 0f
                            panY = 0f
                        },
                        modifier = Modifier.align(Alignment.TopEnd).padding(4.dp),
                    ) {
                        Text("Reset", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}
