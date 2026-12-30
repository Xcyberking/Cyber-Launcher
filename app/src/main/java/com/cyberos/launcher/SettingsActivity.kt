package com.cyberos.launcher

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.lifecycleScope
import com.cyberos.launcher.core.model.LauncherSettings
import com.cyberos.launcher.fonts.FontManager
import com.cyberos.launcher.settings.SettingsDashboardHost
import com.cyberos.launcher.themes.CyberOsTheme
import com.cyberos.launcher.themes.ThemeCatalog
import com.cyberos.launcher.themes.ThemeRepository
import kotlinx.coroutines.launch

class SettingsActivity : FragmentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val app = application as CyberLauncherApp
        val startRoute = intent.getStringExtra(EXTRA_START_ROUTE) ?: "dashboard"

        lifecycleScope.launch {
            if (app.appRepository.apps.value.isEmpty()) {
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

            CyberOsTheme(themeConfig = activeTheme, typography = typography) {
                SettingsDashboardHost(
                    startRoute = startRoute,
                    settings = settings,
                    appRepository = app.appRepository,
                    database = app.database,
                    prefs = app.preferences,
                    iconPackManager = app.iconPackManager,
                    deviceMetricsProvider = app.deviceMetricsProvider,
                    onClose = { finish() }
                )
            }
        }
    }

    companion object {
        const val EXTRA_START_ROUTE = "start_route"
    }
}
