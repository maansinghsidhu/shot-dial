package com.northfield.shotdial.domain

import com.northfield.shotdial.domain.engine.GrinderEngine
import com.northfield.shotdial.domain.export.ShotExportCodec
import com.northfield.shotdial.domain.model.BrewMethod
import com.northfield.shotdial.domain.model.CoffeeBean
import com.northfield.shotdial.domain.model.RoastLevel
import com.northfield.shotdial.domain.model.ShotLog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ShotExportCodecTest {

    @Test
    fun `csv sanitization neutralizes formula injection payloads and preserves quoting`() {
        assertEquals("'=CMD()", ShotExportCodec.sanitizeCsvCell("=CMD()"))
        assertEquals("'+1+1", ShotExportCodec.sanitizeCsvCell("+1+1"))
        assertEquals("'-15", ShotExportCodec.sanitizeCsvCell("-15"))
        assertEquals("'@SUM(A1)", ShotExportCodec.sanitizeCsvCell("@SUM(A1)"))
        assertEquals("\"'=HYPERLINK(\"\"http://evil\"\")\"", ShotExportCodec.sanitizeCsvCell("=HYPERLINK(\"http://evil\")"))
        assertEquals("\"berry, floral\"", ShotExportCodec.sanitizeCsvCell("berry, floral"))
    }

    @Test
    fun `json backup round trip and size bound validation`() {
        val bean = CoffeeBean(
            id = "b1",
            name = "Guji",
            roaster = "Northfield",
            origin = "Ethiopia",
            process = "Natural",
            roastDateEpochDays = 20000L,
            roastLevel = RoastLevel.LIGHT,
        )
        val grinder = GrinderEngine.defaultCatalog().first()
        val shot = ShotLog(
            id = "s1",
            beanId = "b1",
            grinderId = grinder.id,
            method = BrewMethod.ESPRESSO,
            doseGrams = 18.0,
            yieldGrams = 38.0,
            brewTimeSeconds = 29.0,
            tdsPercent = 9.5,
            extractionYieldPercent = 20.06,
            brewRatio = 2.11,
            grinderClick = 24f,
            grinderMicrons = 272,
            notes = "=EVIL()",
        )

        val csv = ShotExportCodec.exportShotsToCsv(listOf(shot), mapOf(bean.id to bean), mapOf(grinder.id to grinder))
        assertTrue(csv.contains("'=EVIL()"))
        assertFalse(csv.contains(",=EVIL()"))

        val json = ShotExportCodec.exportBackupJson(listOf(bean), listOf(grinder), listOf(shot), 123456L)
        val parsed = ShotExportCodec.importBackupJson(json).getOrThrow()
        assertEquals(1, parsed.beans.size)
        assertEquals(1, parsed.shots.size)

        assertTrue(ShotExportCodec.importBackupJson("").isFailure)
        val oversized = "a".repeat(ShotExportCodec.MAX_IMPORT_BYTES + 10)
        assertTrue(ShotExportCodec.importBackupJson(oversized).isFailure)
    }
}
