package com.cyberos.launcher.core.system

import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.MediaStore
import android.provider.Settings
import android.widget.Toast

object SystemActionsHelper {

    fun openWifiSettings(context: Context) {
        val intent = Intent(Settings.Panel.ACTION_INTERNET_CONNECTIVITY)
        if (!tryStart(context, intent)) {
            tryStart(context, Intent(Settings.ACTION_WIFI_SETTINGS))
        }
    }

    fun openBluetoothSettings(context: Context) {
        tryStart(context, Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
    }

    fun openAirplaneSettings(context: Context) {
        tryStart(context, Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS))
    }

    fun openDisplaySettings(context: Context) {
        tryStart(context, Intent(Settings.ACTION_DISPLAY_SETTINGS))
    }

    fun openSoundSettings(context: Context) {
        tryStart(context, Intent(Settings.ACTION_SOUND_SETTINGS))
    }

    fun openVolumePanel(context: Context) {
        if (!tryStart(context, Intent(Settings.Panel.ACTION_VOLUME))) {
            openSoundSettings(context)
        }
    }

    fun openBatterySettings(context: Context) {
        if (!tryStart(context, Intent(Intent.ACTION_POWER_USAGE_SUMMARY))) {
            tryStart(context, Intent(Settings.ACTION_SETTINGS))
        }
    }

    fun openStorageSettings(context: Context) {
        if (!tryStart(context, Intent(Settings.ACTION_INTERNAL_STORAGE_SETTINGS))) {
            tryStart(context, Intent(Settings.ACTION_SETTINGS))
        }
    }

    fun openDeviceInfo(context: Context) {
        tryStart(context, Intent(Settings.ACTION_DEVICE_INFO_SETTINGS))
    }

    fun openAppSettings(context: Context) {
        tryStart(context, Intent(Settings.ACTION_APPLICATION_SETTINGS))
    }

    fun openSystemSettings(context: Context) {
        tryStart(context, Intent(Settings.ACTION_SETTINGS))
    }

    fun openSecuritySettings(context: Context) {
        tryStart(context, Intent(Settings.ACTION_SECURITY_SETTINGS))
    }

    fun openNotificationSettings(context: Context) {
        tryStart(context, Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
    }

    fun openAccessibilitySettings(context: Context) {
        tryStart(context, Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
    }

    fun openDateSettings(context: Context) {
        tryStart(context, Intent(Settings.ACTION_DATE_SETTINGS))
    }

    fun openDefaultHomeChooser(context: Context) {
        val roleManager = context.getSystemService(RoleManager::class.java)
        if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_HOME)) {
            if (tryStart(context, Intent(Settings.ACTION_HOME_SETTINGS))) return
        }
        if (!tryStart(context, Intent(Settings.ACTION_HOME_SETTINGS))) {
            tryStart(context, Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS))
        }
    }

    fun openCamera(context: Context) {
        tryStart(context, Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA))
    }

    fun openDialer(context: Context) {
        tryStart(context, Intent(Intent.ACTION_DIAL))
    }

    fun openWebSearch(context: Context, query: String) {
        val intent = Intent(Intent.ACTION_WEB_SEARCH).apply {
            putExtra("query", query)
        }
        if (!tryStart(context, intent)) {
            val uri = android.net.Uri.parse("https://www.google.com/search?q=${android.net.Uri.encode(query)}")
            tryStart(context, Intent(Intent.ACTION_VIEW, uri))
        }
    }

    fun openLiveWallpaperPicker(context: Context) {
        if (!tryStart(context, Intent(android.app.WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER))) {
            Toast.makeText(context, "Live wallpaper picker is unavailable on this device", Toast.LENGTH_SHORT).show()
        }
    }

    fun openLockScreenDisplaySettings(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            if (tryStart(context, Intent("android.settings.LOCKSCREEN_SETTINGS"))) return
        }
        openDisplaySettings(context)
    }

    fun showPrivilegedActionNotice(context: Context, actionName: String) {
        Toast.makeText(
            context,
            "$actionName requires Accessibility Service or manufacturer system privileges on Android ${Build.VERSION.RELEASE}",
            Toast.LENGTH_LONG
        ).show()
    }

    private fun tryStart(context: Context, intent: Intent): Boolean {
        return runCatching {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }
}
