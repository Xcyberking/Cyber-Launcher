package com.cyberos.launcher.themes

import com.cyberos.launcher.core.model.BuiltInIconPackStyle
import com.cyberos.launcher.core.model.ClockStyle
import com.cyberos.launcher.core.model.CyberThemeConfig
import com.cyberos.launcher.core.model.DockStyle
import com.cyberos.launcher.core.model.FolderStyle
import com.cyberos.launcher.core.model.FontPreset
import com.cyberos.launcher.core.model.IconShape
import com.cyberos.launcher.core.model.SearchBarStyle
import com.cyberos.launcher.core.model.ThemeLayoutTemplate
import com.cyberos.launcher.core.model.ThemeMode
import com.cyberos.launcher.core.model.WidgetDesignStyle
import kotlinx.serialization.Serializable

/**
 * Complete end-to-end Theme Specification — controls EVERY visual component of the actual
 * Android home screen: colors, wallpaper, real icon pack, icon shape, font, widget design,
 * clock style, dock style, folder style, search bar, badge color, and home layout template!
 */
@Serializable
data class CompleteThemeSpec(
    val id: String,
    val name: String,
    val category: String,
    val config: CyberThemeConfig,
    val iconPack: BuiltInIconPackStyle,
    val iconShape: IconShape,
    val fontPreset: FontPreset,
    val wallpaperId: String,
    val widgetDesignStyle: WidgetDesignStyle,
    val clockStyle: ClockStyle,
    val dockStyle: DockStyle,
    val folderStyle: FolderStyle,
    val searchBarStyle: SearchBarStyle,
    val layoutTemplate: ThemeLayoutTemplate,
    val dockBackgroundHex: String,
    val folderBackgroundHex: String,
    val widgetBackgroundHex: String,
    val widgetBorderHex: String,
    val widgetTextHex: String,
    val badgeColorHex: String
)

object ThemeRegistry20 {

    val all20: List<CompleteThemeSpec> = listOf(
        CompleteThemeSpec(
            id = "emerald_hex_advance", name = "Emerald Hex Advance", category = "Emerald",
            config = CyberThemeConfig("emerald_hex_advance", "Emerald Hex Advance", ThemeMode.AMOLED, "#10B981", "#34D399", "#080C0C", "#101616", "#161E1E", "#FFFFFF", "#A7F3D0", "#10B981", 0.85f, true),
            iconPack = BuiltInIconPackStyle.EMERALD_HEX, iconShape = IconShape.CIRCLE,
            fontPreset = FontPreset.SPACE_GROTESK, wallpaperId = "emerald_hex_wave",
            widgetDesignStyle = WidgetDesignStyle.DARK_GLASS, clockStyle = ClockStyle.DIGITAL_MINIMAL,
            dockStyle = DockStyle.AMOLED_FLAT, folderStyle = FolderStyle.NEON_BORDER,
            searchBarStyle = SearchBarStyle.GLASS_PILL, layoutTemplate = ThemeLayoutTemplate.EMERALD_HEX,
            dockBackgroundHex = "#0B1010", folderBackgroundHex = "#111A1A",
            widgetBackgroundHex = "#0E1414", widgetBorderHex = "#10B981", widgetTextHex = "#FFFFFF", badgeColorHex = "#10B981"
        ),
        CompleteThemeSpec(
            id = "matte_graphite_pro", name = "Matte Graphite Pro", category = "Minimal",
            config = CyberThemeConfig("matte_graphite_pro", "Matte Graphite Pro", ThemeMode.LIGHT, "#EF4444", "#111111", "#B8B9B4", "#0C0C0E", "#141417", "#FFFFFF", "#CBD5E1", "#27272A", 0.92f, true),
            iconPack = BuiltInIconPackStyle.MATTE_CARBON, iconShape = IconShape.SQUIRCLE,
            fontPreset = FontPreset.SPACE_GROTESK, wallpaperId = "matte_stone_grey",
            widgetDesignStyle = WidgetDesignStyle.AMOLED, clockStyle = ClockStyle.ANALOG_CLASSIC,
            dockStyle = DockStyle.AMOLED_FLAT, folderStyle = FolderStyle.AMOLED_MINIMAL,
            searchBarStyle = SearchBarStyle.AMOLED_FLAT, layoutTemplate = ThemeLayoutTemplate.MATTE_GRAPHITE,
            dockBackgroundHex = "#0A0A0D", folderBackgroundHex = "#0F0F12",
            widgetBackgroundHex = "#050507", widgetBorderHex = "#27272A", widgetTextHex = "#FFFFFF", badgeColorHex = "#EF4444"
        ),
        CompleteThemeSpec(
            id = "clean_white_glass", name = "Clean White Glass", category = "iOS",
            config = CyberThemeConfig("clean_white_glass", "Clean White Glass", ThemeMode.DARK, "#F97316", "#FFFFFF", "#C9CED6", "#161920", "#1F232D", "#FFFFFF", "#CBD5E1", "#3B4252", 0.78f, true),
            iconPack = BuiltInIconPackStyle.IOS_DARK_GLASS, iconShape = IconShape.SQUIRCLE,
            fontPreset = FontPreset.CYBER_SANS, wallpaperId = "clean_glass_blur",
            widgetDesignStyle = WidgetDesignStyle.DARK_GLASS, clockStyle = ClockStyle.ANALOG_CLASSIC,
            dockStyle = DockStyle.DARK_GLASS, folderStyle = FolderStyle.DARK_GLASS,
            searchBarStyle = SearchBarStyle.GLASS_PILL, layoutTemplate = ThemeLayoutTemplate.IOS_DARK_GLASS,
            dockBackgroundHex = "#101218", folderBackgroundHex = "#181C24",
            widgetBackgroundHex = "#0B0C10", widgetBorderHex = "#33FFFFFF", widgetTextHex = "#FFFFFF", badgeColorHex = "#EF4444"
        ),
        CompleteThemeSpec(
            id = "light_soft_neo", name = "Light Soft Neo", category = "Light",
            config = CyberThemeConfig("light_soft_neo", "Light Soft Neo", ThemeMode.LIGHT, "#111827", "#22C55E", "#ECEEF2", "#14161C", "#1E2028", "#FFFFFF", "#CBD5E1", "#374151", 0.90f, true),
            iconPack = BuiltInIconPackStyle.MATTE_CARBON, iconShape = IconShape.CIRCLE,
            fontPreset = FontPreset.FREDOKA, wallpaperId = "light_soft_neo",
            widgetDesignStyle = WidgetDesignStyle.AMOLED, clockStyle = ClockStyle.DIGITAL_BOLD,
            dockStyle = DockStyle.AMOLED_FLAT, folderStyle = FolderStyle.AMOLED_MINIMAL,
            searchBarStyle = SearchBarStyle.AMOLED_FLAT, layoutTemplate = ThemeLayoutTemplate.MINIMAL_WHITE,
            dockBackgroundHex = "#0E0F14", folderBackgroundHex = "#14161D",
            widgetBackgroundHex = "#111218", widgetBorderHex = "#27272A", widgetTextHex = "#FFFFFF", badgeColorHex = "#22C55E"
        ),
        CompleteThemeSpec(
            id = "slate_neumorphic", name = "Slate Neumorphic", category = "Neumorphic",
            config = CyberThemeConfig("slate_neumorphic", "Slate Neumorphic", ThemeMode.DARK, "#60A5FA", "#93C5FD", "#46535E", "#4E5C68", "#586875", "#FFFFFF", "#E2E8F0", "#6B7C8A", 0.92f, true),
            iconPack = BuiltInIconPackStyle.SLATE_NEO, iconShape = IconShape.CIRCLE,
            fontPreset = FontPreset.COMFORTAA, wallpaperId = "slate_neumorphic",
            widgetDesignStyle = WidgetDesignStyle.GRADIENT, clockStyle = ClockStyle.DIGITAL_MINIMAL,
            dockStyle = DockStyle.DARK_GLASS, folderStyle = FolderStyle.DARK_GLASS,
            searchBarStyle = SearchBarStyle.GLASS_PILL, layoutTemplate = ThemeLayoutTemplate.SLATE_NEUMORPHIC,
            dockBackgroundHex = "#3E4B56", folderBackgroundHex = "#4C5A66",
            widgetBackgroundHex = "#4D5B67", widgetBorderHex = "#7A8B9A", widgetTextHex = "#FFFFFF", badgeColorHex = "#3B82F6"
        ),
        CompleteThemeSpec(
            id = "carbon_dot_mesh", name = "Carbon Dot Mesh", category = "Minimal",
            config = CyberThemeConfig("carbon_dot_mesh", "Carbon Dot Mesh", ThemeMode.AMOLED, "#EF4444", "#FFFFFF", "#08090B", "#0F1014", "#15171C", "#FFFFFF", "#D4D4D8", "#27272A", 0.94f, true),
            iconPack = BuiltInIconPackStyle.MATTE_CARBON, iconShape = IconShape.SQUIRCLE,
            fontPreset = FontPreset.JETBRAINS_MONO, wallpaperId = "carbon_dot_mesh",
            widgetDesignStyle = WidgetDesignStyle.AMOLED, clockStyle = ClockStyle.ANALOG_CLASSIC,
            dockStyle = DockStyle.AMOLED_FLAT, folderStyle = FolderStyle.AMOLED_MINIMAL,
            searchBarStyle = SearchBarStyle.AMOLED_FLAT, layoutTemplate = ThemeLayoutTemplate.CARBON_DOT_MESH,
            dockBackgroundHex = "#0B0C10", folderBackgroundHex = "#101116",
            widgetBackgroundHex = "#050608", widgetBorderHex = "#2A2E37", widgetTextHex = "#FFFFFF", badgeColorHex = "#EF4444"
        ),
        CompleteThemeSpec(
            id = "cyber_blue", name = "Cyber Blue", category = "Cyber",
            config = ThemeCatalog.cyberBlue,
            iconPack = BuiltInIconPackStyle.NEON_CYBER, iconShape = IconShape.SQUIRCLE,
            fontPreset = FontPreset.SPACE_GROTESK, wallpaperId = "cyber_horizon",
            widgetDesignStyle = WidgetDesignStyle.DARK_GLASS, clockStyle = ClockStyle.DIGITAL_MINIMAL,
            dockStyle = DockStyle.DARK_GLASS, folderStyle = FolderStyle.NEON_BORDER,
            searchBarStyle = SearchBarStyle.GLASS_PILL, layoutTemplate = ThemeLayoutTemplate.CYBER_DASHBOARD,
            dockBackgroundHex = "#0B1222", folderBackgroundHex = "#0E1729",
            widgetBackgroundHex = "#0E1626", widgetBorderHex = "#60A5FA", widgetTextHex = "#FFFFFF", badgeColorHex = "#2563EB"
        ),
        CompleteThemeSpec(
            id = "ios_dark_glass", name = "iOS Dark Glass", category = "iOS",
            config = ThemeCatalog.iosDarkGlass,
            iconPack = BuiltInIconPackStyle.IOS_DARK_GLASS, iconShape = IconShape.SQUIRCLE,
            fontPreset = FontPreset.CYBER_SANS, wallpaperId = "ios_obsidian_mist",
            widgetDesignStyle = WidgetDesignStyle.DARK_GLASS, clockStyle = ClockStyle.DIGITAL_BOLD,
            dockStyle = DockStyle.DARK_GLASS, folderStyle = FolderStyle.DARK_GLASS,
            searchBarStyle = SearchBarStyle.GLASS_PILL, layoutTemplate = ThemeLayoutTemplate.IOS_DARK_GLASS,
            dockBackgroundHex = "#17191F", folderBackgroundHex = "#1C1F26",
            widgetBackgroundHex = "#14171D", widgetBorderHex = "#33FFFFFF", widgetTextHex = "#FFFFFF", badgeColorHex = "#EF4444"
        ),
        CompleteThemeSpec(
            id = "dark_rainbow", name = "Dark Rainbow", category = "Neon",
            config = ThemeCatalog.darkRainbow,
            iconPack = BuiltInIconPackStyle.RAINBOW_DARK, iconShape = IconShape.SQUIRCLE,
            fontPreset = FontPreset.RIGHTEOUS, wallpaperId = "dark_rainbow_prism",
            widgetDesignStyle = WidgetDesignStyle.NEON_GLOW, clockStyle = ClockStyle.DIGITAL_MINIMAL,
            dockStyle = DockStyle.NEON_PILL, folderStyle = FolderStyle.NEON_BORDER,
            searchBarStyle = SearchBarStyle.NEON_OUTLINE, layoutTemplate = ThemeLayoutTemplate.DARK_RAINBOW,
            dockBackgroundHex = "#0D0A14", folderBackgroundHex = "#130F1D",
            widgetBackgroundHex = "#0C0914", widgetBorderHex = "#EC4899", widgetTextHex = "#FFFFFF", badgeColorHex = "#EC4899"
        ),
        CompleteThemeSpec(
            id = "sage_mint", name = "Sage Mint", category = "Botanical",
            config = ThemeCatalog.sageMint,
            iconPack = BuiltInIconPackStyle.SAGE_MINT, iconShape = IconShape.SQUIRCLE,
            fontPreset = FontPreset.COMFORTAA, wallpaperId = "sage_botanical",
            widgetDesignStyle = WidgetDesignStyle.GRADIENT, clockStyle = ClockStyle.ANALOG_CLASSIC,
            dockStyle = DockStyle.DARK_GLASS, folderStyle = FolderStyle.DARK_GLASS,
            searchBarStyle = SearchBarStyle.GLASS_PILL, layoutTemplate = ThemeLayoutTemplate.SAGE_BOTANICAL,
            dockBackgroundHex = "#17251D", folderBackgroundHex = "#1E2F25",
            widgetBackgroundHex = "#18281F", widgetBorderHex = "#6EE7B7", widgetTextHex = "#F0FDF4", badgeColorHex = "#10B981"
        ),
        CompleteThemeSpec(
            id = "periwinkle_pastel", name = "Periwinkle Pastel", category = "Pastel",
            config = ThemeCatalog.periwinklePastel,
            iconPack = BuiltInIconPackStyle.PASTEL_GLASS, iconShape = IconShape.ROUNDED_SQUARE,
            fontPreset = FontPreset.FREDOKA, wallpaperId = "periwinkle_aura",
            widgetDesignStyle = WidgetDesignStyle.FROSTED_GLASS, clockStyle = ClockStyle.DIGITAL_BOLD,
            dockStyle = DockStyle.PASTEL_PILL, folderStyle = FolderStyle.PASTEL_SOFT,
            searchBarStyle = SearchBarStyle.LIGHT_FROST, layoutTemplate = ThemeLayoutTemplate.PASTEL_SOFT,
            dockBackgroundHex = "#ECEEFF", folderBackgroundHex = "#E4E8FF",
            widgetBackgroundHex = "#F4F6FF", widgetBorderHex = "#818CF8", widgetTextHex = "#1E1B4B", badgeColorHex = "#6366F1"
        ),
        CompleteThemeSpec(
            id = "cosmic_space", name = "Cosmic Planets", category = "Space",
            config = ThemeCatalog.cosmicSpace,
            iconPack = BuiltInIconPackStyle.IOS_DARK_GLASS, iconShape = IconShape.CIRCLE,
            fontPreset = FontPreset.SPACE_GROTESK, wallpaperId = "cosmic_planets",
            widgetDesignStyle = WidgetDesignStyle.DARK_GLASS, clockStyle = ClockStyle.ANALOG_RADAR,
            dockStyle = DockStyle.DARK_GLASS, folderStyle = FolderStyle.DARK_GLASS,
            searchBarStyle = SearchBarStyle.GLASS_PILL, layoutTemplate = ThemeLayoutTemplate.CYBER_DASHBOARD,
            dockBackgroundHex = "#181B22", folderBackgroundHex = "#1E222B",
            widgetBackgroundHex = "#171A21", widgetBorderHex = "#F97316", widgetTextHex = "#FFFFFF", badgeColorHex = "#F97316"
        ),
        CompleteThemeSpec(
            id = "amoled_pure", name = "Pure AMOLED", category = "AMOLED",
            config = ThemeCatalog.amoledPure,
            iconPack = BuiltInIconPackStyle.PURE_AMOLED, iconShape = IconShape.CIRCLE,
            fontPreset = FontPreset.JETBRAINS_MONO, wallpaperId = "pure_amoled_grid",
            widgetDesignStyle = WidgetDesignStyle.AMOLED, clockStyle = ClockStyle.DIGITAL_MATRIX,
            dockStyle = DockStyle.AMOLED_FLAT, folderStyle = FolderStyle.AMOLED_MINIMAL,
            searchBarStyle = SearchBarStyle.AMOLED_FLAT, layoutTemplate = ThemeLayoutTemplate.CLASSIC_GRID,
            dockBackgroundHex = "#000000", folderBackgroundHex = "#050505",
            widgetBackgroundHex = "#000000", widgetBorderHex = "#27272A", widgetTextHex = "#FFFFFF", badgeColorHex = "#FFFFFF"
        ),
        CompleteThemeSpec(
            id = "dark_obsidian", name = "Obsidian Dark", category = "Dark",
            config = ThemeCatalog.darkObsidian,
            iconPack = BuiltInIconPackStyle.IOS_DARK_GLASS, iconShape = IconShape.SQUIRCLE,
            fontPreset = FontPreset.SPACE_GROTESK, wallpaperId = "carbon_minimal",
            widgetDesignStyle = WidgetDesignStyle.DARK_GLASS, clockStyle = ClockStyle.DIGITAL_MINIMAL,
            dockStyle = DockStyle.DARK_GLASS, folderStyle = FolderStyle.DARK_GLASS,
            searchBarStyle = SearchBarStyle.GLASS_PILL, layoutTemplate = ThemeLayoutTemplate.IOS_DARK_GLASS,
            dockBackgroundHex = "#111827", folderBackgroundHex = "#162033",
            widgetBackgroundHex = "#0F172A", widgetBorderHex = "#334155", widgetTextHex = "#FFFFFF", badgeColorHex = "#3B82F6"
        ),
        CompleteThemeSpec(
            id = "white_minimal", name = "White Minimal", category = "Minimal",
            config = ThemeCatalog.whiteMinimal,
            iconPack = BuiltInIconPackStyle.PASTEL_GLASS, iconShape = IconShape.ROUNDED_SQUARE,
            fontPreset = FontPreset.COMFORTAA, wallpaperId = "white_minimal_wp",
            widgetDesignStyle = WidgetDesignStyle.MINIMAL, clockStyle = ClockStyle.DIGITAL_MINIMAL,
            dockStyle = DockStyle.FROSTED_LIGHT, folderStyle = FolderStyle.FROSTED_LIGHT,
            searchBarStyle = SearchBarStyle.LIGHT_FROST, layoutTemplate = ThemeLayoutTemplate.MINIMAL_WHITE,
            dockBackgroundHex = "#FFFFFF", folderBackgroundHex = "#F1F5F9",
            widgetBackgroundHex = "#FFFFFF", widgetBorderHex = "#CBD5E1", widgetTextHex = "#0F172A", badgeColorHex = "#2563EB"
        ),
        CompleteThemeSpec(
            id = "light_studio", name = "Light Studio", category = "Light",
            config = ThemeCatalog.lightStudio,
            iconPack = BuiltInIconPackStyle.SYSTEM, iconShape = IconShape.SQUIRCLE,
            fontPreset = FontPreset.PLAYFAIR, wallpaperId = "white_minimal_wp",
            widgetDesignStyle = WidgetDesignStyle.MINIMAL, clockStyle = ClockStyle.DIGITAL_BOLD,
            dockStyle = DockStyle.FROSTED_LIGHT, folderStyle = FolderStyle.FROSTED_LIGHT,
            searchBarStyle = SearchBarStyle.LIGHT_FROST, layoutTemplate = ThemeLayoutTemplate.MINIMAL_WHITE,
            dockBackgroundHex = "#F8FAFC", folderBackgroundHex = "#EEF2F7",
            widgetBackgroundHex = "#FFFFFF", widgetBorderHex = "#CBD5E1", widgetTextHex = "#0B1220", badgeColorHex = "#1D4ED8"
        ),
        CompleteThemeSpec(
            id = "black_carbon", name = "Carbon Black", category = "Dark",
            config = ThemeCatalog.blackCarbon,
            iconPack = BuiltInIconPackStyle.MONOCHROME, iconShape = IconShape.SQUARE,
            fontPreset = FontPreset.ORBITRON, wallpaperId = "carbon_minimal",
            widgetDesignStyle = WidgetDesignStyle.AMOLED, clockStyle = ClockStyle.DIGITAL_MATRIX,
            dockStyle = DockStyle.AMOLED_FLAT, folderStyle = FolderStyle.AMOLED_MINIMAL,
            searchBarStyle = SearchBarStyle.AMOLED_FLAT, layoutTemplate = ThemeLayoutTemplate.CLASSIC_GRID,
            dockBackgroundHex = "#0A0A0D", folderBackgroundHex = "#111115",
            widgetBackgroundHex = "#0B0B0F", widgetBorderHex = "#27272A", widgetTextHex = "#FAFAFA", badgeColorHex = "#52525B"
        ),
        CompleteThemeSpec(
            id = "aurora_gradient", name = "Deep Blue Gradient", category = "Gradient",
            config = ThemeCatalog.auroraGradient,
            iconPack = BuiltInIconPackStyle.NEON_CYBER, iconShape = IconShape.SQUIRCLE,
            fontPreset = FontPreset.SPACE_GROTESK, wallpaperId = "deep_blue_wave",
            widgetDesignStyle = WidgetDesignStyle.GRADIENT, clockStyle = ClockStyle.DIGITAL_MINIMAL,
            dockStyle = DockStyle.NEON_PILL, folderStyle = FolderStyle.NEON_BORDER,
            searchBarStyle = SearchBarStyle.NEON_OUTLINE, layoutTemplate = ThemeLayoutTemplate.CYBER_DASHBOARD,
            dockBackgroundHex = "#091834", folderBackgroundHex = "#0F244A",
            widgetBackgroundHex = "#0B1D3D", widgetBorderHex = "#38BDF8", widgetTextHex = "#F8FAFC", badgeColorHex = "#38BDF8"
        ),
        CompleteThemeSpec(
            id = "cyber_glass", name = "Glassmorphism", category = "Glass",
            config = ThemeCatalog.cyberGlass,
            iconPack = BuiltInIconPackStyle.IOS_DARK_GLASS, iconShape = IconShape.SQUIRCLE,
            fontPreset = FontPreset.SPACE_GROTESK, wallpaperId = "electric_matrix",
            widgetDesignStyle = WidgetDesignStyle.FROSTED_GLASS, clockStyle = ClockStyle.DIGITAL_MINIMAL,
            dockStyle = DockStyle.DARK_GLASS, folderStyle = FolderStyle.DARK_GLASS,
            searchBarStyle = SearchBarStyle.GLASS_PILL, layoutTemplate = ThemeLayoutTemplate.IOS_DARK_GLASS,
            dockBackgroundHex = "#10203E", folderBackgroundHex = "#162A50",
            widgetBackgroundHex = "#122446", widgetBorderHex = "#60A5FA", widgetTextHex = "#FFFFFF", badgeColorHex = "#60A5FA"
        ),
        CompleteThemeSpec(
            id = "cyber_neon", name = "Cyber Neon", category = "Neon",
            config = CyberThemeConfig("cyber_neon", "Cyber Neon", ThemeMode.AMOLED, "#38BDF8", "#60A5FA", "#000000", "#050B16", "#0A172D", "#FFFFFF", "#BAE6FD", "#38BDF8", 0.85f, true),
            iconPack = BuiltInIconPackStyle.NEON_CYBER, iconShape = IconShape.HEXAGON,
            fontPreset = FontPreset.ORBITRON, wallpaperId = "electric_matrix",
            widgetDesignStyle = WidgetDesignStyle.NEON_GLOW, clockStyle = ClockStyle.DIGITAL_MATRIX,
            dockStyle = DockStyle.NEON_PILL, folderStyle = FolderStyle.NEON_BORDER,
            searchBarStyle = SearchBarStyle.NEON_OUTLINE, layoutTemplate = ThemeLayoutTemplate.CYBER_DASHBOARD,
            dockBackgroundHex = "#030B1A", folderBackgroundHex = "#06152D",
            widgetBackgroundHex = "#040F24", widgetBorderHex = "#38BDF8", widgetTextHex = "#E0F2FE", badgeColorHex = "#0EA5E9"
        ),
        CompleteThemeSpec(
            id = "nothing_minimal", name = "Nothing Minimal", category = "Minimal",
            config = CyberThemeConfig("nothing_minimal", "Nothing Minimal", ThemeMode.AMOLED, "#EF4444", "#FFFFFF", "#000000", "#0D0D0F", "#16161A", "#FFFFFF", "#A1A1AA", "#2E2E35", 0.9f, true),
            iconPack = BuiltInIconPackStyle.NOTHING_DOTS, iconShape = IconShape.CIRCLE,
            fontPreset = FontPreset.JETBRAINS_MONO, wallpaperId = "pure_amoled_grid",
            widgetDesignStyle = WidgetDesignStyle.AMOLED, clockStyle = ClockStyle.DIGITAL_MATRIX,
            dockStyle = DockStyle.TRANSPARENT, folderStyle = FolderStyle.AMOLED_MINIMAL,
            searchBarStyle = SearchBarStyle.AMOLED_FLAT, layoutTemplate = ThemeLayoutTemplate.NOTHING_DOTS,
            dockBackgroundHex = "#0A0A0C", folderBackgroundHex = "#121215",
            widgetBackgroundHex = "#0E0E11", widgetBorderHex = "#3F3F46", widgetTextHex = "#FFFFFF", badgeColorHex = "#EF4444"
        ),
        CompleteThemeSpec(
            id = "midnight_purple", name = "Midnight Purple", category = "Neon",
            config = CyberThemeConfig("midnight_purple", "Midnight Purple", ThemeMode.DARK, "#A855F7", "#C084FC", "#0D061A", "#160B2B", "#211240", "#FAF5FF", "#D8B4FE", "#581C87", 0.8f, true),
            iconPack = BuiltInIconPackStyle.RAINBOW_DARK, iconShape = IconShape.SQUIRCLE,
            fontPreset = FontPreset.CINZEL, wallpaperId = "indigo_eclipse",
            widgetDesignStyle = WidgetDesignStyle.NEON_GLOW, clockStyle = ClockStyle.ANALOG_RADAR,
            dockStyle = DockStyle.NEON_PILL, folderStyle = FolderStyle.NEON_BORDER,
            searchBarStyle = SearchBarStyle.NEON_OUTLINE, layoutTemplate = ThemeLayoutTemplate.DARK_RAINBOW,
            dockBackgroundHex = "#160A2D", folderBackgroundHex = "#200F40",
            widgetBackgroundHex = "#190C33", widgetBorderHex = "#A855F7", widgetTextHex = "#FAF5FF", badgeColorHex = "#A855F7"
        ),
        CompleteThemeSpec(
            id = "ocean_glass", name = "Ocean Glass", category = "Glass",
            config = CyberThemeConfig("ocean_glass", "Ocean Glass", ThemeMode.DARK, "#06B6D4", "#67E8F9", "#03131A", "#07202B", "#0C3140", "#ECFEFF", "#A5F3FC", "#155E75", 0.72f, true),
            iconPack = BuiltInIconPackStyle.IOS_DARK_GLASS, iconShape = IconShape.TEARDROP,
            fontPreset = FontPreset.COMFORTAA, wallpaperId = "deep_blue_wave",
            widgetDesignStyle = WidgetDesignStyle.FROSTED_GLASS, clockStyle = ClockStyle.ANALOG_CLASSIC,
            dockStyle = DockStyle.DARK_GLASS, folderStyle = FolderStyle.DARK_GLASS,
            searchBarStyle = SearchBarStyle.GLASS_PILL, layoutTemplate = ThemeLayoutTemplate.IOS_DARK_GLASS,
            dockBackgroundHex = "#06212C", folderBackgroundHex = "#0A303E",
            widgetBackgroundHex = "#082530", widgetBorderHex = "#22D3EE", widgetTextHex = "#ECFEFF", badgeColorHex = "#06B6D4"
        ),
        CompleteThemeSpec(
            id = "emerald_dark", name = "Emerald Dark", category = "Botanical",
            config = CyberThemeConfig("emerald_dark", "Emerald Dark", ThemeMode.DARK, "#10B981", "#34D399", "#02120E", "#062019", "#0A3126", "#ECFDF5", "#A7F3D0", "#065F46", 0.82f, true),
            iconPack = BuiltInIconPackStyle.SAGE_MINT, iconShape = IconShape.SQUIRCLE,
            fontPreset = FontPreset.SPACE_GROTESK, wallpaperId = "emerald_pulse",
            widgetDesignStyle = WidgetDesignStyle.GRADIENT, clockStyle = ClockStyle.DIGITAL_MINIMAL,
            dockStyle = DockStyle.DARK_GLASS, folderStyle = FolderStyle.NEON_BORDER,
            searchBarStyle = SearchBarStyle.GLASS_PILL, layoutTemplate = ThemeLayoutTemplate.SAGE_BOTANICAL,
            dockBackgroundHex = "#051F18", folderBackgroundHex = "#092E23",
            widgetBackgroundHex = "#06241B", widgetBorderHex = "#10B981", widgetTextHex = "#ECFDF5", badgeColorHex = "#10B981"
        ),
        CompleteThemeSpec(
            id = "frosted_white", name = "Frosted White", category = "Light",
            config = CyberThemeConfig("frosted_white", "Frosted White", ThemeMode.LIGHT, "#0EA5E9", "#38BDF8", "#F1F5F9", "#FFFFFF", "#FFFFFF", "#0F172A", "#475569", "#CBD5E1", 0.88f, true),
            iconPack = BuiltInIconPackStyle.PASTEL_GLASS, iconShape = IconShape.SQUIRCLE,
            fontPreset = FontPreset.FREDOKA, wallpaperId = "white_minimal_wp",
            widgetDesignStyle = WidgetDesignStyle.FROSTED_GLASS, clockStyle = ClockStyle.DIGITAL_BOLD,
            dockStyle = DockStyle.FROSTED_LIGHT, folderStyle = FolderStyle.FROSTED_LIGHT,
            searchBarStyle = SearchBarStyle.LIGHT_FROST, layoutTemplate = ThemeLayoutTemplate.MINIMAL_WHITE,
            dockBackgroundHex = "#FFFFFF", folderBackgroundHex = "#F8FAFC",
            widgetBackgroundHex = "#FFFFFF", widgetBorderHex = "#94A3B8", widgetTextHex = "#0F172A", badgeColorHex = "#0EA5E9"
        ),
        CompleteThemeSpec(
            id = "aurora_glow", name = "Aurora Glow", category = "Gradient",
            config = CyberThemeConfig("aurora_glow", "Aurora Glow", ThemeMode.DARK, "#34D399", "#818CF8", "#040D14", "#091B26", "#102A3A", "#F0FDFA", "#99F6E4", "#115E59", 0.76f, true),
            iconPack = BuiltInIconPackStyle.RAINBOW_DARK, iconShape = IconShape.CIRCLE,
            fontPreset = FontPreset.PACIFICO, wallpaperId = "dark_rainbow_prism",
            widgetDesignStyle = WidgetDesignStyle.NEON_GLOW, clockStyle = ClockStyle.ANALOG_RADAR,
            dockStyle = DockStyle.NEON_PILL, folderStyle = FolderStyle.NEON_BORDER,
            searchBarStyle = SearchBarStyle.NEON_OUTLINE, layoutTemplate = ThemeLayoutTemplate.CYBER_DASHBOARD,
            dockBackgroundHex = "#081C28", folderBackgroundHex = "#0E293A",
            widgetBackgroundHex = "#0A202E", widgetBorderHex = "#34D399", widgetTextHex = "#F0FDFA", badgeColorHex = "#2DD4BF"
        )
    )

    fun findById(id: String): CompleteThemeSpec? = all20.firstOrNull { it.id == id }
}
