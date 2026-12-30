package com.cyberos.launcher

import android.app.Activity
import android.content.pm.LauncherApps
import android.os.Bundle
import android.widget.Toast
import com.cyberos.launcher.core.shortcuts.PinnedShortcutHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Handles Android O+ ACTION_CONFIRM_PIN_SHORTCUT requests from Chrome ("Add to Home screen"),
 * PWAs, and any other apps — permanently persisting the shortcut inside Room so it never vanishes!
 */
class PinShortcutActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val launcherApps = getSystemService(LauncherApps::class.java)
        val pinRequest = runCatching { launcherApps?.getPinItemRequest(intent) }.getOrNull()

        if (pinRequest == null || !pinRequest.isValid) {
            finish()
            return
        }

        if (pinRequest.requestType == LauncherApps.PinItemRequest.REQUEST_TYPE_SHORTCUT) {
            val shortcutInfo = pinRequest.shortcutInfo
            if (shortcutInfo != null) {
                val accepted = runCatching { pinRequest.accept() }.getOrDefault(false)
                if (accepted) {
                    CoroutineScope(Dispatchers.IO).launch {
                        PinnedShortcutHelper.saveFromSystemShortcut(applicationContext, shortcutInfo)
                    }
                    Toast.makeText(
                        this,
                        "\"${shortcutInfo.shortLabel}\" pinned to CYBER OS Home",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        } else {
            Toast.makeText(
                this,
                "To add this widget, long-press empty space on Home → Widgets",
                Toast.LENGTH_LONG
            ).show()
        }
        finish()
    }
}
