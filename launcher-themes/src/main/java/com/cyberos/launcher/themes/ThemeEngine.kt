package com.cyberos.launcher.themes

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.cyberos.launcher.core.db.CyberLauncherDatabase
import com.cyberos.launcher.core.db.CustomThemeEntity
import com.cyberos.launcher.core.model.CyberThemeConfig
import com.cyberos.launcher.core.model.ThemeMode
import com.cyberos.launcher.core.ui.ColorUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.Calendar

val LocalCyberTheme = staticCompositionLocalOf { ThemeCatalog.cyberBlue }

object ThemeCatalog {

    val cyberBlue = CyberThemeConfig(
        id = "cyber_blue",
        name = "Cyber Blue",
        mode = ThemeMode.AMOLED,
        primaryHex = "#2563EB",
        secondaryHex = "#60A5FA",
        backgroundHex = "#000000",
        surfaceHex = "#0B101A",
        cardHex = "#121A2A",
        onBackgroundHex = "#FFFFFF",
        onSurfaceHex = "#CBD5E1",
        borderHex = "#1E2D45",
        glassAlpha = 0.82f,
        isBuiltIn = true
    )

    val amoledPure = CyberThemeConfig(
        id = "amoled_pure",
        name = "Pure AMOLED",
        mode = ThemeMode.AMOLED,
        primaryHex = "#3B82F6",
        secondaryHex = "#93C5FD",
        backgroundHex = "#000000",
        surfaceHex = "#060606",
        cardHex = "#101012",
        onBackgroundHex = "#FFFFFF",
        onSurfaceHex = "#A1A1AA",
        borderHex = "#27272A",
        glassAlpha = 0.88f,
        isBuiltIn = true
    )

    val darkObsidian = CyberThemeConfig(
        id = "dark_obsidian",
        name = "Obsidian Dark",
        mode = ThemeMode.DARK,
        primaryHex = "#3B82F6",
        secondaryHex = "#38BDF8",
        backgroundHex = "#0F172A",
        surfaceHex = "#141D33",
        cardHex = "#1E293B",
        onBackgroundHex = "#F8FAFC",
        onSurfaceHex = "#CBD5E1",
        borderHex = "#334155",
        glassAlpha = 0.80f,
        isBuiltIn = true
    )

    val whiteMinimal = CyberThemeConfig(
        id = "white_minimal",
        name = "White Minimal",
        mode = ThemeMode.LIGHT,
        primaryHex = "#2563EB",
        secondaryHex = "#1D4ED8",
        backgroundHex = "#FFFFFF",
        surfaceHex = "#F8FAFC",
        cardHex = "#F1F5F9",
        onBackgroundHex = "#0F172A",
        onSurfaceHex = "#475569",
        borderHex = "#E2E8F0",
        glassAlpha = 0.86f,
        isBuiltIn = true
    )

    val lightStudio = CyberThemeConfig(
        id = "light_studio",
        name = "Light Studio",
        mode = ThemeMode.LIGHT,
        primaryHex = "#1D4ED8",
        secondaryHex = "#3B82F6",
        backgroundHex = "#F4F6FA",
        surfaceHex = "#FFFFFF",
        cardHex = "#FFFFFF",
        onBackgroundHex = "#0B1220",
        onSurfaceHex = "#4B5563",
        borderHex = "#E5E7EB",
        glassAlpha = 0.90f,
        isBuiltIn = true
    )

    val blackCarbon = CyberThemeConfig(
        id = "black_carbon",
        name = "Carbon Black",
        mode = ThemeMode.DARK,
        primaryHex = "#FFFFFF",
        secondaryHex = "#94A3B8",
        backgroundHex = "#09090B",
        surfaceHex = "#121215",
        cardHex = "#18181B",
        onBackgroundHex = "#FAFAFA",
        onSurfaceHex = "#A1A1AA",
        borderHex = "#27272A",
        glassAlpha = 0.85f,
        isBuiltIn = true
    )

    val auroraGradient = CyberThemeConfig(
        id = "aurora_gradient",
        name = "Deep Blue Gradient",
        mode = ThemeMode.DARK,
        primaryHex = "#38BDF8",
        secondaryHex = "#818CF8",
        backgroundHex = "#040B1A",
        surfaceHex = "#0B1933",
        cardHex = "#11254A",
        onBackgroundHex = "#F8FAFC",
        onSurfaceHex = "#BAE6FD",
        borderHex = "#1E3A5F",
        glassAlpha = 0.72f,
        isBuiltIn = true,
        useGradientBackground = true,
        gradientEndHex = "#0D2B5E"
    )

    val cyberGlass = CyberThemeConfig(
        id = "cyber_glass",
        name = "Glassmorphism",
        mode = ThemeMode.DARK,
        primaryHex = "#60A5FA",
        secondaryHex = "#FFFFFF",
        backgroundHex = "#060E1F",
        surfaceHex = "#0F1D3A",
        cardHex = "#1A2E52",
        onBackgroundHex = "#FFFFFF",
        onSurfaceHex = "#DBEAFE",
        borderHex = "#3B5998",
        glassAlpha = 0.56f,
        isBuiltIn = true,
        useGradientBackground = true,
        gradientEndHex = "#0A1931"
    )

    val builtInThemes: List<CyberThemeConfig> = listOf(
        cyberBlue,
        amoledPure,
        darkObsidian,
        whiteMinimal,
        lightStudio,
        blackCarbon,
        auroraGradient,
        cyberGlass
    )

    val accentPalette: List<String> = listOf(
        "#2563EB", // Premium Blue
        "#3B82F6", // Cyber Sky Blue
        "#0EA5E9", // Electric Cyan
        "#6366F1", // Indigo Pulse
        "#8B5CF6", // Ultra Violet
        "#10B981", // Emerald Signal
        "#F59E0B", // Amber Glow
        "#EF4444", // Crimson Dot
        "#FFFFFF"  // Pure White
    )
}

class ThemeRepository(private val database: CyberLauncherDatabase) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        prettyPrint = true
    }

    suspend fun getAllThemes(): List<CyberThemeConfig> = withContext(Dispatchers.IO) {
        val customs = database.customThemeDao().getAll().mapNotNull { entity ->
            runCatching { json.decodeFromString<CyberThemeConfig>(entity.themeJson) }.getOrNull()
        }
        ThemeCatalog.builtInThemes + customs
    }

    suspend fun resolveActiveTheme(
        activeThemeId: String,
        accentOverrideHex: String,
        modeOverride: ThemeMode,
        autoDarkStartHour: Int,
        autoDarkEndHour: Int,
        systemDark: Boolean
    ): CyberThemeConfig {
        val base = getAllThemes().firstOrNull { it.id == activeThemeId } ?: ThemeCatalog.cyberBlue
        val shouldBeDark = when (modeOverride) {
            ThemeMode.LIGHT -> false
            ThemeMode.DARK, ThemeMode.AMOLED -> true
            ThemeMode.SYSTEM -> systemDark
            ThemeMode.SCHEDULED -> isHourInRange(Calendar.getInstance().get(Calendar.HOUR_OF_DAY), autoDarkStartHour, autoDarkEndHour)
        }
        val themed = if (!shouldBeDark && base.mode != ThemeMode.LIGHT) {
            ThemeCatalog.whiteMinimal.copy(
                id = base.id,
                name = base.name,
                primaryHex = accentOverrideHex.ifBlank { base.primaryHex }
            )
        } else if (shouldBeDark && base.mode == ThemeMode.LIGHT) {
            ThemeCatalog.cyberBlue.copy(
                id = base.id,
                name = base.name,
                primaryHex = accentOverrideHex.ifBlank { base.primaryHex }
            )
        } else {
            base.copy(primaryHex = accentOverrideHex.ifBlank { base.primaryHex })
        }
        return if (modeOverride == ThemeMode.AMOLED && shouldBeDark) {
            themed.copy(backgroundHex = "#000000")
        } else {
            themed
        }
    }

    suspend fun saveCustomTheme(theme: CyberThemeConfig) = withContext(Dispatchers.IO) {
        val clean = theme.copy(isBuiltIn = false)
        database.customThemeDao().upsert(
            CustomThemeEntity(
                id = clean.id,
                name = clean.name,
                themeJson = json.encodeToString(clean)
            )
        )
    }

    suspend fun deleteCustomTheme(id: String) = withContext(Dispatchers.IO) {
        database.customThemeDao().deleteById(id)
    }

    fun exportThemeJson(theme: CyberThemeConfig): String = json.encodeToString(theme)

    fun importThemeJson(rawJson: String): Result<CyberThemeConfig> = runCatching {
        val parsed = json.decodeFromString<CyberThemeConfig>(rawJson)
        require(parsed.name.isNotBlank()) { "Theme name cannot be empty" }
        parsed.copy(
            id = if (parsed.id.isBlank() || parsed.isBuiltIn) "custom_${System.currentTimeMillis()}" else parsed.id,
            isBuiltIn = false
        )
    }

    companion object {
        fun isHourInRange(hour: Int, startHour: Int, endHour: Int): Boolean {
            return if (startHour <= endHour) {
                hour in startHour until endHour
            } else {
                hour >= startHour || hour < endHour
            }
        }
    }
}

fun CyberThemeConfig.toColorScheme(): ColorScheme {
    val primary = ColorUtils.parseHex(primaryHex)
    val secondary = ColorUtils.parseHex(secondaryHex)
    val bg = ColorUtils.parseHex(backgroundHex)
    val surface = ColorUtils.parseHex(surfaceHex)
    val card = ColorUtils.parseHex(cardHex)
    val onBg = ColorUtils.parseHex(onBackgroundHex)
    val onSurface = ColorUtils.parseHex(onSurfaceHex)
    val border = ColorUtils.parseHex(borderHex)
    val isDark = ColorUtils.luminance(backgroundHex) < 0.45f

    return if (isDark) {
        darkColorScheme(
            primary = primary,
            onPrimary = if (ColorUtils.luminance(primaryHex) > 0.6f) Color.Black else Color.White,
            primaryContainer = card,
            onPrimaryContainer = onBg,
            secondary = secondary,
            onSecondary = if (ColorUtils.luminance(secondaryHex) > 0.6f) Color.Black else Color.White,
            background = bg,
            onBackground = onBg,
            surface = surface,
            onSurface = onBg,
            surfaceVariant = card,
            onSurfaceVariant = onSurface,
            outline = border,
            outlineVariant = border.copy(alpha = 0.6f)
        )
    } else {
        lightColorScheme(
            primary = primary,
            onPrimary = if (ColorUtils.luminance(primaryHex) > 0.6f) Color.Black else Color.White,
            primaryContainer = card,
            onPrimaryContainer = onBg,
            secondary = secondary,
            onSecondary = Color.White,
            background = bg,
            onBackground = onBg,
            surface = surface,
            onSurface = onBg,
            surfaceVariant = card,
            onSurfaceVariant = onSurface,
            outline = border,
            outlineVariant = border.copy(alpha = 0.6f)
        )
    }
}

@Composable
fun CyberOsTheme(
    themeConfig: CyberThemeConfig = ThemeCatalog.cyberBlue,
    typography: Typography = MaterialTheme.typography,
    content: @Composable () -> Unit
) {
    // Kept here for callers inspecting system dark theme cleanly
    @Suppress("UNUSED_VARIABLE")
    val systemDark = isSystemInDarkTheme()
    CompositionLocalProvider(LocalCyberTheme provides themeConfig) {
        MaterialTheme(
            colorScheme = themeConfig.toColorScheme(),
            typography = typography,
            content = content
        )
    }
}
