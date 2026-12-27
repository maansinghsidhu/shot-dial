package com.northfield.shotdial.domain.engine

import com.northfield.shotdial.domain.model.BrewMethod
import kotlin.math.abs
import kotlin.math.roundToInt

data class CompassPoint(
    val x: Float,
    val y: Float,
)

enum class ExtractionZone {
    SWEET_SPOT,
    UNDER_EXTRACTED_SOUR,
    OVER_EXTRACTED_BITTER,
    UNDER_CONCENTRATED_WEAK,
    OVER_CONCENTRATED_STRONG,
    SOUR_AND_WEAK,
    SOUR_AND_STRONG,
    BITTER_AND_WEAK,
    BITTER_AND_STRONG,
}

data class DialAdjustmentAdvice(
    val zone: ExtractionZone,
    val headline: String,
    val guidance: String,
    val suggestedMicronDelta: Int,
    val suggestedYieldDeltaGrams: Double,
)

object ExtractionEngine {

    private const val ESPRESSO_TARGET_EY = 20.0
    private const val ESPRESSO_EY_SPAN = 3.5
    private const val ESPRESSO_TARGET_TDS = 9.5
    private const val ESPRESSO_TDS_SPAN = 2.8

    private const val POUR_OVER_TARGET_EY = 20.5
    private const val POUR_OVER_EY_SPAN = 3.2
    private const val POUR_OVER_TARGET_TDS = 1.35
    private const val POUR_OVER_TDS_SPAN = 0.25

    private const val SWEET_SPOT_RADIUS = 0.28f

    fun calculateExtractionYield(
        tdsPercent: Double,
        beverageWeightGrams: Double,
        doseWeightGrams: Double,
    ): Double {
        if (doseWeightGrams <= 0.0 || beverageWeightGrams <= 0.0 || tdsPercent <= 0.0) {
            return 0.0
        }
        val rawEy = (tdsPercent * beverageWeightGrams) / doseWeightGrams
        return ((rawEy * 100.0).roundToInt()) / 100.0
    }

    fun calculateBrewRatio(
        beverageWeightGrams: Double,
        doseWeightGrams: Double,
    ): Double {
        if (doseWeightGrams <= 0.0 || beverageWeightGrams <= 0.0) {
            return 0.0
        }
        val rawRatio = beverageWeightGrams / doseWeightGrams
        return ((rawRatio * 100.0).roundToInt()) / 100.0
    }

    fun estimateTds(
        targetEyPercent: Double,
        beverageWeightGrams: Double,
        doseWeightGrams: Double,
    ): Double {
        if (beverageWeightGrams <= 0.0 || doseWeightGrams <= 0.0 || targetEyPercent <= 0.0) {
            return 0.0
        }
        val rawTds = (targetEyPercent * doseWeightGrams) / beverageWeightGrams
        return ((rawTds * 100.0).roundToInt()) / 100.0
    }

    fun compassCoordinatesFromMetrics(
        method: BrewMethod,
        eyPercent: Double,
        tdsPercent: Double,
    ): CompassPoint {
        val targetEy = if (method == BrewMethod.ESPRESSO) ESPRESSO_TARGET_EY else POUR_OVER_TARGET_EY
        val eySpan = if (method == BrewMethod.ESPRESSO) ESPRESSO_EY_SPAN else POUR_OVER_EY_SPAN
        val targetTds = if (method == BrewMethod.ESPRESSO) ESPRESSO_TARGET_TDS else POUR_OVER_TARGET_TDS
        val tdsSpan = if (method == BrewMethod.ESPRESSO) ESPRESSO_TDS_SPAN else POUR_OVER_TDS_SPAN

        val x = ((eyPercent - targetEy) / eySpan).toFloat().coerceIn(-1f, 1f)
        val y = ((tdsPercent - targetTds) / tdsSpan).toFloat().coerceIn(-1f, 1f)
        return CompassPoint(x = x, y = y)
    }

    fun assessExtraction(
        method: BrewMethod,
        compassX: Float,
        compassY: Float,
    ): DialAdjustmentAdvice {
        val x = compassX.coerceIn(-1f, 1f)
        val y = compassY.coerceIn(-1f, 1f)
        val zone = classifyZone(x, y)
        val micronStep = if (method == BrewMethod.ESPRESSO) 18 else 45
        val yieldStep = if (method == BrewMethod.ESPRESSO) 4.0 else 18.0

        val micronDelta = when {
            x < -SWEET_SPOT_RADIUS -> -(abs(x) * micronStep).roundToInt().coerceAtLeast(5)
            x > SWEET_SPOT_RADIUS -> (abs(x) * micronStep).roundToInt().coerceAtLeast(5)
            else -> 0
        }

        val yieldDelta = when {
            y > SWEET_SPOT_RADIUS -> ((abs(y) * yieldStep) * 10.0).roundToInt() / 10.0
            y < -SWEET_SPOT_RADIUS -> -(((abs(y) * yieldStep) * 10.0).roundToInt() / 10.0)
            else -> 0.0
        }

        return DialAdjustmentAdvice(
            zone = zone,
            headline = headlineFor(zone),
            guidance = guidanceFor(zone, micronDelta, yieldDelta),
            suggestedMicronDelta = micronDelta,
            suggestedYieldDeltaGrams = yieldDelta,
        )
    }

    private fun classifyZone(x: Float, y: Float): ExtractionZone {
        val left = x < -SWEET_SPOT_RADIUS
        val right = x > SWEET_SPOT_RADIUS
        val low = y < -SWEET_SPOT_RADIUS
        val high = y > SWEET_SPOT_RADIUS

        return when {
            left && low -> ExtractionZone.SOUR_AND_WEAK
            left && high -> ExtractionZone.SOUR_AND_STRONG
            right && low -> ExtractionZone.BITTER_AND_WEAK
            right && high -> ExtractionZone.BITTER_AND_STRONG
            left -> ExtractionZone.UNDER_EXTRACTED_SOUR
            right -> ExtractionZone.OVER_EXTRACTED_BITTER
            low -> ExtractionZone.UNDER_CONCENTRATED_WEAK
            high -> ExtractionZone.OVER_CONCENTRATED_STRONG
            else -> ExtractionZone.SWEET_SPOT
        }
    }

    private fun headlineFor(zone: ExtractionZone): String = when (zone) {
        ExtractionZone.SWEET_SPOT -> "Sweet Spot Balanced"
        ExtractionZone.UNDER_EXTRACTED_SOUR -> "Under-Extracted · Sour"
        ExtractionZone.OVER_EXTRACTED_BITTER -> "Over-Extracted · Bitter"
        ExtractionZone.UNDER_CONCENTRATED_WEAK -> "Under-Concentrated · Thin"
        ExtractionZone.OVER_CONCENTRATED_STRONG -> "Over-Concentrated · Heavy"
        ExtractionZone.SOUR_AND_WEAK -> "Sour & Thin · Low EY & TDS"
        ExtractionZone.SOUR_AND_STRONG -> "Sour & Syrupy · Low EY / High TDS"
        ExtractionZone.BITTER_AND_WEAK -> "Bitter & Hollow · High EY / Low TDS"
        ExtractionZone.BITTER_AND_STRONG -> "Bitter & Heavy · High EY & TDS"
    }

    private fun guidanceFor(
        zone: ExtractionZone,
        micronDelta: Int,
        yieldDelta: Double,
    ): String {
        if (zone == ExtractionZone.SWEET_SPOT) {
            return "Lock current grind and ratio; repeatability is inside the center bullseye."
        }
        val grindCue = when {
            micronDelta < 0 -> "Grind ${abs(micronDelta)} µm finer"
            micronDelta > 0 -> "Grind $micronDelta µm coarser"
            else -> "Hold grind size"
        }
        val ratioCue = when {
            yieldDelta > 0.0 -> "increase beverage yield by +${yieldDelta}g"
            yieldDelta < 0.0 -> "reduce beverage yield by ${abs(yieldDelta)}g"
            else -> "keep dose & yield constant"
        }
        return "$grindCue and $ratioCue on the next dial-in pull."
    }
}
