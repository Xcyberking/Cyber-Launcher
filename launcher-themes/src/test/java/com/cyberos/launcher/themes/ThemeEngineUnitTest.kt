package com.cyberos.launcher.themes

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeEngineUnitTest {

    @Test
    fun isHourInRange_handlesOvernightSchedule() {
        assertTrue(ThemeRepository.isHourInRange(22, 19, 7))
        assertTrue(ThemeRepository.isHourInRange(3, 19, 7))
        assertFalse(ThemeRepository.isHourInRange(12, 19, 7))
    }

    @Test
    fun isHourInRange_handlesDaytimeSchedule() {
        assertTrue(ThemeRepository.isHourInRange(10, 9, 17))
        assertFalse(ThemeRepository.isHourInRange(18, 9, 17))
    }

    @Test
    fun builtInThemes_containsExpectedPresets() {
        val ids = ThemeCatalog.builtInThemes.map { it.id }
        assertTrue("cyber_blue" in ids)
        assertTrue("amoled_pure" in ids)
        assertTrue("white_minimal" in ids)
        assertTrue("cyber_glass" in ids)
    }
}
