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
