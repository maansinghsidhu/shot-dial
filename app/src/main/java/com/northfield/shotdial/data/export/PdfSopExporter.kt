package com.northfield.shotdial.data.export

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import com.northfield.shotdial.domain.engine.ExtractionEngine
import com.northfield.shotdial.domain.model.CoffeeBean
import com.northfield.shotdial.domain.model.GrinderProfile
import com.northfield.shotdial.domain.model.ShotLog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.OutputStream
import java.util.Locale

class PdfSopExporter(private val context: Context) {

    suspend fun writeSopPdf(
        outputStream: OutputStream,
        bean: CoffeeBean,
        grinder: GrinderProfile,
        shots: List<ShotLog>,
        daysOffRoast: Int,
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val document = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page = document.startPage(pageInfo)
            drawSopPage(page.canvas, bean, grinder, shots, daysOffRoast)
            document.finishPage(page)
            document.use { doc ->
                doc.writeTo(outputStream)
            }
        }
    }

    private fun drawSopPage(
        canvas: Canvas,
        bean: CoffeeBean,
        grinder: GrinderProfile,
        shots: List<ShotLog>,
        daysOffRoast: Int,
    ) {
        val bgPaint = Paint().apply { color = Color.rgb(251, 248, 243) }
        canvas.drawRect(0f, 0f, 595f, 842f, bgPaint)

        val accentPaint = Paint().apply { color = Color.rgb(140, 59, 30) }
        canvas.drawRect(0f, 0f, 595f, 88f, accentPaint)

        val headerTitle = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 22f
            isFakeBoldText = true
        }
        val headerSub = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(250, 220, 209)
            textSize = 11f
        }
        canvas.drawText("SHOTDIAL // CAFE BARISTA DIAL-IN SOP", 36f, 40f, headerTitle)
        canvas.drawText("Northfield Software LTD · Darkroom Studio Extraction Sheet", 36f, 64f, headerSub)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(26, 23, 20)
            textSize = 18f
            isFakeBoldText = true
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(46, 41, 36)
            textSize = 12f
        }
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(140, 59, 30)
            textSize = 11f
            isFakeBoldText = true
        }
        val rulePaint = Paint().apply {
            color = Color.rgb(207, 197, 183)
            strokeWidth = 1.5f
        }

        var y = 128f
        canvas.drawText("${bean.roaster} — ${bean.name}", 36f, y, titlePaint)
        y += 22f
        canvas.drawText(
            "Origin: ${bean.origin}  |  Process: ${bean.process}  |  Altitude: ${bean.altitudeMeters}m  |  Age: ${daysOffRoast}d off roast",
            36f,
            y,
            bodyPaint,
        )
        y += 18f
        canvas.drawText("Tasting Notes: ${bean.tastingNotes.ifBlank { "Balanced crema & sweetness" }}", 36f, y, bodyPaint)
        y += 20f
        canvas.drawLine(36f, y, 559f, y, rulePaint)

        y += 26f
        canvas.drawText("CALIBRATED GRINDER BASELINE", 36f, y, labelPaint)
        y += 18f
        canvas.drawText(
            "${grinder.name} (${grinder.burrType}) — Current Setting: ${String.format(Locale.US, "%.1f", grinder.currentClick)} clicks",
            36f,
            y,
            bodyPaint,
        )
        y += 18f
        canvas.drawText("Recommended Target Grind: ${bean.recommendedMicrons} µm (${bean.roastLevel.label} roast)", 36f, y, bodyPaint)
        y += 20f
        canvas.drawLine(36f, y, 559f, y, rulePaint)

        y += 26f
        canvas.drawText("RECENT DIAL-IN SHOTS (MAX 8)", 36f, y, labelPaint)
        y += 20f

        val recent = shots.take(8)
        if (recent.isEmpty()) {
            canvas.drawText("No shots logged yet for this bean. Pull a baseline shot in ShotDial Timer.", 36f, y, bodyPaint)
        } else {
            recent.forEachIndexed { idx, shot ->
                val eyText = shot.extractionYieldPercent?.let {
                    "EY ${String.format(Locale.US, "%.1f", it)}%"
                } ?: "EY —"
                val advice = ExtractionEngine.assessExtraction(shot.method, shot.compassX, shot.compassY)
                val line = "${idx + 1}. [${shot.method.name}] ${String.format(Locale.US, "%.1f", shot.doseGrams)}g -> " +
                    "${String.format(Locale.US, "%.1f", shot.yieldGrams)}g (1:${String.format(Locale.US, "%.2f", shot.brewRatio)}) " +
                    "in ${String.format(Locale.US, "%.1f", shot.brewTimeSeconds)}s · $eyText · ${shot.grinderMicrons}µm"
                canvas.drawText(line, 36f, y, bodyPaint)
                y += 15f
                canvas.drawText("   Compass: ${advice.headline} | ${advice.guidance}", 36f, y, headerSub.apply { color = Color.rgb(78, 71, 64) })
                y += 22f
            }
        }

        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(117, 107, 96)
            textSize = 10f
        }
        canvas.drawText(
            "Generated by ShotDial (${context.packageName}) — Commercial Barista Dial-In SOP",
            36f,
            808f,
            footerPaint,
        )
    }
}
