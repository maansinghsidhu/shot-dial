package com.northfield.shotdial.domain.engine

import com.northfield.shotdial.domain.model.GrinderProfile
import com.northfield.shotdial.domain.model.RoastLevel
import kotlin.math.roundToInt

data class GrinderTranslation(
    val sourceMicrons: Int,
    val targetClick: Float,
    val targetMicrons: Int,
    val deltaMicrons: Int,
)

enum class DegasReadiness(val label: String) {
    RESTING("Too Fresh · High CO2"),
    PEAK_WINDOW("Peak Degas Window"),
    MATURE("Mature · Tighten Grind"),
}

data class DegasStatus(
    val daysOffRoast: Int,
    val readiness: DegasReadiness,
    val co2RetentionPercent: Int,
    val recommendedMicronShift: Int,
    val summary: String,
)

data class DegasCurvePoint(
    val day: Int,
    val co2RetentionPercent: Int,
    val flavorScorePercent: Int,
)

object GrinderEngine {

    fun defaultCatalog(nowMillis: Long = 0L): List<GrinderProfile> =
        defaultManualBurrs(nowMillis) + defaultElectricBurrs(nowMillis)

    private fun defaultManualBurrs(nowMillis: Long): List<GrinderProfile> = listOf(
        GrinderProfile(
            id = "grinder_1zpresso_j_ultra",
            name = "1Zpresso J-Ultra",
            burrType = "48mm Coated Steel (8 µm/click)",
            minClick = 0f,
            maxClick = 160f,
            micronsPerClick = 8f,
            zeroOffsetMicrons = 80,
            currentClick = 24f,
            isStepless = false,
            isActive = true,
            updatedAtMillis = nowMillis,
        ),
        GrinderProfile(
            id = "grinder_comandante_c40",
            name = "Comandante C40 MK4",
            burrType = "39mm Nitro Blade (30 µm/click)",
            minClick = 0f,
            maxClick = 45f,
            micronsPerClick = 30f,
            zeroOffsetMicrons = 60,
            currentClick = 9f,
            isStepless = false,
            isActive = false,
            updatedAtMillis = nowMillis,
        ),
        GrinderProfile(
            id = "grinder_comandante_redclix",
            name = "Comandante Red Clix",
            burrType = "39mm Red Clix (15 µm/click)",
            minClick = 0f,
            maxClick = 90f,
            micronsPerClick = 15f,
            zeroOffsetMicrons = 60,
            currentClick = 16f,
            isStepless = false,
            isActive = false,
            updatedAtMillis = nowMillis,
        ),
        GrinderProfile(
            id = "grinder_1zpresso_k_ultra",
            name = "1Zpresso K-Ultra",
            burrType = "48mm Heptagonal (20 µm/click)",
            minClick = 0f,
            maxClick = 100f,
            micronsPerClick = 20f,
            zeroOffsetMicrons = 90,
            currentClick = 28f,
            isStepless = false,
            isActive = false,
            updatedAtMillis = nowMillis,
        ),
    )

    private fun defaultElectricBurrs(nowMillis: Long): List<GrinderProfile> = listOf(
        GrinderProfile(
            id = "grinder_niche_zero",
            name = "Niche Zero",
            burrType = "63mm Mazzer Kony (16 µm/unit)",
            minClick = 0f,
            maxClick = 50f,
            micronsPerClick = 16f,
            zeroOffsetMicrons = 70,
            currentClick = 14.5f,
            isStepless = true,
            isActive = false,
            updatedAtMillis = nowMillis,
        ),
        GrinderProfile(
            id = "grinder_df64_gen2",
            name = "DF64 Gen 2 (DLC)",
            burrType = "64mm Flat DLC (10 µm/unit)",
            minClick = 0f,
            maxClick = 90f,
            micronsPerClick = 10f,
            zeroOffsetMicrons = 100,
            currentClick = 16.0f,
            isStepless = true,
            isActive = false,
            updatedAtMillis = nowMillis,
        ),
    )

    fun clicksToMicrons(profile: GrinderProfile, click: Float): Int {
        val clamped = click.coerceIn(profile.minClick, profile.maxClick)
        return (profile.zeroOffsetMicrons + (clamped * profile.micronsPerClick)).roundToInt()
    }

    fun micronsToClicks(profile: GrinderProfile, targetMicrons: Int): Float {
        if (profile.micronsPerClick <= 0f) return profile.minClick
        val raw = (targetMicrons - profile.zeroOffsetMicrons) / profile.micronsPerClick
        val clamped = raw.coerceIn(profile.minClick, profile.maxClick)
        return if (profile.isStepless) {
            (clamped * 2f).roundToInt() / 2f
        } else {
            clamped.roundToInt().toFloat()
        }
    }

    fun translateGrindAcrossGrinders(
        from: GrinderProfile,
        fromClick: Float,
        to: GrinderProfile,
    ): GrinderTranslation {
        val sourceMicrons = clicksToMicrons(from, fromClick)
        val targetClick = micronsToClicks(to, sourceMicrons)
        val targetMicrons = clicksToMicrons(to, targetClick)
        return GrinderTranslation(
            sourceMicrons = sourceMicrons,
            targetClick = targetClick,
            targetMicrons = targetMicrons,
            deltaMicrons = targetMicrons - sourceMicrons,
        )
    }

    fun degassingCurve(daysOffRoast: Int, roastLevel: RoastLevel): DegasStatus {
        val days = daysOffRoast.coerceIn(0, 60)
        val decayRate = when (roastLevel) {
            RoastLevel.LIGHT -> 0.085
            RoastLevel.MEDIUM_LIGHT -> 0.10
            RoastLevel.MEDIUM -> 0.12
            RoastLevel.MEDIUM_DARK -> 0.14
            RoastLevel.DARK -> 0.17
        }
        val co2Retention = (100.0 * kotlin.math.exp(-decayRate * days)).roundToInt().coerceIn(4, 100)

        return when {
            days < roastLevel.peakStartDay -> {
                val shift = ((roastLevel.peakStartDay - days) * 3).coerceIn(5, 25)
                DegasStatus(
                    daysOffRoast = days,
                    readiness = DegasReadiness.RESTING,
                    co2RetentionPercent = co2Retention,
                    recommendedMicronShift = shift,
                    summary = "High CO2 puffing: extend pre-infusion/bloom or open grind +$shift µm.",
                )
            }
            days <= roastLevel.peakEndDay -> {
                DegasStatus(
                    daysOffRoast = days,
                    readiness = DegasReadiness.PEAK_WINDOW,
                    co2RetentionPercent = co2Retention,
                    recommendedMicronShift = 0,
                    summary = "Optimal CO2 balance (${roastLevel.peakStartDay}–${roastLevel.peakEndDay}d). Baseline grind holds.",
                )
            }
            else -> {
                val daysPast = days - roastLevel.peakEndDay
                val shift = -(daysPast * 1.5).roundToInt().coerceIn(5, 35)
                DegasStatus(
                    daysOffRoast = days,
                    readiness = DegasReadiness.MATURE,
                    co2RetentionPercent = co2Retention,
                    recommendedMicronShift = shift,
                    summary = "Lower CO2 resistance: tighten grind $shift µm to preserve shot time.",
                )
            }
        }
    }

    fun degasCurvePoints(roastLevel: RoastLevel): List<DegasCurvePoint> {
        val midPeak = (roastLevel.peakStartDay + roastLevel.peakEndDay) / 2.0
        return (0..40 step 2).map { day ->
            val degas = degassingCurve(day, roastLevel)
            val dist = kotlin.math.abs(day - midPeak)
            val spread = ((roastLevel.peakEndDay - roastLevel.peakStartDay) / 1.4).coerceAtLeast(4.0)
            val flavor = (100.0 * kotlin.math.exp(-(dist * dist) / (2.0 * spread * spread))).roundToInt()
                .coerceIn(20, 100)
            DegasCurvePoint(
                day = day,
                co2RetentionPercent = degas.co2RetentionPercent,
                flavorScorePercent = flavor,
            )
        }
    }
}
