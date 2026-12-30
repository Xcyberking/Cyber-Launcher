package com.cyberos.launcher.core.ui

import androidx.compose.ui.graphics.Color
import android.graphics.Color as AndroidColor

object ColorUtils {
    fun parseHex(hex: String, fallback: Color = Color(0xFF2563EB)): Color {
        return runCatching { Color(AndroidColor.parseColor(hex.trim())) }.getOrDefault(fallback)
    }

    fun toHex(color: Color, includeAlpha: Boolean = false): String {
        val a = (color.alpha * 255).toInt().coerceIn(0, 255)
        val r = (color.red * 255).toInt().coerceIn(0, 255)
        val g = (color.green * 255).toInt().coerceIn(0, 255)
        val b = (color.blue * 255).toInt().coerceIn(0, 255)
        return if (includeAlpha) {
            String.format("#%02X%02X%02X%02X", a, r, g, b)
        } else {
            String.format("#%02X%02X%02X", r, g, b)
        }
    }

    fun luminance(hex: String): Float {
        val c = parseHex(hex)
        return 0.2126f * c.red + 0.7152f * c.green + 0.0722f * c.blue
    }
}
