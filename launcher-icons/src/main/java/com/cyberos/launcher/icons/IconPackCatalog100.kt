package com.cyberos.launcher.icons

import android.content.Context
import android.content.Intent
import android.content.pm.ShortcutInfo
import android.content.pm.ShortcutManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as AColor
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.SweepGradient
import android.graphics.drawable.Icon
import android.os.Build
import com.cyberos.launcher.core.model.AppInfo

enum class IconMaterialKind {
    NEUMORPHIC,
    CLAY_WHITE,
    GOLD_LUXURY,
    RAINBOW_RING,
    MATTE_DARK,
    GLASS,
    FLUFFY,
    MONO,
    OUTLINE,
    NEON
}

data class StyledIconPackSpec(
    val id: String,
    val name: String,
    val category: String,
    val material: IconMaterialKind,
    val bgTopHex: String,
    val bgBottomHex: String,
    val rimStartHex: String,
    val rimEndHex: String,
    val isRainbowRim: Boolean = false,
    val innerInsetFraction: Float = 0.14f,
    val grayscale: Boolean = false
)

/**
 * 104 distinct built-in styled icon packs spanning Neumorphic Neon, Matte Obsidian 3D,
 * White Clay 3D, Black & Gold Luxury, Rainbow Prism, Fluffy Emerald, Frosted Glass, Mono & Neon.
 */
object IconPackCatalog100 {

    val categories: List<String> = listOf(
        "All", "3D Clay", "Neumorphic", "Dark Matte", "Rainbow", "Luxury Gold", "Neon", "Glass", "Mono", "Minimal"
    )

    private val featured: List<StyledIconPackSpec> = listOf(
        StyledIconPackSpec("neumorphic_neon_ring", "Neumorphic Neon Ring", "Neumorphic", IconMaterialKind.NEUMORPHIC, "#1B2029", "#0D1016", "#60A5FA", "#C084FC", isRainbowRim = true, innerInsetFraction = 0.16f),
        StyledIconPackSpec("obsidian_matte_3d", "Obsidian Matte 3D", "Dark Matte", IconMaterialKind.MATTE_DARK, "#25272E", "#101216", "#4B5563", "#1F2937", innerInsetFraction = 0.13f),
        StyledIconPackSpec("white_clay_3d", "White Clay 3D", "3D Clay", IconMaterialKind.CLAY_WHITE, "#FFFFFF", "#DDE3EC", "#FFFFFF", "#B8C2D1", innerInsetFraction = 0.15f),
        StyledIconPackSpec("black_gold_luxury", "Black & Gold Luxury", "Luxury Gold", IconMaterialKind.GOLD_LUXURY, "#17140E", "#070604", "#FCD34D", "#B45309", innerInsetFraction = 0.15f),
        StyledIconPackSpec("rainbow_prism_dark", "Dark Rainbow Prism", "Rainbow", IconMaterialKind.RAINBOW_RING, "#121218", "#050507", "#FF4D6D", "#38BDF8", isRainbowRim = true, innerInsetFraction = 0.14f),
        StyledIconPackSpec("fluffy_emerald", "Fluffy Emerald 3D", "3D Clay", IconMaterialKind.FLUFFY, "#14532D", "#052E16", "#4ADE80", "#16A34A", innerInsetFraction = 0.14f),
        StyledIconPackSpec("ios_dark_glass", "iOS Dark Glass", "Glass", IconMaterialKind.GLASS, "#262A33", "#0A0B0E", "#FFFFFF", "#334155", innerInsetFraction = 0.14f),
        StyledIconPackSpec("torn_edge_outline", "Crisp White Outline", "Minimal", IconMaterialKind.OUTLINE, "#05070B", "#000000", "#FFFFFF", "#CBD5E1", innerInsetFraction = 0.17f),
        StyledIconPackSpec("crimson_edge_glow", "Crimson Edge Glow", "Neon", IconMaterialKind.NEON, "#1C080C", "#070203", "#F87171", "#991B1B", innerInsetFraction = 0.15f),
        StyledIconPackSpec("pure_mono_silver", "Titanium Monochrome", "Mono", IconMaterialKind.MONO, "#262930", "#0E1014", "#94A3B8", "#334155", grayscale = true, innerInsetFraction = 0.13f),
        StyledIconPackSpec("frost_white_clay", "Ice Cloud Clay", "3D Clay", IconMaterialKind.CLAY_WHITE, "#F8FAFC", "#CBD5E1", "#FFFFFF", "#93C5FD", innerInsetFraction = 0.15f),
        StyledIconPackSpec("sage_botanical_glass", "Sage Mint Botanical", "Glass", IconMaterialKind.GLASS, "#1E3026", "#0D1611", "#86EFAC", "#3F624D", innerInsetFraction = 0.14f)
    )

    private val palettePairs = listOf(
        Triple("Electric Blue", "#0C1E3E", "#3B82F6"),
        Triple("Cyan Pulse", "#082834", "#22D3EE"),
        Triple("Indigo Depth", "#16183F", "#818CF8"),
        Triple("Ultra Violet", "#24103B", "#C084FC"),
        Triple("Magenta Neon", "#350B29", "#F472B6"),
        Triple("Rose Velvet", "#380D1B", "#FB7185"),
        Triple("Ruby Fire", "#380909", "#EF4444"),
        Triple("Solar Amber", "#361B07", "#FB923C"),
        Triple("Champagne Gold", "#2E230B", "#FBBF24"),
        Triple("Acid Lime", "#1C2E09", "#A3E635"),
        Triple("Emerald Mint", "#072E20", "#34D399"),
        Triple("Arctic Teal", "#082B2D", "#2DD4BF"),
        Triple("Steel Slate", "#1B212C", "#94A3B8"),
        Triple("Obsidian Ink", "#0E1015", "#64748B"),
        Triple("Soft Pearl", "#EEF2FF", "#6366F1"),
        Triple("Milk Clay", "#F8FAFC", "#0EA5E9"),
        Triple("Warm Sand", "#F5EFE6", "#D97706"),
        Triple("Blush Clay", "#FDF2F8", "#EC4899"),
        Triple("Mint Foam", "#ECFDF5", "#059669"),
        Triple("Lavender Mist", "#F5F3FF", "#7C3AED"),
        Triple("Copper Luxe", "#2B140C", "#EA580C"),
        Triple("Sapphire", "#0A1B47", "#60A5FA"),
        Triple("Aurora Borealis", "#06212B", "#6EE7B7")
    )

    private val series = listOf(
        Triple("Neumorphic", "Neumorphic", IconMaterialKind.NEUMORPHIC),
        Triple("Clay 3D", "3D Clay", IconMaterialKind.CLAY_WHITE),
        Triple("Gold Rim", "Luxury Gold", IconMaterialKind.GOLD_LUXURY),
        Triple("Neon Ring", "Neon", IconMaterialKind.NEON)
    )

    val all: List<StyledIconPackSpec> = buildList {
        addAll(featured)
        var counter = 1
        for ((seriesName, category, mat) in series) {
            for ((colorName, baseBg, accent) in palettePairs) {
                val isLight = mat == IconMaterialKind.CLAY_WHITE
                val bgTop = if (isLight) "#FFFFFF" else baseBg
                val bgBot = if (isLight) "#DDE5F0" else "#07090E"
                val id = "pack_${mat.name.lowercase()}_${counter++}"
                add(
                    StyledIconPackSpec(
                        id = id,
                        name = "$colorName $seriesName",
                        category = category,
                        material = mat,
                        bgTopHex = bgTop,
                        bgBottomHex = bgBot,
                        rimStartHex = accent,
                        rimEndHex = if (mat == IconMaterialKind.GOLD_LUXURY) "#FCD34D" else "#FFFFFF",
                        isRainbowRim = (counter % 9 == 0),
                        innerInsetFraction = if (mat == IconMaterialKind.NEUMORPHIC) 0.16f else 0.13f,
                        grayscale = (mat == IconMaterialKind.MONO)
                    )
                )
            }
        }
    }

    fun findById(id: String): StyledIconPackSpec {
        return all.firstOrNull { it.id == id } ?: featured.first()
    }

    /**
     * Renders a crisp 256×256 styled icon bitmap so ANY individual app icon can be pinned
     * directly onto ANY third-party default launcher (Vivo, Samsung, Xiaomi, Pixel) via
     * ShortcutManager.requestPinShortcut() — NO need to switch default launchers!
     */
    fun renderStyledIconBitmap(sourceBitmap: Bitmap?, spec: StyledIconPackSpec): Bitmap {
        val size = 256
        val out = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        val rect = RectF(10f, 10f, size - 10f, size - 10f)
        val corner = 68f

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, 0f, size.toFloat(),
                safeColor(spec.bgTopHex),
                safeColor(spec.bgBottomHex),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(rect, corner, corner, bgPaint)

        // Subtle top glass sheen
        val sheenPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 10f, 0f, size * 0.45f,
                AColor.argb(if (spec.material == IconMaterialKind.CLAY_WHITE) 110 else 48, 255, 255, 255),
                AColor.TRANSPARENT,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(rect, corner, corner, sheenPaint)

        // Draw app artwork centered inside with styled inset
        if (sourceBitmap != null) {
            val pad = size * spec.innerInsetFraction.coerceIn(0.08f, 0.22f)
            val dst = RectF(pad, pad, size - pad, size - pad)
            val path = android.graphics.Path().apply {
                addRoundRect(dst, 46f, 46f, android.graphics.Path.Direction.CW)
            }
            canvas.save()
            canvas.clipPath(path)
            val imgPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
            if (spec.grayscale) {
                val cm = android.graphics.ColorMatrix().apply { setSaturation(0f) }
                imgPaint.colorFilter = android.graphics.ColorMatrixColorFilter(cm)
            }
            canvas.drawBitmap(sourceBitmap, null, dst, imgPaint)
            canvas.restore()
        }

        // Styled rim / bezel border
        val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = if (spec.isRainbowRim || spec.material == IconMaterialKind.GOLD_LUXURY) 9f else 5f
            shader = if (spec.isRainbowRim) {
                SweepGradient(
                    size / 2f, size / 2f,
                    intArrayOf(
                        AColor.parseColor("#FF4D6D"),
                        AColor.parseColor("#FB923C"),
                        AColor.parseColor("#FACC15"),
                        AColor.parseColor("#22C55E"),
                        AColor.parseColor("#38BDF8"),
                        AColor.parseColor("#818CF8"),
                        AColor.parseColor("#D946EF"),
                        AColor.parseColor("#FF4D6D")
                    ),
                    null
                )
            } else {
                LinearGradient(
                    0f, 0f, size.toFloat(), size.toFloat(),
                    safeColor(spec.rimStartHex),
                    safeColor(spec.rimEndHex),
                    Shader.TileMode.CLAMP
                )
            }
        }
        canvas.drawRoundRect(rect, corner, corner, rimPaint)
        return out
    }

    /**
     * Pins an individual styled app icon straight to the user's current default launcher
     * (works WITHOUT making CYBER OS the default launcher!).
     */
    fun pinStyledAppToSystemLauncher(
        context: Context,
        app: AppInfo,
        spec: StyledIconPackSpec,
        sourceBitmap: Bitmap?
    ): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
        val sm = context.getSystemService(ShortcutManager::class.java) ?: return false
        if (!sm.isRequestPinShortcutSupported) return false

        val launchIntent = context.packageManager.getLaunchIntentForPackage(app.packageName) ?: return false
        launchIntent.action = Intent.ACTION_MAIN
        val styledBmp = renderStyledIconBitmap(sourceBitmap, spec)
        val sc = ShortcutInfo.Builder(context, "cyber_icon_${app.packageName}_${spec.id}")
            .setShortLabel(app.displayLabel)
            .setLongLabel(app.displayLabel)
            .setIcon(Icon.createWithBitmap(styledBmp))
            .setIntent(launchIntent)
            .build()
        return runCatching { sm.requestPinShortcut(sc, null) }.getOrDefault(false)
    }

    private fun safeColor(hex: String): Int {
        return runCatching { AColor.parseColor(hex) }.getOrDefault(AColor.BLUE)
    }
}
