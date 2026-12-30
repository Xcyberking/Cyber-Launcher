package com.cyberos.launcher.widgets.standalone

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.widget.RemoteViews
import com.cyberos.launcher.R
import com.cyberos.launcher.SettingsActivity
import java.util.Calendar

class CyberNeonClockWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val openIntent = PendingIntent.getActivity(
            context, 0,
            Intent(context, SettingsActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        ids.forEach { id ->
            val views = RemoteViews(context.packageName, R.layout.widget_neon_clock).apply {
                setOnClickPendingIntent(R.id.widget_root, openIntent)
            }
            manager.updateAppWidget(id, views)
        }
    }
}

class CyberBatteryWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val battery = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = battery?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = battery?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val pct = if (level >= 0 && scale > 0) (level * 100 / scale) else 0
        val status = battery?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL

        val openIntent = PendingIntent.getActivity(
            context, 1,
            Intent(context, SettingsActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        ids.forEach { id ->
            val views = RemoteViews(context.packageName, R.layout.widget_battery_pill).apply {
                setTextViewText(R.id.battery_percent, "${pct.toString().padStart(3, '0')}%")
                setTextViewText(R.id.battery_state, if (charging) "CHARGING" else "POWER")
                setProgressBar(R.id.battery_progress, 100, pct, false)
                setOnClickPendingIntent(R.id.widget_root, openIntent)
            }
            manager.updateAppWidget(id, views)
        }
    }
}

class CyberTimeLeftWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val cal = Calendar.getInstance()
        val secsLeft = (86_400 - (cal.get(Calendar.HOUR_OF_DAY) * 3600 + cal.get(Calendar.MINUTE) * 60 + cal.get(Calendar.SECOND))).coerceAtLeast(0)
        val hh = (secsLeft / 3600).toString().padStart(2, '0')
        val mm = ((secsLeft % 3600) / 60).toString().padStart(2, '0')

        val openIntent = PendingIntent.getActivity(
            context, 2,
            Intent(context, SettingsActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        ids.forEach { id ->
            val views = RemoteViews(context.packageName, R.layout.widget_time_left).apply {
                setTextViewText(R.id.time_left_hh, hh)
                setTextViewText(R.id.time_left_mm, mm)
                setOnClickPendingIntent(R.id.widget_root, openIntent)
            }
            manager.updateAppWidget(id, views)
        }
    }
}
