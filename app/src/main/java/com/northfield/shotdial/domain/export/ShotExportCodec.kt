package com.northfield.shotdial.domain.export

import com.northfield.shotdial.domain.model.CoffeeBean
import com.northfield.shotdial.domain.model.GrinderProfile
import com.northfield.shotdial.domain.model.ShotDialBackup
import com.northfield.shotdial.domain.model.ShotLog
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.Locale

object ShotExportCodec {

    const val MAX_IMPORT_BYTES = 2_000_000
    const val MAX_BEANS = 500
    const val MAX_GRINDERS = 100
    const val MAX_SHOTS = 5_000

    private val jsonCodec = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun sanitizeCsvCell(raw: String): String {
        val trimmedStart = raw.trimStart { it.isWhitespace() || it == '\r' || it == '\n' }
        val neutralized = if (isFormulaTrigger(trimmedStart, raw)) "'$raw" else raw

        val needsQuotes = neutralized.contains(',') ||
            neutralized.contains('"') ||
            neutralized.contains('\n') ||
            neutralized.contains('\r')
        return if (needsQuotes) {
            "\"${neutralized.replace("\"", "\"\"")}\""
        } else {
            neutralized
        }
    }

    private fun isFormulaTrigger(trimmedStart: String, raw: String): Boolean {
        val firstTrimmed = trimmedStart.firstOrNull()
        val firstRaw = raw.firstOrNull()
        return firstTrimmed in setOf('=', '+', '-', '@', '|') ||
            firstRaw == '\t' ||
            firstRaw == '\r' ||
            firstRaw == '\n'
    }

    fun exportShotsToCsv(
        shots: List<ShotLog>,
        beansById: Map<String, CoffeeBean>,
        grindersById: Map<String, GrinderProfile>,
    ): String {
        val header = listOf(
            "id",
            "method",
            "bean",
            "roaster",
            "grinder",
            "click",
            "microns",
            "dose_g",
            "yield_g",
            "ratio",
            "time_s",
            "tds_pct",
            "ey_pct",
            "rating",
            "notes",
        ).joinToString(",")

        val rows = shots.map { shot ->
            val bean = beansById[shot.beanId]
            val grinder = grindersById[shot.grinderId]
            listOf(
                shot.id,
                shot.method.name,
                bean?.name ?: shot.beanId,
                bean?.roaster.orEmpty(),
                grinder?.name ?: shot.grinderId,
                String.format(Locale.US, "%.1f", shot.grinderClick),
                shot.grinderMicrons.toString(),
                String.format(Locale.US, "%.1f", shot.doseGrams),
                String.format(Locale.US, "%.1f", shot.yieldGrams),
                String.format(Locale.US, "%.2f", shot.brewRatio),
                String.format(Locale.US, "%.1f", shot.brewTimeSeconds),
                shot.tdsPercent?.let { String.format(Locale.US, "%.2f", it) }.orEmpty(),
                shot.extractionYieldPercent?.let { String.format(Locale.US, "%.2f", it) }.orEmpty(),
                shot.rating.toString(),
                shot.notes,
            ).joinToString(",") { sanitizeCsvCell(it) }
        }
        return (listOf(header) + rows).joinToString("\n")
    }

    fun exportDialInCardMarkdown(
        bean: CoffeeBean,
        grinder: GrinderProfile,
        latestShot: ShotLog?,
    ): String = buildString {
        appendLine("# ShotDial Recipe Card — ${bean.name}")
        appendLine("- **Roaster:** ${bean.roaster} (${bean.origin}, ${bean.process})")
        appendLine("- **Roast Level:** ${bean.roastLevel.label} · Target ${bean.recommendedMicrons} µm")
        appendLine("- **Grinder:** ${grinder.name} @ ${String.format(Locale.US, "%.1f", grinder.currentClick)} clicks")
        if (latestShot != null) {
            appendLine("- **Method:** ${latestShot.method.name}")
            appendLine(
                "- **Dose / Yield:** ${String.format(Locale.US, "%.1f", latestShot.doseGrams)}g -> " +
                    "${String.format(Locale.US, "%.1f", latestShot.yieldGrams)}g " +
                    "(1:${String.format(Locale.US, "%.2f", latestShot.brewRatio)})",
            )
            appendLine("- **Shot Time:** ${String.format(Locale.US, "%.1f", latestShot.brewTimeSeconds)}s")
            latestShot.extractionYieldPercent?.let { ey ->
                appendLine("- **Extraction Yield:** ${String.format(Locale.US, "%.2f", ey)}%")
            }
            if (latestShot.notes.isNotBlank()) {
                appendLine("- **Tasting Notes:** ${latestShot.notes}")
            }
        }
    }.trimEnd()

    fun exportBackupJson(
        beans: List<CoffeeBean>,
        grinders: List<GrinderProfile>,
        shots: List<ShotLog>,
        exportedAtMillis: Long,
    ): String {
        val backup = ShotDialBackup(
            schemaVersion = 1,
            exportedAtMillis = exportedAtMillis,
            beans = beans,
            grinders = grinders,
            shots = shots,
        )
        return jsonCodec.encodeToString(backup)
    }

    fun importBackupJson(rawJson: String): Result<ShotDialBackup> {
        if (rawJson.isBlank()) {
            return Result.failure(IllegalArgumentException("Backup file is empty."))
        }
        if (rawJson.toByteArray(Charsets.UTF_8).size > MAX_IMPORT_BYTES) {
            return Result.failure(IllegalArgumentException("Backup exceeds 2 MB safety limit."))
        }
        return runCatching {
            val parsed = jsonCodec.decodeFromString<ShotDialBackup>(rawJson)
            require(parsed.beans.size <= MAX_BEANS) { "Backup exceeds $MAX_BEANS beans limit." }
            require(parsed.grinders.size <= MAX_GRINDERS) { "Backup exceeds $MAX_GRINDERS grinders limit." }
            require(parsed.shots.size <= MAX_SHOTS) { "Backup exceeds $MAX_SHOTS shots limit." }
            parsed.copy(
                beans = parsed.beans.filter { it.id.isNotBlank() && it.name.isNotBlank() },
                grinders = parsed.grinders
                    .filter { it.id.isNotBlank() && it.name.isNotBlank() && it.micronsPerClick > 0f }
                    .map { g ->
                        val minC = minOf(g.minClick, g.maxClick)
                        val maxC = maxOf(g.minClick, g.maxClick).coerceAtLeast(minC + 1f)
                        g.copy(minClick = minC, maxClick = maxC, currentClick = g.currentClick.coerceIn(minC, maxC))
                    },
                shots = parsed.shots.filter { it.id.isNotBlank() && it.doseGrams > 0.0 },
            )
        }
    }
}
