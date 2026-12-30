package com.cyberos.launcher.themes

import com.cyberos.launcher.core.model.CyberThemeConfig
import com.cyberos.launcher.core.model.ThemeMode

/**
 * 100+ complete theme packs with unique visual styling, matching wallpapers,
 * icon pack styles, fonts, and categories (Neumorphic, 3D Clay, Gold Luxury,
 * AMOLED, Space, Botanical, Pastel, Neon Prism, Minimal).
 */
data class FullThemePack(
    val theme: CyberThemeConfig,
    val category: String,
    val iconStyleId: String,
    val wallpaperId: String,
    val fontName: String
)

object ThemeCatalog100 {

    val categories: List<String> = listOf(
        "All", "Neumorphic", "3D Clay", "Gold", "AMOLED", "Space", "Neon", "Botanical", "Pastel", "Minimal"
    )

    private val curatedSpecs = listOf(
        Triple("Neumorphic Neon Ring", "Neumorphic", "#38BDF8" to "#161922"),
        Triple("Obsidian Matte 3D", "AMOLED", "#94A3B8" to "#0B0C10"),
        Triple("White Clay Studio", "3D Clay", "#2563EB" to "#EEF2F7"),
        Triple("Black & Gold Crown", "Gold", "#F59E0B" to "#0E0B06"),
        Triple("Cosmic Planets", "Space", "#F97316" to "#14171D"),
        Triple("Dark Rainbow Prism", "Neon", "#EC4899" to "#06040A"),
        Triple("Sage Botanical", "Botanical", "#6EE7B7" to "#132019"),
        Triple("Periwinkle Pastel", "Pastel", "#6366F1" to "#E8ECFF"),
        Triple("iOS Dark Glass", "AMOLED", "#3B82F6" to "#090B0F"),
        Triple("Torn Edge Crimson", "Neon", "#EF4444" to "#090405"),
        Triple("Fluffy Emerald", "Botanical", "#22C55E" to "#071B10"),
        Triple("Pure Frost Clay", "3D Clay", "#0EA5E9" to "#F5F9FF")
    )

    private val adjectives = listOf(
        "Cyber", "Midnight", "Aurora", "Velvet", "Titanium", "Pulse", "Phantom", "Horizon", "Quantum", "Liquid"
    )
    private val tones = listOf(
        Triple("Blue", "#2563EB", "#061024"),
        Triple("Cyan", "#06B6D4", "#04181F"),
        Triple("Indigo", "#6366F1", "#0C0E24"),
        Triple("Violet", "#8B5CF6", "#140A24"),
        Triple("Pink", "#EC4899", "#210716"),
        Triple("Crimson", "#EF4444", "#210608"),
        Triple("Gold", "#F59E0B", "#1A1204"),
        Triple("Emerald", "#10B981", "#051C14"),
        Triple("Mint", "#34D399", "#081C15"),
        Triple("Silver", "#CBD5E1", "#0E1117")
    )
    private val fontsCycle = listOf(
        "ORBITRON", "SPACE_GROTESK", "JETBRAINS_MONO", "PLAYFAIR", "FREDOKA", "COMFORTAA", "RIGHTEOUS", "CINZEL", "PACIFICO", "DANCING_SCRIPT"
    )

    val allPacks: List<FullThemePack> = buildList {
        curatedSpecs.forEachIndexed { i, (name, cat, colors) ->
            val (accent, bg) = colors
            val isLight = cat == "3D Clay" || cat == "Pastel"
            add(
                FullThemePack(
                    theme = CyberThemeConfig(
                        id = "v4_curated_$i",
                        name = name,
                        mode = if (isLight) ThemeMode.LIGHT else ThemeMode.DARK,
                        primaryHex = accent,
                        secondaryHex = accent,
                        backgroundHex = bg,
                        surfaceHex = if (isLight) "#FFFFFF" else "#12161E",
                        cardHex = if (isLight) "#FFFFFF" else "#1A1F2B",
                        onBackgroundHex = if (isLight) "#0F172A" else "#FFFFFF",
                        onSurfaceHex = if (isLight) "#475569" else "#CBD5E1",
                        borderHex = if (isLight) "#CBD5E1" else "#2A3242",
                        isBuiltIn = true
                    ),
                    category = cat,
                    iconStyleId = IconIdFor(i),
                    wallpaperId = when (i) {
                        4 -> "cosmic_planets"
                        6 -> "sage_botanical"
                        7 -> "periwinkle_aura"
                        5 -> "dark_rainbow_prism"
                        8 -> "ios_obsidian_mist"
                        else -> "wp_gen_${(i % 90) + 1}"
                    },
                    fontName = fontsCycle[i % fontsCycle.size]
                )
            )
        }

        var idx = 1
        for (adj in adjectives) {
            for ((toneName, accent, bg) in tones) {
                val cat = when (toneName) {
                    "Gold" -> "Gold"
                    "Emerald", "Mint" -> "Botanical"
                    "Pink", "Crimson", "Violet" -> "Neon"
                    "Silver" -> "Minimal"
                    else -> if (idx % 3 == 0) "Neumorphic" else "AMOLED"
                }
                add(
                    FullThemePack(
                        theme = CyberThemeConfig(
                            id = "v4_theme_$idx",
                            name = "$adj $toneName",
                            mode = ThemeMode.DARK,
                            primaryHex = accent,
                            secondaryHex = accent,
                            backgroundHex = bg,
                            surfaceHex = "#0E121B",
                            cardHex = "#161C29",
                            onBackgroundHex = "#FFFFFF",
                            onSurfaceHex = "#CBD5E1",
                            borderHex = "#242E42",
                            isBuiltIn = true
                        ),
                        category = cat,
                        iconStyleId = "pack_neumorphic_${(idx % 20) + 1}",
                        wallpaperId = "wp_gen_$idx",
                        fontName = fontsCycle[idx % fontsCycle.size]
                    )
                )
                idx++
            }
        }
    }

    private fun IconIdFor(i: Int): String = when (i) {
        0 -> "neumorphic_neon_ring"
        1 -> "obsidian_matte_3d"
        2 -> "white_clay_3d"
        3 -> "black_gold_luxury"
        5 -> "rainbow_prism_dark"
        6 -> "sage_botanical_glass"
        8 -> "ios_dark_glass"
        9 -> "crimson_edge_glow"
        10 -> "fluffy_emerald"
        11 -> "frost_white_clay"
        else -> "neumorphic_neon_ring"
    }
}
