package com.cyberos.launcher.core.shortcuts

import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import android.content.pm.ShortcutInfo
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.os.Process
import android.widget.Toast
import com.cyberos.launcher.core.db.CyberLauncherDatabase
import com.cyberos.launcher.core.db.HomeItemEntity
import com.cyberos.launcher.core.db.PinnedShortcutEntity
import com.cyberos.launcher.core.model.HomeItemType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

object PinnedShortcutHelper {

    private const val SHORTCUT_ICONS_DIR = "pinned_shortcuts"

    suspend fun saveAndPlaceShortcut(
        context: Context,
        shortcutId: String,
        packageName: String,
        label: String,
        intentUri: String,
        iconDrawable: Drawable?,
        iconBitmap: Bitmap?,
        isSystemShortcut: Boolean,
        page: Int = 0
    ): Long = withContext(Dispatchers.IO) {
        val db = CyberLauncherDatabase.getInstance(context)
        val iconPath = saveIconToDisk(context, "$packageName-$shortcutId", iconBitmap ?: iconDrawable?.let(::drawableToBitmap))
        val existing = db.pinnedShortcutDao().findByShortcutKey(packageName, shortcutId)
        val savedId = if (existing != null) {
            db.pinnedShortcutDao().insert(
                existing.copy(
                    label = label.ifBlank { existing.label },
                    intentUri = intentUri.ifBlank { existing.intentUri },
                    iconPath = iconPath.ifBlank { existing.iconPath },
                    isSystemShortcut = isSystemShortcut
                )
            )
            existing.id
        } else {
            db.pinnedShortcutDao().insert(
                PinnedShortcutEntity(
                    shortcutId = shortcutId,
                    packageName = packageName,
                    label = label.ifBlank { "Shortcut" },
                    intentUri = intentUri,
                    iconPath = iconPath,
                    isSystemShortcut = isSystemShortcut
                )
            )
        }

        val items = db.homeItemDao().getAll()
        val alreadyPlaced = items.any { it.itemType == HomeItemType.SHORTCUT.name && it.pinnedShortcutId == savedId }
        if (!alreadyPlaced) {
            // Find an open cell or fall back cleanly on bottom row
            val targetPage = page
            val occupied = items.filter { !it.isInDock && it.page == targetPage }
                .map { it.cellX to it.cellY }
                .toSet()
            var placedX = 0
            var placedY = 4
            outer@ for (y in 0..5) {
                for (x in 0..3) {
                    if ((x to y) !in occupied) {
                        placedX = x
                        placedY = y
                        break@outer
                    }
                }
            }
            db.homeItemDao().insert(
                HomeItemEntity(
                    page = targetPage,
                    cellX = placedX,
                    cellY = placedY,
                    spanX = 1,
                    spanY = 1,
                    itemType = HomeItemType.SHORTCUT.name,
                    packageName = packageName,
                    pinnedShortcutId = savedId
                )
            )
        }
        savedId
    }

    suspend fun saveFromSystemShortcut(context: Context, shortcutInfo: ShortcutInfo): Long {
        val la = context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as? LauncherApps
        val drawable = runCatching {
            la?.getShortcutIconDrawable(shortcutInfo, context.resources.displayMetrics.densityDpi)
        }.getOrNull()
        val fallbackIntentUri = shortcutInfo.intent?.toUri(Intent.URI_INTENT_SCHEME).orEmpty()
        return saveAndPlaceShortcut(
            context = context,
            shortcutId = shortcutInfo.id,
            packageName = shortcutInfo.`package`,
            label = shortcutInfo.shortLabel?.toString()
                ?: shortcutInfo.longLabel?.toString()
                ?: "Shortcut",
            intentUri = fallbackIntentUri,
            iconDrawable = drawable,
            iconBitmap = null,
            isSystemShortcut = true
        )
    }

    fun launchShortcut(context: Context, shortcut: PinnedShortcutEntity): Boolean {
        if (shortcut.isSystemShortcut) {
            val la = context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as? LauncherApps
            val started = runCatching {
                la?.startShortcut(shortcut.packageName, shortcut.shortcutId, null, null, Process.myUserHandle())
                true
            }.getOrDefault(false)
            if (started) return true
        }
        if (shortcut.intentUri.isNotBlank()) {
            val launched = runCatching {
                val intent = Intent.parseUri(shortcut.intentUri, Intent.URI_INTENT_SCHEME).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
                true
            }.getOrDefault(false)
            if (launched) return true
        }
        return runCatching {
            val fallback = context.packageManager.getLaunchIntentForPackage(shortcut.packageName)
            if (fallback != null) {
                fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(fallback)
                true
            } else false
        }.getOrElse {
            Toast.makeText(context, "Unable to open shortcut", Toast.LENGTH_SHORT).show()
            false
        }
    }

    private fun saveIconToDisk(context: Context, rawKey: String, bitmap: Bitmap?): String {
        if (bitmap == null) return ""
        return runCatching {
            val dir = File(context.filesDir, SHORTCUT_ICONS_DIR).apply { mkdirs() }
            val safe = rawKey.replace(Regex("[^a-zA-Z0-9._-]"), "_").take(80)
            val file = File(dir, "$safe.png")
            val scaled = Bitmap.createScaledBitmap(bitmap, 192, 192, true)
            file.outputStream().use { scaled.compress(Bitmap.CompressFormat.PNG, 95, it) }
            file.absolutePath
        }.getOrDefault("")
    }

    private fun drawableToBitmap(drawable: Drawable): Bitmap {
        if (drawable is BitmapDrawable && drawable.bitmap != null) return drawable.bitmap
        val w = drawable.intrinsicWidth.takeIf { it > 0 } ?: 144
        val h = drawable.intrinsicHeight.takeIf { it > 0 } ?: 144
        val bmp = Bitmap.createBitmap(w.coerceAtMost(256), h.coerceAtMost(256), Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bmp
    }
}
