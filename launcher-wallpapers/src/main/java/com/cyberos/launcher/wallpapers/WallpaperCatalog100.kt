package com.cyberos.launcher.wallpapers

/**
 * 100+ offline procedural HD/4K wallpaper presets paired with bundled artwork
 * (cosmic_planets) and online HD photo gallery items.
 */
object WallpaperCatalog100 {

    val categories: List<String> = listOf(
        "All", "Space", "Neumorphic", "3D Clay", "Gold", "AMOLED", "Neon", "Botanical", "Pastel", "Minimal"
    )

    private val styles = listOf("orbs", "waves", "dots", "grid", "rings", "rainbow_prism", "obsidian_mist", "sage")
    private val pairs = listOf(
        Triple("Midnight Blue", "#020617", "#0F2A5A") to "#3B82F6",
        Triple("Obsidian Glow", "#0A0B0E", "#232833") to "#E2E8F0",
        Triple("Pure Clay", "#FFFFFF", "#DFE6F0") to "#2563EB",
        Triple("Royal Gold", "#0F0C06", "#3D2B0D") to "#F59E0B",
        Triple("Rainbow Prism", "#000000", "#12091E") to "#EC4899",
        Triple("Sage Mist", "#15231B", "#4B6F58") to "#6EE7B7",
        Triple("Lavender Aura", "#16132B", "#4338CA") to "#A5B4FC",
        Triple("Electric Cyan", "#03131A", "#0E4C64") to "#22D3EE",
        Triple("Crimson Night", "#160407", "#4A0E18") to "#F87171",
        Triple("Emerald Pulse", "#031610", "#065F46") to "#34D399",
        Triple("Carbon Slate", "#09090B", "#1F2229") to "#94A3B8",
        Triple("Sunset Coral", "#1F0A14", "#6B1D3B") to "#FB7185"
    )

    val allPresets: List<WallpaperPreset> = buildList {
        // Curated top wallpapers first (matches uploaded screenshots!)
        addAll(WallpaperCatalog.presets)
        var n = 1
        for (style in styles) {
            for ((meta, accent) in pairs) {
                val (label, c1, c2) = meta
                add(
                    WallpaperPreset(
                        id = "wp_gen_$n",
                        title = "$label ${style.replaceFirstChar { it.uppercase() }}",
                        style = style,
                        primaryHex = c1,
                        secondaryHex = c2,
                        accentHex = accent
                    )
                )
                n++
            }
        }
    }

    fun findById(id: String): WallpaperPreset {
        return allPresets.firstOrNull { it.id == id } ?: WallpaperCatalog.presets.first()
    }
}
