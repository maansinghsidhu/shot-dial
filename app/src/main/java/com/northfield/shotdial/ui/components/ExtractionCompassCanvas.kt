package com.northfield.shotdial.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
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
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.northfield.shotdial.R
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

    val colors = CompassColors(
        primary = MaterialTheme.colorScheme.primary,
        secondary = MaterialTheme.colorScheme.secondary,
        tertiary = MaterialTheme.colorScheme.tertiary,
        grid = MaterialTheme.colorScheme.outlineVariant,
    )

    val xDesc = String.format(Locale.US, "%.2f", compassX)
    val yDesc = String.format(Locale.US, "%.2f", compassY)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .sizeIn(maxWidth = 340.dp)
            .aspectRatio(1f)
            .testTag("extraction_compass_canvas")
            .semantics {
                contentDescription = "2D Extraction Compass at X $xDesc and Y $yDesc. Tap to adjust taste target."
            },
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = MaterialTheme.shapes.large,
            modifier = Modifier.fillMaxSize(),
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                CompassCanvasInteractive(
                    zoom = zoom,
                    panX = panX,
                    panY = panY,
                    compassX = compassX,
                    compassY = compassY,
                    historicalShots = historicalShots,
                    colors = colors,
                    onTransform = { z, px, py ->
                        zoom = z
                        panX = px
                        panY = py
                    },
                    onTapNormalized = onCompassTap,
                )
                CompassCardinalOverlay(
                    zoom = zoom,
                    inkMuted = MaterialTheme.colorScheme.onSurfaceVariant,
                    onResetZoom = {
                        zoom = 1f
                        panX = 0f
                        panY = 0f
                    },
                )
            }
        }
    }
}

@Composable
private fun CompassCanvasInteractive(
    zoom: Float,
    panX: Float,
    panY: Float,
    compassX: Float,
    compassY: Float,
    historicalShots: List<ShotLog>,
    colors: CompassColors,
    onTransform: (Float, Float, Float) -> Unit,
    onTapNormalized: (Float, Float) -> Unit,
) {
    val latestZoom by rememberUpdatedState(zoom)
    val latestPanX by rememberUpdatedState(panX)
    val latestPanY by rememberUpdatedState(panY)

    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    do {
                        val event = awaitPointerEvent()
                        val pointerCount = event.changes.count { it.pressed }
                        if (latestZoom > 1.01f || pointerCount >= 2) {
                            val zoomChange = event.calculateZoom()
                            val pan = event.calculatePan()
                            val nextZoom = (latestZoom * zoomChange).coerceIn(1f, 2.4f)
                            val maxPan = (size.width * (nextZoom - 1f)) / 2f
                            onTransform(
                                nextZoom,
                                (latestPanX + pan.x).coerceIn(-maxPan, maxPan),
                                (latestPanY + pan.y).coerceIn(-maxPan, maxPan),
                            )
                            event.changes.forEach { if (it.positionChanged()) it.consume() }
                        }
                    } while (event.changes.any { it.pressed })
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
                        onTapNormalized(nx, ny)
                    }
                }
            },
    ) {
        drawCompassGridAndShots(
            cx = size.width / 2f + panX,
            cy = size.height / 2f + panY,
            halfSpan = (size.minDimension * 0.42f) * zoom,
            compassX = compassX,
            compassY = compassY,
            historicalShots = historicalShots,
            colors = colors,
        )
    }
}

private fun DrawScope.drawCompassGridAndShots(
    cx: Float,
    cy: Float,
    halfSpan: Float,
    compassX: Float,
    compassY: Float,
    historicalShots: List<ShotLog>,
    colors: CompassColors,
) {
    val center = Offset(cx, cy)
    drawCircle(color = colors.grid, radius = halfSpan, center = center, style = Stroke(width = 1.5.dp.toPx()))
    drawCircle(
        color = colors.grid.copy(alpha = 0.55f),
        radius = halfSpan * 0.62f,
        center = center,
        style = Stroke(width = 1.dp.toPx()),
    )
    drawCircle(color = colors.secondary.copy(alpha = 0.22f), radius = halfSpan * 0.28f, center = center)
    drawCircle(
        color = colors.secondary,
        radius = halfSpan * 0.28f,
        center = center,
        style = Stroke(width = 2.dp.toPx()),
    )
    drawLine(color = colors.grid, start = Offset(cx - halfSpan, cy), end = Offset(cx + halfSpan, cy), strokeWidth = 1.5.dp.toPx())
    drawLine(color = colors.grid, start = Offset(cx, cy - halfSpan), end = Offset(cx, cy + halfSpan), strokeWidth = 1.5.dp.toPx())

    historicalShots.take(12).forEach { shot ->
        val sx = cx + shot.compassX * halfSpan
        val sy = cy - shot.compassY * halfSpan
        drawCircle(color = colors.tertiary.copy(alpha = 0.7f), radius = 4.5.dp.toPx(), center = Offset(sx, sy))
    }

    val px = cx + compassX * halfSpan
    val py = cy - compassY * halfSpan
    drawLine(
        color = colors.primary.copy(alpha = 0.75f),
        start = Offset(px, py),
        end = center,
        strokeWidth = 2.dp.toPx(),
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f),
    )
    drawCircle(color = colors.primary.copy(alpha = 0.25f), radius = 15.dp.toPx(), center = Offset(px, py))
    drawCircle(color = colors.primary, radius = 7.dp.toPx(), center = Offset(px, py))
}

@Composable
private fun BoxScope.CompassCardinalOverlay(
    zoom: Float,
    inkMuted: Color,
    onResetZoom: () -> Unit,
) {
    Text(
        text = stringResource(R.string.compass_strong),
        style = MaterialTheme.typography.labelSmall,
        color = inkMuted,
        modifier = Modifier.align(Alignment.TopCenter).padding(top = 8.dp, end = if (zoom > 1.05f) 56.dp else 0.dp),
    )
    Text(
        text = stringResource(R.string.compass_weak),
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
        Text(stringResource(R.string.compass_sour), style = MaterialTheme.typography.labelSmall, color = inkMuted)
        Text(stringResource(R.string.compass_bitter), style = MaterialTheme.typography.labelSmall, color = inkMuted)
    }
    if (zoom > 1.05f) {
        TextButton(
            onClick = onResetZoom,
            modifier = Modifier.align(Alignment.TopEnd).padding(4.dp),
        ) {
            Text(stringResource(R.string.btn_reset), style = MaterialTheme.typography.labelSmall)
        }
    }
}

private data class CompassColors(
    val primary: Color,
    val secondary: Color,
    val tertiary: Color,
    val grid: Color,
)
