package com.cyberos.launcher.icons

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RealIconGlyphEngineTest {

    @Test
    fun resolveGlyph_mapsCommonAndroidPackages() {
        assertEquals("whatsapp", RealIconGlyphEngine.resolveGlyph("com.whatsapp", "WhatsApp")?.key)
        assertEquals("chrome", RealIconGlyphEngine.resolveGlyph("com.android.chrome", "Chrome")?.key)
        assertEquals("camera", RealIconGlyphEngine.resolveGlyph("com.android.camera", "Camera")?.key)
        assertEquals("settings", RealIconGlyphEngine.resolveGlyph("com.android.settings", "Settings")?.key)
        assertEquals("youtube", RealIconGlyphEngine.resolveGlyph("com.google.android.youtube", "YouTube")?.key)
        assertNotNull(RealIconGlyphEngine.resolveGlyph("org.telegram.messenger", "Telegram"))
    }

    @Test
    fun iconPackCatalog100_hasOver100Packs() {
        assertTrue(IconPackCatalog100.all.size >= 100)
    }

    @Test
    fun realGlyphEngine_hasAtLeast35BuiltInGlyphs() {
        assertTrue(RealIconGlyphEngine.mappedGlyphCount() >= 35)
    }
}
