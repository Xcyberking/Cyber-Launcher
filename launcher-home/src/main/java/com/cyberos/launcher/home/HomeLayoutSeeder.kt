package com.cyberos.launcher.home

import android.content.Context
import com.cyberos.launcher.core.db.CyberLauncherDatabase
import com.cyberos.launcher.core.db.HomeItemEntity
import com.cyberos.launcher.core.model.AppInfo
import com.cyberos.launcher.core.model.BuiltInWidgetType
import com.cyberos.launcher.core.model.HomeItemType
import com.cyberos.launcher.core.model.WidgetStyleConfig
import com.cyberos.launcher.core.prefs.LauncherPreferencesRepository
import com.cyberos.launcher.widgets.WidgetStyleParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object HomeLayoutSeeder {

    suspend fun seedIfNeeded(
        context: Context,
        apps: List<AppInfo>,
        database: CyberLauncherDatabase = CyberLauncherDatabase.getInstance(context),
        prefs: LauncherPreferencesRepository = LauncherPreferencesRepository.getInstance(context)
    ) = withContext(Dispatchers.IO) {
        val settings = prefs.getSettings()
        val existing = database.homeItemDao().getAll()
        if (settings.initialLayoutSeeded || existing.isNotEmpty()) return@withContext
        if (apps.isEmpty()) return@withContext

        val items = mutableListOf<HomeItemEntity>()
        val cols = settings.gridColumns.coerceIn(3, 6)

        // Page 0: Signature Cyber OS Digital Clock + Quick Shortcuts + primary apps
        items.add(
            HomeItemEntity(
                page = 0,
                cellX = 0,
                cellY = 0,
                spanX = cols.coerceAtMost(4),
                spanY = 2,
                itemType = HomeItemType.BUILTIN_WIDGET.name,
                builtInWidgetType = BuiltInWidgetType.DIGITAL_CLOCK.name,
                widgetStyleJson = WidgetStyleParser.encode(
                    WidgetStyleConfig(
                        backgroundHex = "#101622",
                        accentHex = settings.accentHex,
                        textHex = "#FFFFFF",
                        alpha = 0.72f,
                        cornerRadiusDp = 26f
                    )
                )
            )
        )
        items.add(
            HomeItemEntity(
                page = 0,
                cellX = 0,
                cellY = 2,
                spanX = cols.coerceAtMost(4),
                spanY = 1,
                itemType = HomeItemType.BUILTIN_WIDGET.name,
                builtInWidgetType = BuiltInWidgetType.SEARCH.name,
                widgetStyleJson = WidgetStyleParser.encode(
                    WidgetStyleConfig(
                        backgroundHex = "#111827",
                        accentHex = settings.accentHex,
                        textHex = "#E2E8F0",
                        alpha = 0.80f,
                        cornerRadiusDp = 22f,
                        paddingDp = 12f
                    )
                )
            )
        )

        // Pick dock candidates from installed apps
        val dockPreferredKeywords = listOf("dialer", "phone", "message", "sms", "mms", "chrome", "browser", "camera")
        val dockApps = mutableListOf<AppInfo>()
        for (kw in dockPreferredKeywords) {
            if (dockApps.size >= settings.dockColumns) break
            val match = apps.firstOrNull { app ->
                app !in dockApps &&
                    (app.packageName.lowercase().contains(kw) || app.label.lowercase().contains(kw))
            }
            if (match != null) dockApps.add(match)
        }
        for (app in apps) {
            if (dockApps.size >= settings.dockColumns) break
            if (app !in dockApps) dockApps.add(app)
        }
        dockApps.forEachIndexed { idx, app ->
            items.add(
                HomeItemEntity(
                    page = 0,
                    cellX = idx,
                    cellY = 0,
                    spanX = 1,
                    spanY = 1,
                    isInDock = true,
                    itemType = HomeItemType.APP.name,
                    packageName = app.packageName,
                    activityName = app.activityName
                )
            )
        }

        // Fill remaining rows on Page 0 with non-dock apps
        val remainingApps = apps.filter { it !in dockApps }
        var idx = 0
        for (row in 3 until settings.gridRows) {
            for (col in 0 until cols) {
                if (idx >= remainingApps.size) break
                val app = remainingApps[idx++]
                items.add(
                    HomeItemEntity(
                        page = 0,
                        cellX = col,
                        cellY = row,
                        spanX = 1,
                        spanY = 1,
                        itemType = HomeItemType.APP.name,
                        packageName = app.packageName,
                        activityName = app.activityName
                    )
                )
            }
        }

        // Page 1: Dashboard widgets + more apps
        items.add(
            HomeItemEntity(
                page = 1,
                cellX = 0,
                cellY = 0,
                spanX = cols.coerceAtMost(4),
                spanY = 2,
                itemType = HomeItemType.BUILTIN_WIDGET.name,
                builtInWidgetType = BuiltInWidgetType.RAM_STORAGE.name,
                widgetStyleJson = WidgetStyleParser.encode(
                    WidgetStyleConfig(accentHex = settings.accentHex, alpha = 0.85f)
                )
            )
        )
        items.add(
            HomeItemEntity(
                page = 1,
                cellX = 0,
                cellY = 2,
                spanX = 2,
                spanY = 2,
                itemType = HomeItemType.BUILTIN_WIDGET.name,
                builtInWidgetType = BuiltInWidgetType.BATTERY.name,
                widgetStyleJson = WidgetStyleParser.encode(
                    WidgetStyleConfig(accentHex = settings.accentHex, alpha = 0.85f)
                )
            )
        )
        if (cols >= 4) {
            items.add(
                HomeItemEntity(
                    page = 1,
                    cellX = 2,
                    cellY = 2,
                    spanX = 2,
                    spanY = 2,
                    itemType = HomeItemType.BUILTIN_WIDGET.name,
                    builtInWidgetType = BuiltInWidgetType.ANALOG_CLOCK.name,
                    widgetStyleJson = WidgetStyleParser.encode(
                        WidgetStyleConfig(accentHex = settings.accentHex, alpha = 0.85f)
                    )
                )
            )
        }
        items.add(
            HomeItemEntity(
                page = 1,
                cellX = 0,
                cellY = 4,
                spanX = cols.coerceAtMost(4),
                spanY = 1,
                itemType = HomeItemType.BUILTIN_WIDGET.name,
                builtInWidgetType = BuiltInWidgetType.QUICK_SHORTCUTS.name,
                widgetStyleJson = WidgetStyleParser.encode(
                    WidgetStyleConfig(accentHex = settings.accentHex, alpha = 0.85f, paddingDp = 8f)
                )
            )
        )

        database.homeItemDao().insertAll(items)
        prefs.updateSettings { it.copy(initialLayoutSeeded = true) }
    }
}
