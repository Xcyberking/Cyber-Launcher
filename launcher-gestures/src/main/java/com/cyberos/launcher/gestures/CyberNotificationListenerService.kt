package com.cyberos.launcher.gestures

import android.app.Notification
import android.content.ComponentName
import android.content.Context
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.cyberos.launcher.core.model.ActiveNotificationItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class CyberNotificationListenerService : NotificationListenerService() {

    override fun onListenerConnected() {
        super.onListenerConnected()
        instance = this
        refreshActiveNotifications()
    }

    override fun onListenerDisconnected() {
        if (instance === this) instance = null
        super.onListenerDisconnected()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        refreshActiveNotifications()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        refreshActiveNotifications()
    }

    fun refreshActiveNotifications() {
        val raw = runCatching { activeNotifications.orEmpty() }.getOrDefault(emptyArray())
        val pm = packageManager
        val list = mutableListOf<ActiveNotificationItem>()
        val counts = mutableMapOf<String, Int>()

        for (sbn in raw) {
            val n = sbn.notification ?: continue
            // Skip group summaries so badge counts are accurate
            if ((n.flags and Notification.FLAG_GROUP_SUMMARY) != 0) continue
            val pkg = sbn.packageName ?: continue
            if (pkg == packageName) continue

            val extras = n.extras
            val title = extras?.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
            val text = extras?.getCharSequence(Notification.EXTRA_TEXT)?.toString()
                ?: extras?.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString().orEmpty()
            val appName = runCatching {
                val ai = pm.getApplicationInfo(pkg, 0)
                pm.getApplicationLabel(ai).toString()
            }.getOrDefault(pkg)

            counts[pkg] = (counts[pkg] ?: 0) + 1
            if (title.isNotBlank() || text.isNotBlank()) {
                list.add(
                    ActiveNotificationItem(
                        key = sbn.key,
                        packageName = pkg,
                        appName = appName,
                        title = title.ifBlank { appName },
                        text = text,
                        postTime = sbn.postTime
                    )
                )
            }
        }

        _notifications.value = list.sortedByDescending { it.postTime }
        _badgeCounts.value = counts
    }

    fun dismissNotification(key: String) {
        runCatching { cancelNotification(key) }
    }

    fun dismissAllNotifications() {
        runCatching { cancelAllNotifications() }
    }

    companion object {
        @Volatile
        private var instance: CyberNotificationListenerService? = null

        private val _notifications = MutableStateFlow<List<ActiveNotificationItem>>(emptyList())
        val notifications: StateFlow<List<ActiveNotificationItem>> = _notifications.asStateFlow()

        private val _badgeCounts = MutableStateFlow<Map<String, Int>>(emptyMap())
        val badgeCounts: StateFlow<Map<String, Int>> = _badgeCounts.asStateFlow()

        fun getInstance(): CyberNotificationListenerService? = instance

        fun isEnabled(context: Context): Boolean {
            val cn = ComponentName(context, CyberNotificationListenerService::class.java)
            val flat = Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners").orEmpty()
            return flat.contains(cn.flattenToString()) || flat.contains(CyberNotificationListenerService::class.java.name)
        }
    }
}
