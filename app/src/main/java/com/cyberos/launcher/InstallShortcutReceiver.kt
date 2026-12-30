package com.cyberos.launcher

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.os.Build
import android.widget.Toast
import com.cyberos.launcher.core.shortcuts.PinnedShortcutHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Handles legacy com.android.launcher.action.INSTALL_SHORTCUT broadcasts sent by older browsers
 * and apps, persisting web shortcuts safely into CYBER OS Room storage.
 */
class InstallShortcutReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_INSTALL_SHORTCUT) return

        val label = intent.getStringExtra(Intent.EXTRA_SHORTCUT_NAME)?.takeIf { it.isNotBlank() }
            ?: "Web Shortcut"
        @Suppress("DEPRECATION")
        val launchIntent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(Intent.EXTRA_SHORTCUT_INTENT, Intent::class.java)
        } else {
            intent.getParcelableExtra(Intent.EXTRA_SHORTCUT_INTENT)
        } ?: return

        @Suppress("DEPRECATION")
        val iconBitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(Intent.EXTRA_SHORTCUT_ICON, Bitmap::class.java)
        } else {
            intent.getParcelableExtra(Intent.EXTRA_SHORTCUT_ICON)
        }

        val intentUri = launchIntent.toUri(Intent.URI_INTENT_SCHEME)
        val pkg = launchIntent.`package` ?: launchIntent.component?.packageName ?: "com.android.chrome"
        val scId = "legacy_${label.hashCode()}_${intentUri.hashCode()}"

        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            runCatching {
                PinnedShortcutHelper.saveAndPlaceShortcut(
                    context = context.applicationContext,
                    shortcutId = scId,
                    packageName = pkg,
                    label = label,
                    intentUri = intentUri,
                    iconDrawable = null,
                    iconBitmap = iconBitmap,
                    isSystemShortcut = false
                )
            }
            pending.finish()
        }
        Toast.makeText(context, "Shortcut \"$label\" saved to CYBER OS Home", Toast.LENGTH_SHORT).show()
    }

    companion object {
        const val ACTION_INSTALL_SHORTCUT = "com.android.launcher.action.INSTALL_SHORTCUT"
    }
}
