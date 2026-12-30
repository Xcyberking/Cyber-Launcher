package com.cyberos.launcher.wallpapers

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

data class OnlineWallpaperItem(
    val id: String,
    val title: String,
    val category: String,
    val thumbUrl: String,
    val fullUrl: String
)

/**
 * Curated high-resolution royalty-free Unsplash wallpapers (no API key required).
 * Downloads are cached locally under filesDir/wallpapers/ for offline reuse.
 */
object OnlineWallpaperCatalog {
    val categories = listOf("All", "Space", "AMOLED", "Abstract", "Nature", "Neon", "Minimal")

    val items: List<OnlineWallpaperItem> = listOf(
        OnlineWallpaperItem(
            "online_galaxy_1", "Deep Nebula", "Space",
            "https://images.unsplash.com/photo-1462331940025-496dfbfc7564?w=480&q=70",
            "https://images.unsplash.com/photo-1462331940025-496dfbfc7564?w=1440&q=85"
        ),
        OnlineWallpaperItem(
            "online_stars_2", "Milky Way Night", "Space",
            "https://images.unsplash.com/photo-1419242902214-272b3f66ee7a?w=480&q=70",
            "https://images.unsplash.com/photo-1419242902214-272b3f66ee7a?w=1440&q=85"
        ),
        OnlineWallpaperItem(
            "online_moon_3", "Lunar Horizon", "Space",
            "https://images.unsplash.com/photo-1532693322450-2cb5c511067d?w=480&q=70",
            "https://images.unsplash.com/photo-1532693322450-2cb5c511067d?w=1440&q=85"
        ),
        OnlineWallpaperItem(
            "online_neon_1", "Cyberpunk Rain", "Neon",
            "https://images.unsplash.com/photo-1519608487953-e999c86e7455?w=480&q=70",
            "https://images.unsplash.com/photo-1519608487953-e999c86e7455?w=1440&q=85"
        ),
        OnlineWallpaperItem(
            "online_neon_2", "Prism Geometry", "Neon",
            "https://images.unsplash.com/photo-1550684376-efcbd6e3f031?w=480&q=70",
            "https://images.unsplash.com/photo-1550684376-efcbd6e3f031?w=1440&q=85"
        ),
        OnlineWallpaperItem(
            "online_amoled_1", "Dark Liquid Silk", "AMOLED",
            "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=480&q=70",
            "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=1440&q=85"
        ),
        OnlineWallpaperItem(
            "online_amoled_2", "Obsidian Waves", "AMOLED",
            "https://images.unsplash.com/photo-1579546929518-9e396f3cc809?w=480&q=70",
            "https://images.unsplash.com/photo-1579546929518-9e396f3cc809?w=1440&q=85"
        ),
        OnlineWallpaperItem(
            "online_abs_1", "Electric Fluid", "Abstract",
            "https://images.unsplash.com/photo-1604076913837-52ab5629fba9?w=480&q=70",
            "https://images.unsplash.com/photo-1604076913837-52ab5629fba9?w=1440&q=85"
        ),
        OnlineWallpaperItem(
            "online_abs_2", "Blue Glass Arc", "Abstract",
            "https://images.unsplash.com/photo-1557682250-33bd709cbe85?w=480&q=70",
            "https://images.unsplash.com/photo-1557682250-33bd709cbe85?w=1440&q=85"
        ),
        OnlineWallpaperItem(
            "online_nat_1", "Misty Peaks", "Nature",
            "https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?w=480&q=70",
            "https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?w=1440&q=85"
        ),
        OnlineWallpaperItem(
            "online_nat_2", "Emerald Forest", "Nature",
            "https://images.unsplash.com/photo-1448375240586-882707db888b?w=480&q=70",
            "https://images.unsplash.com/photo-1448375240586-882707db888b?w=1440&q=85"
        ),
        OnlineWallpaperItem(
            "online_min_1", "Minimal Architecture", "Minimal",
            "https://images.unsplash.com/photo-1486406146926-c627a92ad1ab?w=480&q=70",
            "https://images.unsplash.com/photo-1486406146926-c627a92ad1ab?w=1440&q=85"
        )
    )

    suspend fun loadBitmap(url: String, cacheFile: File? = null): Bitmap? = withContext(Dispatchers.IO) {
        if (cacheFile != null && cacheFile.exists() && cacheFile.length() > 1000L) {
            return@withContext runCatching { BitmapFactory.decodeFile(cacheFile.absolutePath) }.getOrNull()
        }
        runCatching {
            val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                connectTimeout = 10_000
                readTimeout = 15_000
                instanceFollowRedirects = true
            }
            try {
                val bytes = conn.inputStream.readBytes()
                if (cacheFile != null) {
                    cacheFile.parentFile?.mkdirs()
                    cacheFile.writeBytes(bytes)
                }
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            } finally {
                conn.disconnect()
            }
        }.getOrNull()
    }
}
