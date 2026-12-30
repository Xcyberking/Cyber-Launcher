package com.cyberos.launcher.settings

import android.content.Context
import com.cyberos.launcher.backup.BackupManager
import com.cyberos.launcher.core.apps.AppRepository
import com.cyberos.launcher.core.db.CyberLauncherDatabase
import com.cyberos.launcher.core.db.HomeItemEntity
import com.cyberos.launcher.core.model.BuiltInWidgetType
import com.cyberos.launcher.core.model.HomeItemType
import com.cyberos.launcher.core.model.ThemeLayoutTemplate
import com.cyberos.launcher.core.model.WidgetStyleConfig
import com.cyberos.launcher.core.prefs.LauncherPreferencesRepository
import com.cyberos.launcher.themes.CompleteThemeSpec
import com.cyberos.launcher.themes.ThemeRepository
import com.cyberos.launcher.wallpapers.WallpaperCatalog100
import com.cyberos.launcher.wallpapers.WallpaperRepository
import com.cyberos.launcher.wallpapers.WallpaperTarget
import com.cyberos.launcher.widgets.WidgetStyleParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Real atomic Theme Application Engine.
 *
 * When a user taps APPLY THEME, this engine executes the full coordinated pipeline:
 * 1. Captures a reversible JSON snapshot for instant Reset Theme rollback
 * 2. Persists theme config
 * 3. Applies coordinated HD wallpaper (Home & Lock)
 * 4. Applies icon pack, shape, font, dock, folder, search bar, badge & widget design rules
 * 5. Arranges the actual home screen layout template (while preserving pinned Chrome shortcuts
 *    and third-party Android AppWidgets!)
 */
object ThemeApplicationEngine {

    private const val SNAPSHOT_FILE = "reset_theme_snapshot.json"

    fun hasSnapshot(context: Context): Boolean {
        return File(context.filesDir, SNAPSHOT_FILE).let { it.exists() && it.length() > 10 }
    }

    suspend fun applyCompleteTheme(
        context: Context,
        spec: CompleteThemeSpec,
        database: CyberLauncherDatabase,
        prefs: LauncherPreferencesRepository,
        appRepository: AppRepository,
        rearrangeHomeLayout: Boolean = true,
        applyWallpaper: Boolean = true
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val backupManager = BackupManager(context, database, prefs)
            // 1. Save reversible snapshot before transforming
            val snapshotJson = backupManager.exportToJson()
            File(context.filesDir, SNAPSHOT_FILE).writeText(snapshotJson)

            // 2. Persist theme config
            ThemeRepository(database).saveCustomTheme(spec.config)

            // 3. Apply coordinated wallpaper
            if (applyWallpaper) {
                val wpRepo = WallpaperRepository(context, database)
                val preset = WallpaperCatalog100.findById(spec.wallpaperId)
                wpRepo.applyPreset(preset, WallpaperTarget.BOTH)
            }

            // 4. Atomically update ALL launcher appearance tokens
            prefs.updateSettings { s ->
                s.copy(
                    activeThemeId = spec.id,
                    themeMode = spec.config.mode,
                    accentHex = spec.config.primaryHex,
                    builtInIconPack = spec.iconPack,
                    iconPackPackage = "",
                    iconShape = spec.iconShape,
                    fontPreset = spec.fontPreset,
                    widgetFontPreset = spec.fontPreset,
                    lockClockStyle = spec.clockStyle,
                    lockClockColorHex = spec.widgetTextHex,
                    dockStyle = spec.dockStyle,
                    folderStyle = spec.folderStyle,
                    widgetDesignStyle = spec.widgetDesignStyle,
                    searchBarStyle = spec.searchBarStyle,
                    dockBackgroundHex = spec.dockBackgroundHex,
                    folderBackgroundHex = spec.folderBackgroundHex,
                    widgetBackgroundHex = spec.widgetBackgroundHex,
                    widgetBorderHex = spec.widgetBorderHex,
                    badgeColorHex = spec.badgeColorHex,
                    useCustomGlyphIcons = true,
                    drawerDarkSurface = spec.config.mode != com.cyberos.launcher.core.model.ThemeMode.LIGHT
                )
            }

            // 5. Rearrange actual Home Screen layout (preserving pinned web shortcuts & real AppWidgets!)
            if (rearrangeHomeLayout) {
                val existing = database.homeItemDao().getAll()
                val preservedShortcuts = existing.filter { it.itemType == HomeItemType.SHORTCUT.name }
                val preservedAppWidgets = existing.filter { it.itemType == HomeItemType.APP_WIDGET.name }
                val preservedDock = existing.filter { it.isInDock }

                val styleJson = WidgetStyleParser.encode(
                    WidgetStyleConfig(
                        backgroundHex = spec.widgetBackgroundHex,
                        accentHex = spec.config.primaryHex,
                        textHex = spec.widgetTextHex,
                        alpha = when (spec.widgetDesignStyle) {
                            com.cyberos.launcher.core.model.WidgetDesignStyle.AMOLED -> 0.96f
                            com.cyberos.launcher.core.model.WidgetDesignStyle.FROSTED_GLASS -> 0.72f
                            else -> 0.86f
                        },
                        cornerRadiusDp = when (spec.widgetDesignStyle) {
                            com.cyberos.launcher.core.model.WidgetDesignStyle.MINIMAL -> 18f
                            else -> 26f
                        },
                        showBorder = true
                    )
                )

                val apps = appRepository.apps.value
                val settings = prefs.getSettings()
                val newItems = mutableListOf<HomeItemEntity>()

                // Keep user's dock apps (or seed top 4 if empty)
                if (preservedDock.isNotEmpty()) {
                    newItems.addAll(preservedDock.map { it.copy(id = 0) })
                } else {
                    apps.take(settings.dockColumns.coerceIn(3, 5)).forEachIndexed { idx, app ->
                        newItems.add(
                            HomeItemEntity(
                                page = 0, cellX = idx, cellY = 0, isInDock = true,
                                itemType = HomeItemType.APP.name,
                                packageName = app.packageName, activityName = app.activityName
                            )
                        )
                    }
                }

                // Template-specific Page 0 layout!
                val dockPkgs = newItems.filter { it.isInDock }.mapNotNull { it.packageName }.toSet()
                val gridApps = apps.filter { it.packageName !in dockPkgs }

                when (spec.layoutTemplate) {
                    ThemeLayoutTemplate.CYBER_DASHBOARD -> {
                        newItems.add(widgetItem(0, 0, 0, 4, 2, BuiltInWidgetType.NEON_RING_CLOCK, styleJson))
                        newItems.add(widgetItem(0, 0, 2, 2, 2, BuiltInWidgetType.POWER_GAUGE, styleJson))
                        newItems.add(widgetItem(0, 2, 2, 2, 2, BuiltInWidgetType.GRADIENT_BATTERY_PILL, styleJson))
                        newItems.add(widgetItem(0, 0, 4, 4, 1, BuiltInWidgetType.CAMERA_LENS_CARD, styleJson))
                        newItems.add(widgetItem(0, 0, 5, 4, 1, BuiltInWidgetType.FLIP_TIME_REMAINING, styleJson))
                        // Page 1: Music + RAM/Storage + apps
                        newItems.add(widgetItem(1, 0, 0, 4, 2, BuiltInWidgetType.GLOW_MUSIC_CARD, styleJson))
                        newItems.add(widgetItem(1, 0, 2, 4, 2, BuiltInWidgetType.RAM_STORAGE, styleJson))
                        placeApps(newItems, gridApps, page = 1, startRow = 4, cols = 4, rows = 6)
                    }
                    ThemeLayoutTemplate.IOS_DARK_GLASS -> {
                        newItems.add(widgetItem(0, 0, 0, 4, 1, BuiltInWidgetType.SEARCH, styleJson))
                        newItems.add(widgetItem(0, 0, 1, 2, 2, BuiltInWidgetType.STACKED_CLOCK, styleJson))
                        newItems.add(widgetItem(0, 2, 1, 2, 2, BuiltInWidgetType.WEATHER, styleJson))
                        placeApps(newItems, gridApps, page = 0, startRow = 3, cols = 4, rows = 6)
                    }
                    ThemeLayoutTemplate.MINIMAL_WHITE, ThemeLayoutTemplate.PASTEL_SOFT -> {
                        newItems.add(widgetItem(0, 0, 0, 4, 2, BuiltInWidgetType.DIGITAL_CLOCK, styleJson))
                        newItems.add(widgetItem(0, 0, 2, 4, 1, BuiltInWidgetType.SEARCH, styleJson))
                        placeApps(newItems, gridApps, page = 0, startRow = 3, cols = 4, rows = 6)
                    }
                    ThemeLayoutTemplate.SAGE_BOTANICAL -> {
                        newItems.add(widgetItem(0, 0, 0, 4, 2, BuiltInWidgetType.DIGITAL_CLOCK, styleJson))
                        newItems.add(widgetItem(0, 0, 2, 2, 2, BuiltInWidgetType.TODAY_LEFT, styleJson))
                        newItems.add(widgetItem(0, 2, 2, 2, 2, BuiltInWidgetType.STEP_COUNTER, styleJson))
                        newItems.add(widgetItem(0, 0, 4, 2, 2, BuiltInWidgetType.ANALOG_CLOCK, styleJson))
                        newItems.add(widgetItem(0, 2, 4, 2, 2, BuiltInWidgetType.WEATHER, styleJson))
                        placeApps(newItems, gridApps, page = 1, startRow = 0, cols = 4, rows = 6)
                    }
                    ThemeLayoutTemplate.DARK_RAINBOW -> {
                        newItems.add(widgetItem(0, 0, 0, 4, 2, BuiltInWidgetType.NEON_RING_CLOCK, styleJson))
                        newItems.add(widgetItem(0, 0, 2, 4, 2, BuiltInWidgetType.GLOW_MUSIC_CARD, styleJson))
                        newItems.add(widgetItem(0, 0, 4, 4, 1, BuiltInWidgetType.FLIP_TIME_REMAINING, styleJson))
                        placeApps(newItems, gridApps, page = 1, startRow = 0, cols = 4, rows = 6)
                    }
                    ThemeLayoutTemplate.NOTHING_DOTS -> {
                        newItems.add(widgetItem(0, 0, 0, 2, 2, BuiltInWidgetType.ANALOG_CLOCK, styleJson))
                        newItems.add(widgetItem(0, 2, 0, 2, 2, BuiltInWidgetType.BATTERY, styleJson))
                        newItems.add(widgetItem(0, 0, 2, 4, 1, BuiltInWidgetType.QUICK_SHORTCUTS, styleJson))
                        placeApps(newItems, gridApps, page = 0, startRow = 3, cols = 4, rows = 6)
                    }
                    ThemeLayoutTemplate.EMERALD_HEX -> {
                        newItems.add(widgetItem(0, 0, 0, 4, 2, BuiltInWidgetType.DIGITAL_CLOCK, styleJson))
                        newItems.add(widgetItem(0, 0, 2, 4, 1, BuiltInWidgetType.HEX_STEPS_GOAL, styleJson))
                        newItems.add(widgetItem(0, 0, 3, 2, 2, BuiltInWidgetType.POWER_GAUGE, styleJson))
                        newItems.add(widgetItem(0, 2, 3, 2, 2, BuiltInWidgetType.NOTES, styleJson))
                        placeApps(newItems, gridApps, page = 1, startRow = 0, cols = 4, rows = 6)
                    }
                    ThemeLayoutTemplate.MATTE_GRAPHITE -> {
                        newItems.add(widgetItem(0, 0, 0, 4, 1, BuiltInWidgetType.RED_DAYS_BAR, styleJson))
                        newItems.add(widgetItem(0, 0, 1, 2, 2, BuiltInWidgetType.SQUARE_ANALOG_CLOCK, styleJson))
                        placeApps(newItems, gridApps.take(4), page = 0, startRow = 1, cols = 4, rows = 3)
                        newItems.add(widgetItem(0, 0, 3, 4, 1, BuiltInWidgetType.WEEK_STRIP, styleJson))
                        placeApps(newItems, gridApps.drop(4), page = 0, startRow = 4, cols = 4, rows = 6)
                    }
                    ThemeLayoutTemplate.SLATE_NEUMORPHIC -> {
                        newItems.add(widgetItem(0, 0, 0, 2, 2, BuiltInWidgetType.NEUMORPHIC_TOGGLES, styleJson))
                        newItems.add(widgetItem(0, 2, 0, 2, 2, BuiltInWidgetType.MUSIC, styleJson))
                        newItems.add(widgetItem(0, 0, 2, 2, 2, BuiltInWidgetType.WEATHER, styleJson))
                        newItems.add(widgetItem(0, 2, 2, 2, 2, BuiltInWidgetType.GRADIENT_BATTERY_PILL, styleJson))
                        newItems.add(widgetItem(0, 0, 4, 4, 2, BuiltInWidgetType.DIGITAL_CLOCK, styleJson))
                        placeApps(newItems, gridApps, page = 1, startRow = 0, cols = 4, rows = 6)
                    }
                    ThemeLayoutTemplate.CARBON_DOT_MESH -> {
                        placeApps(newItems, gridApps.take(4), page = 0, startRow = 0, cols = 4, rows = 1)
                        newItems.add(widgetItem(0, 2, 1, 2, 2, BuiltInWidgetType.SQUARE_ANALOG_CLOCK, styleJson))
                        newItems.add(widgetItem(0, 0, 3, 4, 2, BuiltInWidgetType.CALENDAR, styleJson))
                        newItems.add(widgetItem(0, 0, 5, 2, 1, BuiltInWidgetType.DOT_MATRIX_BATTERY, styleJson))
                        placeApps(newItems, gridApps.drop(4), page = 1, startRow = 0, cols = 4, rows = 6)
                    }
                    ThemeLayoutTemplate.CLASSIC_GRID -> {
                        newItems.add(widgetItem(0, 0, 0, 4, 2, BuiltInWidgetType.DIGITAL_CLOCK, styleJson))
                        placeApps(newItems, gridApps, page = 0, startRow = 2, cols = 4, rows = 6)
                    }
                }

                // ALWAYS preserve user's Chrome/web pinned shortcuts & real AppWidgets AT THEIR EXACT ORIGINAL SPOT!
                val keptPositions = mutableSetOf<Triple<Int, Int, Int>>()
                preservedShortcuts.forEach { sc ->
                    keptPositions.add(Triple(sc.page, sc.cellX, sc.cellY))
                    // Remove any newly generated item occupying the same cell so shortcut never hides!
                    newItems.removeAll { !it.isInDock && it.page == sc.page && it.cellX == sc.cellX && it.cellY == sc.cellY && it.itemType == HomeItemType.APP.name }
                    newItems.add(sc.copy(id = 0))
                }
                preservedAppWidgets.forEach { aw ->
                    newItems.add(aw.copy(id = 0))
                }

                database.homeItemDao().deleteAll()
                database.homeItemDao().insertAll(newItems)
            }
        }
    }

    suspend fun resetToPreviousTheme(
        context: Context,
        database: CyberLauncherDatabase,
        prefs: LauncherPreferencesRepository
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val file = File(context.filesDir, SNAPSHOT_FILE)
            require(file.exists()) { "No previous theme snapshot available" }
            val raw = file.readText()
            BackupManager(context, database, prefs).importFromJson(raw).getOrThrow()
            Unit
        }
    }

    private fun widgetItem(
        page: Int, x: Int, y: Int, spanX: Int, spanY: Int,
        type: BuiltInWidgetType, styleJson: String
    ): HomeItemEntity = HomeItemEntity(
        page = page, cellX = x, cellY = y, spanX = spanX, spanY = spanY,
        itemType = HomeItemType.BUILTIN_WIDGET.name,
        builtInWidgetType = type.name,
        widgetStyleJson = styleJson
    )

    private fun placeApps(
        target: MutableList<HomeItemEntity>,
        apps: List<com.cyberos.launcher.core.model.AppInfo>,
        page: Int,
        startRow: Int,
        cols: Int,
        rows: Int
    ) {
        var idx = 0
        for (r in startRow until rows) {
            for (c in 0 until cols) {
                if (idx >= apps.size) return
                val app = apps[idx++]
                target.add(
                    HomeItemEntity(
                        page = page, cellX = c, cellY = r, spanX = 1, spanY = 1,
                        itemType = HomeItemType.APP.name,
                        packageName = app.packageName, activityName = app.activityName
                    )
                )
            }
        }
    }
}
