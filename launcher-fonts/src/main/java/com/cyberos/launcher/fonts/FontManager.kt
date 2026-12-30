package com.cyberos.launcher.fonts

import android.content.Context
import android.graphics.Typeface
import android.net.Uri
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.content.res.ResourcesCompat
import com.cyberos.launcher.core.model.FontPreset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

object FontManager {

    private const val FONTS_DIR = "imported_fonts"

    fun resolveFontFamily(preset: FontPreset, importedFontPath: String = ""): FontFamily {
        return when (preset) {
            FontPreset.ORBITRON -> FontFamily(Font(R.font.font_orbitron))
            FontPreset.PLAYFAIR -> FontFamily(Font(R.font.font_playfair))
            FontPreset.PACIFICO -> FontFamily(Font(R.font.font_pacifico))
            FontPreset.DANCING_SCRIPT -> FontFamily(Font(R.font.font_dancing_script))
            FontPreset.FREDOKA -> FontFamily(Font(R.font.font_fredoka))
            FontPreset.CINZEL -> FontFamily(Font(R.font.font_cinzel))
            FontPreset.JETBRAINS_MONO -> FontFamily(Font(R.font.font_jetbrains_mono))
            FontPreset.SPACE_GROTESK -> FontFamily(Font(R.font.font_space_grotesk))
            FontPreset.RIGHTEOUS -> FontFamily(Font(R.font.font_righteous))
            FontPreset.COMFORTAA -> FontFamily(Font(R.font.font_comfortaa))
            FontPreset.CYBER_SANS -> FontFamily(Font(R.font.font_space_grotesk))
            FontPreset.ROUNDED -> FontFamily(Font(R.font.font_fredoka))
            FontPreset.DEFAULT -> FontFamily.Default
            FontPreset.SERIF -> FontFamily.Serif
            FontPreset.MONO -> FontFamily.Monospace
            FontPreset.IMPORTED -> {
                if (importedFontPath.isNotBlank()) {
                    val file = File(importedFontPath)
                    if (file.exists() && file.canRead()) {
                        runCatching { FontFamily(Typeface.createFromFile(file)) }
                            .getOrDefault(FontFamily.SansSerif)
                    } else FontFamily.SansSerif
                } else FontFamily.SansSerif
            }
        }
    }

    fun resolveAndroidTypeface(context: Context, preset: FontPreset, importedFontPath: String = ""): Typeface {
        val resId = when (preset) {
            FontPreset.ORBITRON -> R.font.font_orbitron
            FontPreset.PLAYFAIR -> R.font.font_playfair
            FontPreset.PACIFICO -> R.font.font_pacifico
            FontPreset.DANCING_SCRIPT -> R.font.font_dancing_script
            FontPreset.FREDOKA, FontPreset.ROUNDED -> R.font.font_fredoka
            FontPreset.CINZEL -> R.font.font_cinzel
            FontPreset.JETBRAINS_MONO -> R.font.font_jetbrains_mono
            FontPreset.SPACE_GROTESK, FontPreset.CYBER_SANS -> R.font.font_space_grotesk
            FontPreset.RIGHTEOUS -> R.font.font_righteous
            FontPreset.COMFORTAA -> R.font.font_comfortaa
            else -> 0
        }
        if (resId != 0) {
            return runCatching { ResourcesCompat.getFont(context, resId) }.getOrNull() ?: Typeface.SANS_SERIF
        }
        return when (preset) {
            FontPreset.SERIF -> Typeface.SERIF
            FontPreset.MONO -> Typeface.MONOSPACE
            FontPreset.IMPORTED -> {
                val file = File(importedFontPath)
                if (importedFontPath.isNotBlank() && file.exists()) {
                    runCatching { Typeface.createFromFile(file) }.getOrDefault(Typeface.SANS_SERIF)
                } else Typeface.SANS_SERIF
            }
            else -> Typeface.SANS_SERIF
        }
    }

    suspend fun importFontFromUri(context: Context, uri: Uri): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.filesDir, FONTS_DIR).apply { mkdirs() }
            val ext = resolveExtension(context, uri)
            require(ext == "ttf" || ext == "otf") { "Only .ttf and .otf font files are supported" }
            val target = File(dir, "custom_${System.currentTimeMillis()}.$ext")
            context.contentResolver.openInputStream(uri)?.use { input ->
                target.outputStream().use { output -> input.copyTo(output) }
            } ?: error("Unable to read selected font file")
            Typeface.createFromFile(target)
            target.absolutePath
        }
    }

    fun buildTypography(
        preset: FontPreset,
        importedFontPath: String,
        scale: Float = 1.0f,
        weightValue: Int = 500
    ): Typography {
        val family = resolveFontFamily(preset, importedFontPath)
        val clampedScale = scale.coerceIn(0.8f, 1.35f)
        val baseWeight = FontWeight(weightValue.coerceIn(300, 800))
        val boldWeight = FontWeight((weightValue + 200).coerceIn(500, 900))
        val letterSpacing = when (preset) {
            FontPreset.ORBITRON, FontPreset.CINZEL -> 0.5.sp
            FontPreset.CYBER_SANS, FontPreset.SPACE_GROTESK -> (-0.2).sp
            FontPreset.JETBRAINS_MONO, FontPreset.MONO -> 0.1.sp
            else -> 0.sp
        }

        return Typography(
            displayLarge = TextStyle(fontFamily = family, fontWeight = boldWeight, fontSize = (40f * clampedScale).sp, letterSpacing = letterSpacing),
            displayMedium = TextStyle(fontFamily = family, fontWeight = boldWeight, fontSize = (32f * clampedScale).sp, letterSpacing = letterSpacing),
            headlineLarge = TextStyle(fontFamily = family, fontWeight = boldWeight, fontSize = (26f * clampedScale).sp, letterSpacing = letterSpacing),
            headlineMedium = TextStyle(fontFamily = family, fontWeight = boldWeight, fontSize = (22f * clampedScale).sp, letterSpacing = letterSpacing),
            titleLarge = TextStyle(fontFamily = family, fontWeight = boldWeight, fontSize = (19f * clampedScale).sp, letterSpacing = letterSpacing),
            titleMedium = TextStyle(fontFamily = family, fontWeight = baseWeight, fontSize = (16f * clampedScale).sp, letterSpacing = letterSpacing),
            titleSmall = TextStyle(fontFamily = family, fontWeight = baseWeight, fontSize = (14f * clampedScale).sp, letterSpacing = letterSpacing),
            bodyLarge = TextStyle(fontFamily = family, fontWeight = baseWeight, fontSize = (15f * clampedScale).sp),
            bodyMedium = TextStyle(fontFamily = family, fontWeight = baseWeight, fontSize = (13.5f * clampedScale).sp),
            bodySmall = TextStyle(fontFamily = family, fontWeight = baseWeight, fontSize = (12f * clampedScale).sp),
            labelLarge = TextStyle(fontFamily = family, fontWeight = boldWeight, fontSize = (13.5f * clampedScale).sp),
            labelMedium = TextStyle(fontFamily = family, fontWeight = baseWeight, fontSize = (11.5f * clampedScale).sp),
            labelSmall = TextStyle(fontFamily = family, fontWeight = baseWeight, fontSize = (10.5f * clampedScale).sp)
        )
    }

    private fun resolveExtension(context: Context, uri: Uri): String {
        val mime = context.contentResolver.getType(uri).orEmpty().lowercase()
        val path = uri.lastPathSegment.orEmpty().lowercase()
        return when {
            path.endsWith(".otf") || mime.contains("otf") || mime.contains("opentype") -> "otf"
            path.endsWith(".ttf") || mime.contains("ttf") || mime.contains("truetype") -> "ttf"
            else -> "ttf"
        }
    }
}
