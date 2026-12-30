package com.cyberos.launcher.gestures

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.provider.Settings
import android.view.accessibility.AccessibilityEvent
import com.cyberos.launcher.core.model.GestureAction
import com.cyberos.launcher.core.system.SystemActionsHelper

class CyberAccessibilityService : AccessibilityService() {

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Intentionally empty: service is only used for user-initiated global gesture actions.
    }

    override fun onInterrupt() {
        // No continuous streams to interrupt.
    }

    override fun onDestroy() {
        if (instance === this) instance = null
        super.onDestroy()
    }

    fun lockScreen(): Boolean = performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN)

    fun expandNotifications(): Boolean = performGlobalAction(GLOBAL_ACTION_NOTIFICATIONS)

    fun openPowerMenu(): Boolean = performGlobalAction(GLOBAL_ACTION_POWER_DIALOG)

    fun openRecents(): Boolean = performGlobalAction(GLOBAL_ACTION_RECENTS)

    companion object {
        @Volatile
        private var instance: CyberAccessibilityService? = null

        fun getInstance(): CyberAccessibilityService? = instance

        fun isEnabled(context: Context): Boolean {
            if (instance != null) return true
            val enabledServices = Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
            ).orEmpty()
            return enabledServices.contains("${context.packageName}/${CyberAccessibilityService::class.java.name}")
        }
    }
}

object GestureActionDispatcher {

    fun dispatch(
        context: Context,
        action: GestureAction,
        onOpenAppDrawer: () -> Unit = {},
        onOpenControlCenter: () -> Unit = {},
        onOpenEditMode: () -> Unit = {},
        onOpenSearch: () -> Unit = {},
        onOpenSettings: () -> Unit = {},
        onOpenWallpapers: () -> Unit = {},
        onOpenWidgets: () -> Unit = {}
    ) {
        when (action) {
            GestureAction.NONE -> Unit
            GestureAction.OPEN_APP_DRAWER -> onOpenAppDrawer()
            GestureAction.OPEN_CONTROL_CENTER -> onOpenControlCenter()
            GestureAction.OPEN_EDIT_MODE -> onOpenEditMode()
            GestureAction.OPEN_SEARCH -> onOpenSearch()
            GestureAction.OPEN_SETTINGS -> onOpenSettings()
            GestureAction.OPEN_WALLPAPERS -> onOpenWallpapers()
            GestureAction.OPEN_WIDGETS -> onOpenWidgets()
            GestureAction.OPEN_CAMERA -> SystemActionsHelper.openCamera(context)
            GestureAction.OPEN_NOTIFICATIONS -> {
                val service = CyberAccessibilityService.getInstance()
                if (service == null || !service.expandNotifications()) {
                    // Fallback: expand via Control Center or inform user
                    onOpenControlCenter()
                }
            }
            GestureAction.LOCK_SCREEN -> {
                val service = CyberAccessibilityService.getInstance()
                if (service == null || !service.lockScreen()) {
                    SystemActionsHelper.showPrivilegedActionNotice(context, "Double-tap lock screen")
                }
            }
            GestureAction.OPEN_POWER_MENU -> {
                val service = CyberAccessibilityService.getInstance()
                if (service == null || !service.openPowerMenu()) {
                    SystemActionsHelper.showPrivilegedActionNotice(context, "Power menu shortcut")
                }
            }
        }
    }
}
