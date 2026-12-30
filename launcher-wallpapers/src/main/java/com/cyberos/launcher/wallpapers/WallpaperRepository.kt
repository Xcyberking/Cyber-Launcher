package com.cyberos.launcher.wallpapers

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.net.Uri
import com.cyberos.launcher.core.db.CyberLauncherDatabase
import com.cyberos.launcher.core.db.WallpaperEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.cos
import kotlin.math.sin

data class WallpaperPreset(
    val id: String,
    val title: String,
    val style: String,
    val primaryHex: String,
    val secondaryHex: String,
    val accentHex: String
)

enum class WallpaperTarget(val label: String, val flag: Int) {
    HOME("Home Screen", WallpaperManager.FLAG_SYSTEM),
    LOCK("Lock Screen", WallpaperManager.FLAG_LOCK),
    BOTH("Home & Lock", WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK)
}

object WallpaperCatalog {
    val presets: List<WallpaperPreset> = listOf(
        WallpaperPreset("cosmic_planets", "Cosmic Planets", "planets", "#15171C", "#232730", "#F97316"),
        WallpaperPreset("ios_obsidian_mist", "iOS Obsidian Mist", "obsidian_mist", "#0A0B0E", "#2C303A", "#FFFFFF"),
        WallpaperPreset("dark_rainbow_prism", "Dark Rainbow Prism", "rainbow_prism", "#000000", "#110B1E", "#EC4899"),
        WallpaperPreset("sage_botanical", "Sage Botanical", "sage", "#1C2E24", "#557A60", "#6EE7B7"),
        WallpaperPreset("periwinkle_aura", "Periwinkle Aura", "orbs", "#8EA3F5", "#F0E6DE", "#6366F1"),
        WallpaperPreset("cyber_horizon", "Cyber Horizon", "orbs", "#020617", "#0F2A5A", "#3B82F6"),
        WallpaperPreset("pure_amoled_grid", "AMOLED Dot Grid", "dots", "#000000", "#0A0F1A", "#2563EB"),
        WallpaperPreset("deep_blue_wave", "Deep Blue Pulse", "waves", "#040B1A", "#0D2B5E", "#60A5FA"),
        WallpaperPreset("carbon_minimal", "Carbon Slate", "orbs", "#09090B", "#18181B", "#A1A1AA"),
        WallpaperPreset("white_minimal_wp", "Pure White Mist", "orbs", "#FFFFFF", "#E2E8F0", "#2563EB"),
        WallpaperPreset("electric_matrix", "Signal Matrix", "grid", "#020617", "#071426", "#38BDF8"),
        WallpaperPreset("indigo_eclipse", "Indigo Eclipse", "rings", "#050314", "#1E1B4B", "#818CF8"),
        WallpaperPreset("emerald_pulse", "Emerald Signal", "waves", "#02120E", "#064E3B", "#10B981")
    )
}

class WallpaperRepository(
    private val context: Context,
    private val database: CyberLauncherDatabase = CyberLauncherDatabase.getInstance(context)
) {
    private val wpDir: File by lazy { File(context.filesDir, "wallpapers").apply { mkdirs() } }

    suspend fun ensureDefaultsSeeded() = withContext(Dispatchers.IO) {
        val existing = database.wallpaperDao().getAll().map { it.id }.toSet()
        for (preset in WallpaperCatalog.presets) {
            if (preset.id !in existing) {
                database.wallpaperDao().upsert(
                    WallpaperEntity(
                        id = preset.id,
                        title = preset.title,
                        type = "PROCEDURAL",
                        sourceUri = preset.style,
                        primaryColorHex = preset.primaryHex,
                        secondaryColorHex = preset.secondaryHex
                    )
                )
            }
        }
    }

    fun renderProceduralBitmap(
        preset: WallpaperPreset,
        width: Int = 1080,
        height: Int = 2400,
        blurRadius: Float = 0f,
        brightness: Float = 1.0f
    ): Bitmap {
        if (preset.id == "cosmic_planets") {
            val bundled = runCatching {
                BitmapFactory.decodeResource(context.resources, R.drawable.wp_cosmic_planets)
            }.getOrNull()
            if (bundled != null) {
                return postProcess(bundled, blurRadius, brightness)
            }
        }

        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val c1 = runCatching { Color.parseColor(preset.primaryHex) }.getOrDefault(Color.BLACK)
        val c2 = runCatching { Color.parseColor(preset.secondaryHex) }.getOrDefault(Color.DKGRAY)
        val accent = runCatching { Color.parseColor(preset.accentHex) }.getOrDefault(Color.BLUE)

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, 0f, width.toFloat(), height.toFloat(), c1, c2, Shader.TileMode.CLAMP)
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        when (preset.style) {
            "planets" -> {
                // Layered paper-cut dark topographic ridges + glowing planets (inspired by uploaded space wallpaper)
                val layerPaint = Paint(Paint.ANTI_ALIAS_FLAG)
                val shades = listOf("#1D2026", "#23272F", "#1A1D23", "#262B34", "#17191E", "#20242B")
                for (i in 0..5) {
                    layerPaint.color = Color.parseColor(shades[i % shades.size])
                    val path = android.graphics.Path()
                    val baseY = height * (0.14f + i * 0.145f)
                    path.moveTo(0f, baseY)
                    var x = 0f
                    while (x <= width) {
                        val y = baseY + sin((x / width) * Math.PI * 2.1 + i * 1.1).toFloat() * 90f
                        path.lineTo(x, y)
                        x += 28f
                    }
                    path.lineTo(width.toFloat(), height.toFloat())
                    path.lineTo(0f, height.toFloat())
                    path.close()
                    canvas.drawPath(path, layerPaint)
                }
                // Tiny star field
                val starP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
                for (i in 0..140) {
                    val sx = ((i * 197 + 43) % width).toFloat()
                    val sy = ((i * 353 + 97) % height).toFloat()
                    starP.alpha = 50 + (i % 6) * 26
                    canvas.drawCircle(sx, sy, if (i % 13 == 0) 3.5f else 1.8f, starP)
                }
                // Center banded Jupiter-style planet
                val jx = width * 0.54f
                val jy = height * 0.45f
                val jr = width * 0.21f
                val jPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(jx - jr, jy - jr, jx + jr, jy + jr,
                        Color.parseColor("#D1D5DB"), Color.parseColor("#4B5563"), Shader.TileMode.CLAMP)
                }
                canvas.drawCircle(jx, jy, jr, jPaint)
                val bandP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F59E0B"); alpha = 210 }
                canvas.drawOval(jx - jr * 0.96f, jy - jr * 0.22f, jx + jr * 0.96f, jy + jr * 0.08f, bandP)
                // Ringed Saturn-style planet
                val rx = width * 0.24f
                val ry = height * 0.40f
                val rr = width * 0.095f
                val ringP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE; strokeWidth = 14f; color = Color.parseColor("#9CA3AF"); alpha = 150
                }
                canvas.save()
                canvas.rotate(-22f, rx, ry)
                canvas.drawOval(rx - rr * 1.9f, ry - rr * 0.42f, rx + rr * 1.9f, ry + rr * 0.42f, ringP)
                canvas.restore()
                val satP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(rx - rr * 0.3f, ry - rr * 0.3f, rr * 1.4f,
                        Color.parseColor("#9CA3AF"), Color.parseColor("#1F2937"), Shader.TileMode.CLAMP)
                }
                canvas.drawCircle(rx, ry, rr, satP)
                // Warm orange orb & blue/teal lower planets
                val oPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(width * 0.31f, height * 0.67f, width * 0.14f,
                        Color.parseColor("#FDBA74"), Color.parseColor("#EA580C"), Shader.TileMode.CLAMP)
                }
                canvas.drawCircle(width * 0.32f, height * 0.69f, width * 0.095f, oPaint)
                val bPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(width * 0.66f, height * 0.77f, width * 0.1f,
                        Color.parseColor("#60A5FA"), Color.parseColor("#1E3A8A"), Shader.TileMode.CLAMP)
                }
                canvas.drawCircle(width * 0.67f, height * 0.79f, width * 0.068f, bPaint)
                val tPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(width * 0.25f, height * 0.87f, width * 0.15f,
                        Color.parseColor("#2DD4BF"), Color.parseColor("#0E7490"), Shader.TileMode.CLAMP)
                }
                canvas.drawCircle(width * 0.28f, height * 0.89f, width * 0.11f, tPaint)
            }
            "obsidian_mist" -> {
                val p1 = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(width * 0.5f, height * 0.38f, width * 0.9f,
                        Color.argb(115, 226, 232, 240), Color.TRANSPARENT, Shader.TileMode.CLAMP)
                }
                val p2 = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(width * 0.5f, height * 0.9f, width * 0.85f,
                        Color.argb(90, 71, 85, 105), Color.TRANSPARENT, Shader.TileMode.CLAMP)
                }
                canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), p1)
                canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), p2)
            }
            "rainbow_prism" -> {
                val colors = listOf("#FF4D6D", "#F97316", "#FACC15", "#22C55E", "#38BDF8", "#6366F1", "#D946EF")
                val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 24f }
                colors.forEachIndexed { idx, hex ->
                    p.color = Color.parseColor(hex)
                    p.alpha = 85
                    canvas.drawCircle(width * 0.5f, height * 0.52f, width * (0.28f + idx * 0.085f), p)
                }
            }
            "sage" -> {
                val halo = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(width * 0.35f, height * 0.28f, width * 0.9f,
                        Color.argb(150, 110, 231, 183), Color.TRANSPARENT, Shader.TileMode.CLAMP)
                }
                canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), halo)
                val arc = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE; strokeWidth = 10f; color = Color.parseColor("#6EE7B7"); alpha = 55
                }
                canvas.drawCircle(width * 0.88f, height * 0.48f, width * 0.42f, arc)
                canvas.drawCircle(width * 0.16f, height * 0.84f, width * 0.28f, arc)
            }
            "dots" -> {
                val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = accent
                    alpha = 65
                }
                val step = 54f
                var y = step
                while (y < height) {
                    var x = step
                    while (x < width) {
                        val boost = if (((x + y).toInt() % 5) == 0) 4.2f else 2.0f
                        canvas.drawCircle(x, y, boost, p)
                        x += step
                    }
                    y += step
                }
            }
            "grid" -> {
                val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = accent
                    alpha = 40
                    strokeWidth = 2f
                }
                var y = 0f
                while (y < height) {
                    canvas.drawLine(0f, y, width.toFloat(), y, p)
                    y += 80f
                }
                var x = 0f
                while (x < width) {
                    canvas.drawLine(x, 0f, x, height.toFloat(), p)
                    x += 80f
                }
                val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(
                        width * 0.5f, height * 0.35f, width * 0.7f,
                        Color.argb(120, Color.red(accent), Color.green(accent), Color.blue(accent)),
                        Color.TRANSPARENT, Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), glow)
            }
            "waves" -> {
                val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = 5f
                    color = accent
                }
                for (i in 0..8) {
                    p.alpha = 20 + i * 16
                    val baseY = height * (0.35f + i * 0.065f)
                    val path = android.graphics.Path()
                    path.moveTo(0f, baseY)
                    var x = 0f
                    while (x <= width) {
                        val y = baseY + sin((x / width) * Math.PI * 2.5 + i * 0.6).toFloat() * 68f
                        path.lineTo(x, y)
                        x += 20f
                    }
                    canvas.drawPath(path, p)
                }
            }
            "rings" -> {
                val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    color = accent
                }
                val cx = width * 0.5f
                val cy = height * 0.44f
                for (i in 1..10) {
                    p.alpha = (180 - i * 15).coerceAtLeast(18)
                    p.strokeWidth = if (i % 3 == 0) 6f else 2.5f
                    canvas.drawCircle(cx, cy, i * 95f, p)
                }
            }
            else -> {
                val orb1 = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(
                        width * 0.25f, height * 0.28f, width * 0.85f,
                        Color.argb(145, Color.red(accent), Color.green(accent), Color.blue(accent)),
                        Color.TRANSPARENT, Shader.TileMode.CLAMP
                    )
                }
                val orb2 = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(
                        width * 0.82f, height * 0.72f, width * 0.72f,
                        Color.argb(110, Color.red(accent), Color.green(accent), Color.blue(accent)),
                        Color.TRANSPARENT, Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), orb1)
                canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), orb2)
            }
        }

        return postProcess(bitmap, blurRadius, brightness)
    }

    fun renderGradientBitmap(
        startHex: String,
        endHex: String,
        angleDegrees: Float = 135f,
        width: Int = 1080,
        height: Int = 2400,
        blurRadius: Float = 0f,
        brightness: Float = 1.0f
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val rad = Math.toRadians(angleDegrees.toDouble())
        val dx = cos(rad).toFloat() * width * 0.5f
        val dy = sin(rad).toFloat() * height * 0.5f
        val cx = width * 0.5f
        val cy = height * 0.5f
        val c1 = runCatching { Color.parseColor(startHex) }.getOrDefault(Color.BLUE)
        val c2 = runCatching { Color.parseColor(endHex) }.getOrDefault(Color.BLACK)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(cx - dx, cy - dy, cx + dx, cy + dy, c1, c2, Shader.TileMode.CLAMP)
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
        return postProcess(bitmap, blurRadius, brightness)
    }

    suspend fun saveCustomPhoto(uri: Uri, title: String): Result<WallpaperEntity> = withContext(Dispatchers.IO) {
        runCatching {
            val bitmap = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream)
            } ?: error("Failed to load image")
            val id = "photo_${System.currentTimeMillis()}"
            val file = File(wpDir, "$id.jpg")
            file.outputStream().use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 92, out)
            }
            val entity = WallpaperEntity(
                id = id,
                title = title.ifBlank { "Custom Photo" },
                type = "CUSTOM_PHOTO",
                sourceUri = file.absolutePath
            )
            database.wallpaperDao().upsert(entity)
            entity
        }
    }

    suspend fun applyBitmap(
        bitmap: Bitmap,
        target: WallpaperTarget = WallpaperTarget.BOTH
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val wm = WallpaperManager.getInstance(context)
            wm.setBitmap(bitmap, null, true, target.flag)
            Unit
        }
    }

    suspend fun applyPreset(
        preset: WallpaperPreset,
        target: WallpaperTarget = WallpaperTarget.BOTH,
        blurRadius: Float = 0f,
        brightness: Float = 1.0f
    ): Result<Unit> = withContext(Dispatchers.IO) {
        val dm = context.resources.displayMetrics
        val bmp = renderProceduralBitmap(
            preset = preset,
            width = dm.widthPixels.coerceAtLeast(1080),
            height = dm.heightPixels.coerceAtLeast(2400),
            blurRadius = blurRadius,
            brightness = brightness
        )
        applyBitmap(bmp, target)
    }

    suspend fun applyEntity(
        entity: WallpaperEntity,
        target: WallpaperTarget = WallpaperTarget.BOTH,
        blurRadius: Float = 0f,
        brightness: Float = 1.0f
    ): Result<Unit> = withContext(Dispatchers.IO) {
        val dm = context.resources.displayMetrics
        val w = dm.widthPixels.coerceAtLeast(1080)
        val h = dm.heightPixels.coerceAtLeast(2400)
        when (entity.type) {
            "CUSTOM_PHOTO" -> {
                val bmp = BitmapFactory.decodeFile(entity.sourceUri)
                    ?: return@withContext Result.failure(IllegalStateException("Wallpaper file not found"))
                applyBitmap(postProcess(bmp, blurRadius, brightness), target)
            }
            "GRADIENT" -> {
                val bmp = renderGradientBitmap(entity.primaryColorHex, entity.secondaryColorHex, 135f, w, h, blurRadius, brightness)
                applyBitmap(bmp, target)
            }
            else -> {
                val preset = WallpaperCatalog.presets.firstOrNull { it.id == entity.id }
                    ?: WallpaperPreset(entity.id, entity.title, entity.sourceUri, entity.primaryColorHex, entity.secondaryColorHex, "#2563EB")
                applyPreset(preset, target, blurRadius, brightness)
            }
        }
    }

    suspend fun toggleFavorite(id: String, isFavorite: Boolean) = withContext(Dispatchers.IO) {
        database.wallpaperDao().setFavorite(id, isFavorite)
    }

    suspend fun saveGradientPreset(title: String, startHex: String, endHex: String) = withContext(Dispatchers.IO) {
        val entity = WallpaperEntity(
            id = "grad_${System.currentTimeMillis()}",
            title = title.ifBlank { "Custom Gradient" },
            type = "GRADIENT",
            sourceUri = "gradient",
            primaryColorHex = startHex,
            secondaryColorHex = endHex
        )
        database.wallpaperDao().upsert(entity)
    }

    private fun postProcess(source: Bitmap, blurRadius: Float, brightness: Float): Bitmap {
        var result = source
        if (blurRadius > 0.5f) {
            // Fast box-blur via downscale/upscale works identically on Android 10–16 with low memory
            val factor = (1f + blurRadius / 6f).coerceIn(1f, 8f)
            val smallW = (source.width / factor).toInt().coerceAtLeast(24)
            val smallH = (source.height / factor).toInt().coerceAtLeast(24)
            val small = Bitmap.createScaledBitmap(source, smallW, smallH, true)
            result = Bitmap.createScaledBitmap(small, source.width, source.height, true)
        }
        val b = brightness.coerceIn(0.3f, 1.5f)
        if (kotlin.math.abs(b - 1.0f) > 0.02f) {
            val adjusted = Bitmap.createBitmap(result.width, result.height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(adjusted)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG)
            val cm = android.graphics.ColorMatrix(
                floatArrayOf(
                    b, 0f, 0f, 0f, 0f,
                    0f, b, 0f, 0f, 0f,
                    0f, 0f, b, 0f, 0f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            paint.colorFilter = android.graphics.ColorMatrixColorFilter(cm)
            canvas.drawBitmap(result, 0f, 0f, paint)
            result = adjusted
        }
        return result
    }
}
