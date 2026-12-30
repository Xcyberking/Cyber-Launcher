package com.cyberos.launcher

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.Toast
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.lifecycleScope
import com.cyberos.launcher.core.db.HomeItemEntity
import com.cyberos.launcher.core.model.HomeItemType
import com.cyberos.launcher.core.model.LauncherSettings
import com.cyberos.launcher.core.model.WidgetStyleConfig
import com.cyberos.launcher.fonts.FontManager
import com.cyberos.launcher.home.CyberHomeScreen
import com.cyberos.launcher.home.HomeLayoutSeeder
import com.cyberos.launcher.themes.CyberOsTheme
import com.cyberos.launcher.themes.ThemeCatalog
import com.cyberos.launcher.themes.ThemeRepository
import com.cyberos.launcher.widgets.CyberAppWidgetController
import com.cyberos.launcher.widgets.WidgetStyleParser
import kotlinx.coroutines.launch

class HomeActivity : FragmentActivity() {

    private lateinit var app: CyberLauncherApp
    private var pendingWidgetId: Int = -1
    private var pendingWidgetPage: Int = 0
    private var pendingPhotoWidgetItemId: Long = -1L
    private var closeOverlaysSignal = mutableIntStateOf(0)

    private val pickSystemWidgetLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val id = result.data?.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, pendingWidgetId)
                ?: pendingWidgetId
            if (id >= 0) {
                configureOrPlaceWidget(id)
            }
        } else if (pendingWidgetId >= 0) {
            app.widgetController.deleteWidgetId(pendingWidgetId)
            pendingWidgetId = -1
        }
    }

    private val bindSystemWidgetLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK && pendingWidgetId >= 0) {
            configureOrPlaceWidget(pendingWidgetId)
        } else if (pendingWidgetId >= 0) {
            app.widgetController.deleteWidgetId(pendingWidgetId)
            pendingWidgetId = -1
        }
    }

    private val configureWidgetLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK && pendingWidgetId >= 0) {
            insertAppWidgetItem(pendingWidgetId, pendingWidgetPage)
        } else if (pendingWidgetId >= 0) {
            app.widgetController.deleteWidgetId(pendingWidgetId)
        }
        pendingWidgetId = -1
    }

    private val pickWidgetPhotoLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        val itemId = pendingPhotoWidgetItemId
        if (uri != null && itemId > 0L) {
            runCatching {
                contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            lifecycleScope.launch {
                val item = app.database.homeItemDao().getAll().firstOrNull { it.id == itemId } ?: return@launch
                val style = WidgetStyleParser.parse(item.widgetStyleJson).copy(photoUri = uri.toString())
                app.database.homeItemDao().update(item.copy(widgetStyleJson = WidgetStyleParser.encode(style)))
                Toast.makeText(this@HomeActivity, "Widget photo updated", Toast.LENGTH_SHORT).show()
            }
        }
        pendingPhotoWidgetItemId = -1L
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)
        app = application as CyberLauncherApp

        // Load installed apps & seed default home layout on first launch
        lifecycleScope.launch {
            app.appRepository.refreshApps()
            HomeLayoutSeeder.seedIfNeeded(this@HomeActivity, app.appRepository.apps.value, app.database, app.preferences)
        }

        // Listen for package install / remove / update events
        lifecycleScope.launch {
            app.appRepository.observePackageChanges().collect {
                app.appRepository.refreshApps()
            }
        }

        setContent {
            val settings by app.preferences.settingsFlow.collectAsState(initial = LauncherSettings())
            val systemDark = isSystemInDarkTheme()
            val themeRepo = remember { ThemeRepository(app.database) }
            var activeTheme by remember { mutableStateOf(ThemeCatalog.cyberBlue) }

            LaunchedEffect(settings.activeThemeId, settings.accentHex, settings.themeMode, systemDark) {
                activeTheme = themeRepo.resolveActiveTheme(
                    activeThemeId = settings.activeThemeId,
                    accentOverrideHex = settings.accentHex,
                    modeOverride = settings.themeMode,
                    autoDarkStartHour = settings.autoDarkStartHour,
                    autoDarkEndHour = settings.autoDarkEndHour,
                    systemDark = systemDark
                )
            }

            val typography = remember(settings.fontPreset, settings.importedFontPath, settings.fontSizeScale, settings.fontWeight) {
                FontManager.buildTypography(
                    preset = settings.fontPreset,
                    importedFontPath = settings.importedFontPath,
                    scale = settings.fontSizeScale,
                    weightValue = settings.fontWeight
                )
            }

            // Home button shouldn't exit launcher
            BackHandler {
                closeOverlaysSignal.intValue += 1
            }

            CyberOsTheme(themeConfig = activeTheme, typography = typography) {
                CyberHomeScreen(
                    appRepository = app.appRepository,
                    database = app.database,
                    widgetController = app.widgetController,
                    iconPackManager = app.iconPackManager,
                    deviceMetricsProvider = app.deviceMetricsProvider,
                    settings = settings,
                    onOpenSettingsRoute = { route ->
                        startActivity(
                            Intent(this@HomeActivity, SettingsActivity::class.java).apply {
                                putExtra(SettingsActivity.EXTRA_START_ROUTE, route)
                            }
                        )
                    },
                    onRequestAddSystemWidget = { page ->
                        launchSystemWidgetPicker(page)
                    },
                    onRequestPickWidgetPhoto = { itemId ->
                        pendingPhotoWidgetItemId = itemId
                        pickWidgetPhotoLauncher.launch("image/*")
                    },
                    externalCloseOverlaysSignal = closeOverlaysSignal.intValue
                )
            }
        }
    }

    override fun onStart() {
        super.onStart()
        app.widgetController.startListening()
    }

    override fun onStop() {
        app.widgetController.stopListening()
        super.onStop()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.action == Intent.ACTION_MAIN && intent.hasCategory(Intent.CATEGORY_HOME)) {
            closeOverlaysSignal.intValue += 1
        }
    }

    private fun launchSystemWidgetPicker(page: Int) {
        pendingWidgetPage = page
        pendingWidgetId = app.widgetController.allocateWidgetId()
        val pickIntent = Intent(AppWidgetManager.ACTION_APPWIDGET_PICK).apply {
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, pendingWidgetId)
        }
        runCatching {
            pickSystemWidgetLauncher.launch(pickIntent)
        }.onFailure {
            Toast.makeText(this, "System widget picker unavailable", Toast.LENGTH_SHORT).show()
            app.widgetController.deleteWidgetId(pendingWidgetId)
            pendingWidgetId = -1
        }
    }

    private fun configureOrPlaceWidget(appWidgetId: Int) {
        val info = app.widgetController.appWidgetManager.getAppWidgetInfo(appWidgetId)
        if (info == null) {
            Toast.makeText(this, "Widget info not available", Toast.LENGTH_SHORT).show()
            return
        }
        if (!app.widgetController.tryBindWidget(appWidgetId, info.provider)) {
            val bindIntent = app.widgetController.createBindIntent(appWidgetId, info.provider)
            bindSystemWidgetLauncher.launch(bindIntent)
            return
        }
        val configIntent = app.widgetController.getConfigureIntent(appWidgetId)
        if (configIntent != null) {
            runCatching {
                configureWidgetLauncher.launch(configIntent)
            }.onFailure {
                insertAppWidgetItem(appWidgetId, pendingWidgetPage)
                pendingWidgetId = -1
            }
        } else {
            insertAppWidgetItem(appWidgetId, pendingWidgetPage)
            pendingWidgetId = -1
        }
    }

    private fun insertAppWidgetItem(appWidgetId: Int, page: Int) {
        val info = app.widgetController.appWidgetManager.getAppWidgetInfo(appWidgetId)
        val spanX = info?.let { CyberAppWidgetController.dpToCells(it.minWidth).coerceIn(1, 4) } ?: 4
        val spanY = info?.let { CyberAppWidgetController.dpToCells(it.minHeight).coerceIn(1, 4) } ?: 2
        lifecycleScope.launch {
            val settings = app.preferences.getSettings()
            app.database.homeItemDao().insert(
                HomeItemEntity(
                    page = page,
                    cellX = 0,
                    cellY = 0,
                    spanX = spanX.coerceAtMost(settings.gridColumns),
                    spanY = spanY.coerceAtMost(settings.gridRows),
                    itemType = HomeItemType.APP_WIDGET.name,
                    appWidgetId = appWidgetId,
                    widgetStyleJson = WidgetStyleParser.encode(
                        WidgetStyleConfig(
                            backgroundHex = "#000000",
                            alpha = 0.0f,
                            cornerRadiusDp = 18f,
                            paddingDp = 2f,
                            showBorder = false
                        )
                    )
                )
            )
            Toast.makeText(this@HomeActivity, "Widget added to Home Screen", Toast.LENGTH_SHORT).show()
        }
    }
}
