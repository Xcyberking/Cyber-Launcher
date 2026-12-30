package com.cyberos.launcher.fonts

import android.content.Context
import android.graphics.Typeface
import android.net.Uri
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.cyberos.launcher.core.model.FontPreset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

object FontManager {

    private const val FONTS_DIR = "imported_fonts"

    fun resolveFontFamily(preset: FontPreset, importedFontPath: String): FontFamily {
        return when (preset) {
            FontPreset.CYBER_SANS -> FontFamily.SansSerif
            FontPreset.DEFAULT -> FontFamily.Default
            FontPreset.SERIF -> FontFamily.Serif
            FontPreset.MONO -> FontFamily.Monospace
            FontPreset.ROUNDED -> FontFamily.Cursive.takeIf { false } ?: FontFamily.SansSerif
            FontPreset.IMPORTED -> {
                if (importedFontPath.isNotBlank()) {
                    val file = File(importedFontPath)
                    if (file.exists() && file.canRead()) {
                        runCatching {
                            val tf = Typeface.createFromFile(file)
                            FontFamily(tf)
                        }.getOrDefault(FontFamily.SansSerif)
                    } else {
                        FontFamily.SansSerif
                    }
                } else {
                    FontFamily.SansSerif
                }
            }
        }
    }

    fun resolveAndroidTypeface(preset: FontPreset, importedFontPath: String): Typeface {
        return when (preset) {
            FontPreset.SERIF -> Typeface.SERIF
            FontPreset.MONO -> Typeface.MONOSPACE
            FontPreset.IMPORTED -> {
                val file = File(importedFontPath)
                if (importedFontPath.isNotBlank() && file.exists()) {
                    runCatching { Typeface.createFromFile(file) }.getOrDefault(Typeface.SANS_SERIF)
                } else {
                    Typeface.SANS_SERIF
                }
            }
            else -> Typeface.SANS_SERIF
        }
    }

    suspend fun importFontFromUri(context: Context, uri: Uri): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.filesDir, FONTS_DIR).apply { mkdirs() }
            val ext = resolveExtension(context, uri)
            require(ext == "ttf" || ext == "otf") {
                "Only .ttf and .otf font files are supported"
            }
            val target = File(dir, "custom_${System.currentTimeMillis()}.$ext")
            context.contentResolver.openInputStream(uri)?.use { input ->
                target.outputStream().use { output -> input.copyTo(output) }
            } ?: error("Unable to read selected font file")

            // Validate the typeface parses cleanly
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
            FontPreset.CYBER_SANS -> (-0.2).sp
            FontPreset.MONO -> 0.2.sp
            else -> 0.sp
        }

        return Typography(
            displayLarge = TextStyle(fontFamily = family, fontWeight = boldWeight, fontSize = (42f * clampedScale).sp, letterSpacing = letterSpacing),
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
