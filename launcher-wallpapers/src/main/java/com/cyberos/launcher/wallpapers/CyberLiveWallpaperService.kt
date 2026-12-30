package com.cyberos.launcher.wallpapers

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.os.Handler
import android.os.Looper
import android.service.wallpaper.WallpaperService
import android.view.SurfaceHolder
import kotlin.math.cos
import kotlin.math.sin

class CyberLiveWallpaperService : WallpaperService() {

    override fun onCreateEngine(): Engine = CyberWallpaperEngine()

    private inner class CyberWallpaperEngine : Engine() {
        private val handler = Handler(Looper.getMainLooper())
        private val frameDelayMs = 33L // ~30fps battery-friendly animation
        private var visible = false
        private var phase = 0f

        private val drawRunnable = object : Runnable {
            override fun run() {
                drawFrame()
                if (visible) {
                    handler.postDelayed(this, frameDelayMs)
                }
            }
        }

        override fun onVisibilityChanged(visible: Boolean) {
            this.visible = visible
            if (visible) {
                handler.post(drawRunnable)
            } else {
                handler.removeCallbacks(drawRunnable)
            }
        }

        override fun onSurfaceDestroyed(holder: SurfaceHolder) {
            visible = false
            handler.removeCallbacks(drawRunnable)
            super.onSurfaceDestroyed(holder)
        }

        override fun onDestroy() {
            visible = false
            handler.removeCallbacks(drawRunnable)
            super.onDestroy()
        }

        private fun drawFrame() {
            val holder = surfaceHolder
            var canvas: Canvas? = null
            try {
                canvas = holder.lockCanvas()
                if (canvas != null) {
                    phase += 0.018f
                    renderScene(canvas)
                }
            } catch (_: Throwable) {
                // Guard against surface transitions
            } finally {
                if (canvas != null) {
                    runCatching { holder.unlockCanvasAndPost(canvas) }
                }
            }
        }

        private fun renderScene(canvas: Canvas) {
            val w = canvas.width.toFloat()
            val h = canvas.height.toFloat()

            // Deep AMOLED base gradient
            val bgPaint = Paint().apply {
                shader = LinearGradient(
                    0f, 0f, w, h,
                    Color.parseColor("#000000"),
                    Color.parseColor("#07152E"),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(0f, 0f, w, h, bgPaint)

            // Animated cyber blue ambient orbs
            val ox1 = w * (0.35f + 0.2f * cos(phase))
            val oy1 = h * (0.30f + 0.1f * sin(phase * 0.8f))
            val orb1 = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    ox1, oy1, w * 0.72f,
                    Color.argb(135, 37, 99, 235),
                    Color.TRANSPARENT,
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(0f, 0f, w, h, orb1)

            val ox2 = w * (0.72f + 0.18f * sin(phase * 0.7f))
            val oy2 = h * (0.68f + 0.12f * cos(phase * 0.6f))
            val orb2 = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    ox2, oy2, w * 0.60f,
                    Color.argb(100, 96, 165, 250),
                    Color.TRANSPARENT,
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(0f, 0f, w, h, orb2)

            // Minimal dot-matrix grid shimmer
            val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
            val step = 72f
            var y = step
            while (y < h) {
                var x = step
                while (x < w) {
                    val pulse = (sin(phase + x * 0.005f + y * 0.003f) + 1f) * 0.5f
                    dotPaint.alpha = (18 + pulse * 44).toInt()
                    canvas.drawCircle(x, y, 2f + pulse * 1.5f, dotPaint)
                    x += step
                }
                y += step
            }
        }
    }
}
