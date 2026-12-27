package com.northfield.shotdial.domain

import com.northfield.shotdial.domain.engine.DegasReadiness
import com.northfield.shotdial.domain.engine.ExtractionEngine
import com.northfield.shotdial.domain.engine.ExtractionZone
import com.northfield.shotdial.domain.engine.GrinderEngine
import com.northfield.shotdial.domain.model.BrewMethod
import com.northfield.shotdial.domain.model.RoastLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExtractionAndGrinderTest {

    @Test
    fun `extraction yield and brew ratio handle normal and zero inputs`() {
        val ey = ExtractionEngine.calculateExtractionYield(
            tdsPercent = 9.5,
            beverageWeightGrams = 38.0,
            doseWeightGrams = 18.0,
        )
        assertEquals(20.06, ey, 0.01)
        assertEquals(2.11, ExtractionEngine.calculateBrewRatio(38.0, 18.0), 0.01)
        assertEquals(0.0, ExtractionEngine.calculateExtractionYield(9.5, 38.0, 0.0), 0.0)
        assertEquals(0.0, ExtractionEngine.calculateBrewRatio(38.0, -2.0), 0.0)
    }

    @Test
    fun `compass coordinates and adjustment advice match sweet spot and sour zones`() {
        val center = ExtractionEngine.compassCoordinatesFromMetrics(
            method = BrewMethod.ESPRESSO,
            eyPercent = 20.0,
            tdsPercent = 9.5,
        )
        val centerAdvice = ExtractionEngine.assessExtraction(BrewMethod.ESPRESSO, center.x, center.y)
        assertEquals(ExtractionZone.SWEET_SPOT, centerAdvice.zone)
        assertEquals(0, centerAdvice.suggestedMicronDelta)

        val sourAdvice = ExtractionEngine.assessExtraction(BrewMethod.ESPRESSO, -0.7f, -0.5f)
        assertEquals(ExtractionZone.SOUR_AND_WEAK, sourAdvice.zone)
        assertTrue(sourAdvice.suggestedMicronDelta < 0)
        assertTrue(sourAdvice.suggestedYieldDeltaGrams < 0.0)

        val bitterAdvice = ExtractionEngine.assessExtraction(BrewMethod.POUR_OVER, 0.8f, 0.6f)
        assertEquals(ExtractionZone.BITTER_AND_STRONG, bitterAdvice.zone)
        assertTrue(bitterAdvice.suggestedMicronDelta > 0)
        assertTrue(bitterAdvice.suggestedYieldDeltaGrams > 0.0)
    }

    @Test
    fun `grinder conversion and cross-grinder translation preserve micron equivalence`() {
        val catalog = GrinderEngine.defaultCatalog()
        val jUltra = catalog.first { it.id == "grinder_1zpresso_j_ultra" }
        val comandante = catalog.first { it.id == "grinder_comandante_c40" }

        val jMicrons = GrinderEngine.clicksToMicrons(jUltra, 24f)
        assertEquals(272, jMicrons)

        val translated = GrinderEngine.translateGrindAcrossGrinders(jUltra, 24f, comandante)
        assertEquals(272, translated.sourceMicrons)
        assertEquals(7f, translated.targetClick, 0.1f)
        assertEquals(270, translated.targetMicrons)
    }

    @Test
    fun `degassing curve models resting peak and mature roast age windows`() {
        val resting = GrinderEngine.degassingCurve(daysOffRoast = 2, roastLevel = RoastLevel.LIGHT)
        assertEquals(DegasReadiness.RESTING, resting.readiness)
        assertTrue(resting.recommendedMicronShift > 0)

        val peak = GrinderEngine.degassingCurve(daysOffRoast = 14, roastLevel = RoastLevel.LIGHT)
        assertEquals(DegasReadiness.PEAK_WINDOW, peak.readiness)
        assertEquals(0, peak.recommendedMicronShift)

        val mature = GrinderEngine.degassingCurve(daysOffRoast = 35, roastLevel = RoastLevel.MEDIUM)
        assertEquals(DegasReadiness.MATURE, mature.readiness)
        assertTrue(mature.recommendedMicronShift < 0)
    }
}
