package com.cyberos.launcher.themes

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeRegistry20Test {

    @Test
    fun all20_containsRequiredNamedThemes() {
        val required = listOf(
            "Cyber Blue", "iOS Dark Glass", "Dark Rainbow", "Sage Mint",
            "Periwinkle Pastel", "Cosmic Planets", "Pure AMOLED", "Obsidian Dark",
            "White Minimal", "Light Studio", "Carbon Black", "Deep Blue Gradient",
            "Glassmorphism", "Cyber Neon", "Nothing Minimal", "Midnight Purple",
            "Ocean Glass", "Emerald Dark", "Frosted White", "Aurora Glow"
        )
        val names = ThemeRegistry20.all20.map { it.name }.toSet()
        for (name in required) {
            assertTrue("Missing required theme: $name", name in names)
        }
        assertTrue(ThemeRegistry20.all20.size >= 20)
    }

    @Test
    fun all20_everyThemeDefinesValidAssets() {
        for (spec in ThemeRegistry20.all20) {
            assertTrue("Empty wallpaperId for ${spec.name}", spec.wallpaperId.isNotBlank())
            assertTrue("Invalid badge hex for ${spec.name}", spec.badgeColorHex.startsWith("#"))
            assertTrue("Invalid dock hex for ${spec.name}", spec.dockBackgroundHex.startsWith("#"))
            assertTrue("Invalid widget hex for ${spec.name}", spec.widgetBackgroundHex.startsWith("#"))
        }
    }
}
