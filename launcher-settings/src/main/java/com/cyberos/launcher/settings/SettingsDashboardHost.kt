package com.cyberos.launcher.settings

import android.content.Intent
import android.provider.Settings
import android.widget.Toast
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Notifications
import com.cyberos.launcher.core.model.KeyboardThemeStyle
import com.cyberos.launcher.core.shortcuts.PinnedShortcutHelper
import com.cyberos.launcher.gestures.CyberKeyboardService
import androidx.compose.material.icons.rounded.SystemUpdate
import com.cyberos.launcher.core.updater.AppUpdateInfo
import com.cyberos.launcher.core.updater.AppUpdateManager
import com.cyberos.launcher.gestures.CyberNotificationListenerService
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.FontDownload
import androidx.compose.material.icons.rounded.Gesture
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.cyberos.launcher.backup.BackupManager
import com.cyberos.launcher.core.apps.AppRepository
import com.cyberos.launcher.core.db.CyberLauncherDatabase
import com.cyberos.launcher.core.device.DeviceMetricsProvider
import com.cyberos.launcher.core.model.AnimationStyle
import com.cyberos.launcher.core.model.GestureAction
import com.cyberos.launcher.core.model.LauncherSettings
import com.cyberos.launcher.core.model.PageTransition
import com.cyberos.launcher.core.prefs.LauncherPreferencesRepository
import com.cyberos.launcher.core.security.BiometricHelper
import com.cyberos.launcher.core.system.SystemActionsHelper
import com.cyberos.launcher.gestures.CyberAccessibilityService
import com.cyberos.launcher.icons.IconPackManager
import kotlinx.coroutines.launch

@Composable
fun SettingsDashboardHost(
    startRoute: String = "dashboard",
    settings: LauncherSettings,
    appRepository: AppRepository,
    database: CyberLauncherDatabase,
    prefs: LauncherPreferencesRepository,
    iconPackManager: IconPackManager,
    deviceMetricsProvider: DeviceMetricsProvider,
    onClose: () -> Unit
) {
    val navController = rememberNavController()
    val backOrClose: () -> Unit = {
        if (!navController.popBackStack()) onClose()
    }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        color = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground
    ) {
        NavHost(navController = navController, startDestination = startRoute) {
            composable("dashboard") {
                SettingsDashboardMain(
                    settings = settings,
                    deviceMetricsProvider = deviceMetricsProvider,
                    onNavigate = { route -> navController.navigate(route) },
                    onBack = onClose
                )
            }
            composable("home") {
                HomeSettingsScreen(settings, prefs, backOrClose)
            }
            composable("drawer") {
                DrawerSettingsScreen(settings, prefs, backOrClose)
            }
            composable("widgets") {
                WidgetStudioScreen(settings, database, backOrClose)
            }
            composable("themes") {
                ThemeStudioScreen(settings, appRepository, database, prefs, backOrClose)
            }
            composable("icons") {
                IconStudioScreen(settings, appRepository, iconPackManager, database, prefs, backOrClose)
            }
            composable("fonts") {
                FontStudioScreen(settings, prefs, backOrClose)
            }
            composable("wallpapers") {
                WallpaperStudioScreen(settings, database, prefs, backOrClose)
            }
            composable("lockscreen") {
                LockScreenStudioScreen(settings, prefs, backOrClose)
            }
            composable("gestures") {
                GesturesSettingsScreen(settings, prefs, backOrClose)
            }
            composable("control_center") {
                ControlCenterSettingsScreen(deviceMetricsProvider, backOrClose)
            }
            composable("animations") {
                AnimationsSettingsScreen(settings, prefs, backOrClose)
            }
            composable("privacy") {
                PrivacyCenterScreen(settings, appRepository, prefs, backOrClose)
            }
            composable("backup") {
                BackupRestoreScreen(database, prefs, backOrClose)
            }
            composable("keyboard") {
                KeyboardStudioScreen(settings, prefs, backOrClose)
            }
            composable("shortcuts") {
                PinnedShortcutsManagerScreen(database, backOrClose)
            }
            composable("notifications") {
                NotificationSettingsScreen(settings, prefs, backOrClose)
            }
            composable("about") {
                AboutCyberOsScreen(deviceMetricsProvider, backOrClose)
            }
        }
    }
}

@Composable
private fun SettingsDashboardMain(
    settings: LauncherSettings,
    deviceMetricsProvider: DeviceMetricsProvider,
    onNavigate: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val metrics = remember { deviceMetricsProvider.readMetrics() }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 32.dp)) {
        item { StudioTopBar("CYBER OS Settings", "Customize every pixel of your launcher", onBack) }

        if (!metrics.isDefaultLauncher) {
            item {
                CyberSectionCard("Use Individually — No Launcher Switch Needed") {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            "Use any single feature on your existing phone launcher:",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = 13.sp
                        )
                        Text(
                            "• Pin 104+ styled 3D/Clay/Gold/Rainbow icons directly to Home\n• Add CYBER OS Neon Clock, Power Gauge & Time Left widgets from your phone's widget picker\n• Apply 104+ HD wallpapers, Live Wallpaper, or Cyber OS Keyboard",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { onNavigate("icons") }, modifier = Modifier.weight(1f)) { Text("Pin Icons", fontSize = 12.sp) }
                            OutlinedButton(onClick = { SystemActionsHelper.openDefaultHomeChooser(context) }, modifier = Modifier.weight(1f)) { Text("Set Default", fontSize = 12.sp) }
                        }
                    }
                }
            }
        }

        item {
            CyberSectionCard("Core Experience") {
                SettingsNavRow(Icons.Rounded.Home, "Home Screen", "${settings.gridColumns}×${settings.gridRows} grid • ${settings.pageTransition.label} transition") { onNavigate("home") }
                SettingsNavRow(Icons.Rounded.Apps, "App Drawer", "${settings.drawerColumns} cols • categories & search") { onNavigate("drawer") }
                SettingsNavRow(Icons.Rounded.Widgets, "Widget Studio", "23 Cyber widgets + 3 standalone + AppWidgets", "23+") { onNavigate("widgets") }
            }
        }
        item {
            CyberSectionCard("Design Studios (99+ Library)") {
                SettingsNavRow(Icons.Rounded.Palette, "Theme Store", "112+ complete packs: Neumorphic, Clay, Gold, Space", "112+") { onNavigate("themes") }
                SettingsNavRow(Icons.Rounded.GridView, "Icon Studio", "104+ packs + Pin to any launcher!", "104+") { onNavigate("icons") }
                SettingsNavRow(Icons.Rounded.FontDownload, "Font Store", "10 real bundled TTF fonts + import", "10+") { onNavigate("fonts") }
                SettingsNavRow(Icons.Rounded.Wallpaper, "Wallpaper Store", "104+ offline HD + online 4K photos + live", "116+") { onNavigate("wallpapers") }
                SettingsNavRow(Icons.Rounded.Lock, "Lock Screen Studio", "Previews & official system settings") { onNavigate("lockscreen") }
            }
        }
        item {
            CyberSectionCard("Controls & System") {
                SettingsNavRow(Icons.Rounded.Notifications, "Notifications & Badges", "Live alerts, Dynamic Island pill & badges", "LIVE") { onNavigate("notifications") }
                SettingsNavRow(Icons.Rounded.Keyboard, "Cyber OS Keyboard", "${settings.keyboardTheme.label} • built-in IME", "NEW") { onNavigate("keyboard") }
                SettingsNavRow(Icons.Rounded.Link, "Pinned Web Shortcuts", "Chrome / browser shortcuts kept permanently") { onNavigate("shortcuts") }
                SettingsNavRow(Icons.Rounded.Gesture, "Gestures", "Double-tap lock, swipes & pinch") { onNavigate("gestures") }
                SettingsNavRow(Icons.Rounded.Tune, "System Control Center", "Wi-Fi, Bluetooth, Call Center, torch & storage") { onNavigate("control_center") }
                SettingsNavRow(Icons.Rounded.Animation, "Animations", "${settings.animationStyle.label} • speed & reduced motion") { onNavigate("animations") }
                SettingsNavRow(Icons.Rounded.Security, "Privacy Center", "Hidden apps, biometrics & permissions") { onNavigate("privacy") }
            }
        }
        item {
            CyberSectionCard("Data & About") {
                SettingsNavRow(Icons.Rounded.SystemUpdate, "Check for Updates", "Direct in-app update from GitHub Releases", "AUTO") { onNavigate("about") }
                SettingsNavRow(Icons.Rounded.Backup, "Backup & Restore", "Local JSON export, import & reset") { onNavigate("backup") }
                SettingsNavRow(Icons.Rounded.Info, "About CYBER OS", "v6.0.0 • Open Source MIT • Android ${metrics.androidVersion}") { onNavigate("about") }
            }
        }
    }
}

@Composable
private fun HomeSettingsScreen(settings: LauncherSettings, prefs: LauncherPreferencesRepository, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 32.dp)) {
        item { StudioTopBar("Home Screen", "Grid, dock, labels & page transitions", onBack) }
        item {
            CyberSectionCard("Grid Layout") {
                SettingsSliderRow("Grid Columns", "${settings.gridColumns}", settings.gridColumns.toFloat(), 3f..6f, 2) {
                    val v = it.toInt(); scope.launch { prefs.updateSettings { s -> s.copy(gridColumns = v) } }
                }
                SettingsSliderRow("Grid Rows", "${settings.gridRows}", settings.gridRows.toFloat(), 4f..8f, 3) {
                    val v = it.toInt(); scope.launch { prefs.updateSettings { s -> s.copy(gridRows = v) } }
                }
                SettingsSliderRow("Icon Size", "${settings.iconSizeDp.toInt()} dp", settings.iconSizeDp, 40f..68f) {
                    scope.launch { prefs.updateSettings { s -> s.copy(iconSizeDp = it) } }
                }
                SettingsToggleRow("Show App Labels", checked = settings.showLabels) {
                    scope.launch { prefs.updateSettings { s -> s.copy(showLabels = it) } }
                }
            }
        }
        item {
            CyberSectionCard("Dock & Header") {
                SettingsToggleRow("Show Dock", checked = settings.showDock) {
                    scope.launch { prefs.updateSettings { s -> s.copy(showDock = it) } }
                }
                SettingsToggleRow("Dock Glass Background", checked = settings.showDockBackground) {
                    scope.launch { prefs.updateSettings { s -> s.copy(showDockBackground = it) } }
                }
                SettingsSliderRow("Dock Icons", "${settings.dockColumns}", settings.dockColumns.toFloat(), 3f..6f, 2) {
                    val v = it.toInt(); scope.launch { prefs.updateSettings { s -> s.copy(dockColumns = v) } }
                }
                SettingsToggleRow("Show Status Header", checked = settings.showStatusHeader) {
                    scope.launch { prefs.updateSettings { s -> s.copy(showStatusHeader = it) } }
                }
                SettingsToggleRow("Show Page Indicator", checked = settings.showPageIndicator) {
                    scope.launch { prefs.updateSettings { s -> s.copy(showPageIndicator = it) } }
                }
            }
        }
        item {
            CyberSectionCard("Paging") {
                SettingsToggleRow("Infinite Scroll Option", checked = settings.infiniteScroll) {
                    scope.launch { prefs.updateSettings { s -> s.copy(infiniteScroll = it) } }
                }
                SettingsChipRow("Page Transition", PageTransition.entries, settings.pageTransition, { it.label }) { t ->
                    scope.launch { prefs.updateSettings { s -> s.copy(pageTransition = t) } }
                }
            }
        }
    }
}

@Composable
private fun DrawerSettingsScreen(settings: LauncherSettings, prefs: LauncherPreferencesRepository, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 32.dp)) {
        item { StudioTopBar("App Drawer", "Columns, categories, sorting & surface", onBack) }
        item {
            CyberSectionCard("Layout & Sorting") {
                SettingsSliderRow("Drawer Columns", "${settings.drawerColumns}", settings.drawerColumns.toFloat(), 3f..6f, 2) {
                    val v = it.toInt(); scope.launch { prefs.updateSettings { s -> s.copy(drawerColumns = v) } }
                }
                SettingsToggleRow("Show App Labels", checked = settings.drawerShowLabels) {
                    scope.launch { prefs.updateSettings { s -> s.copy(drawerShowLabels = it) } }
                }
                SettingsToggleRow("Show Category Tabs", checked = settings.drawerShowCategories) {
                    scope.launch { prefs.updateSettings { s -> s.copy(drawerShowCategories = it) } }
                }
                SettingsToggleRow("Show Recent & Frequent", checked = settings.drawerShowRecent) {
                    scope.launch { prefs.updateSettings { s -> s.copy(drawerShowRecent = it) } }
                }
                SettingsToggleRow("Sort A → Z", checked = settings.drawerSortAscending) {
                    scope.launch { prefs.updateSettings { s -> s.copy(drawerSortAscending = it) } }
                }
                SettingsToggleRow("Dark Drawer Surface", checked = settings.drawerDarkSurface) {
                    scope.launch { prefs.updateSettings { s -> s.copy(drawerDarkSurface = it) } }
                }
                SettingsToggleRow("Show Hidden Apps by Default", checked = settings.drawerShowHidden) {
                    scope.launch { prefs.updateSettings { s -> s.copy(drawerShowHidden = it) } }
                }
            }
        }
    }
}

@Composable
private fun GesturesSettingsScreen(settings: LauncherSettings, prefs: LauncherPreferencesRepository, onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val a11yEnabled = CyberAccessibilityService.isEnabled(context)

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 32.dp)) {
        item { StudioTopBar("Gestures", "Configurable swipes, taps & pinch", onBack) }
        item {
            HonestInfoBanner(
                if (a11yEnabled) "CYBER OS Accessibility Service is ACTIVE. Double-tap lock screen, notification shade expansion, and power menu shortcuts are ready."
                else "Enable CYBER OS Accessibility Service for double-tap lock screen, notification shade expansion, and power menu actions."
            )
            if (!a11yEnabled) {
                Button(
                    onClick = { SystemActionsHelper.openAccessibilitySettings(context) },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)
                ) { Text("Open Accessibility Settings") }
            }
        }
        item {
            CyberSectionCard("Gesture Mappings") {
                SettingsChipRow("Double Tap", GestureAction.entries, settings.doubleTapAction, { it.label }) { a ->
                    scope.launch { prefs.updateSettings { s -> s.copy(doubleTapAction = a) } }
                }
                SettingsChipRow("Swipe Up", GestureAction.entries, settings.swipeUpAction, { it.label }) { a ->
                    scope.launch { prefs.updateSettings { s -> s.copy(swipeUpAction = a) } }
                }
                SettingsChipRow("Swipe Down", GestureAction.entries, settings.swipeDownAction, { it.label }) { a ->
                    scope.launch { prefs.updateSettings { s -> s.copy(swipeDownAction = a) } }
                }
                SettingsChipRow("Long Press Empty Space", GestureAction.entries, settings.longPressAction, { it.label }) { a ->
                    scope.launch { prefs.updateSettings { s -> s.copy(longPressAction = a) } }
                }
                SettingsToggleRow("Gesture Animations", checked = settings.gestureAnimationEnabled) {
                    scope.launch { prefs.updateSettings { s -> s.copy(gestureAnimationEnabled = it) } }
                }
            }
        }
    }
}

@Composable
private fun ControlCenterSettingsScreen(deviceMetricsProvider: DeviceMetricsProvider, onBack: () -> Unit) {
    val context = LocalContext.current
    val metrics = remember { deviceMetricsProvider.readMetrics() }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 32.dp)) {
        item { StudioTopBar("System Control Center", "Official Android settings & hardware shortcuts", onBack) }
        item {
            CyberSectionCard("Connectivity & Display") {
                SettingsNavRow(Icons.Rounded.Wifi, "Wi-Fi & Internet", "Official connectivity panel") { SystemActionsHelper.openWifiSettings(context) }
                SettingsNavRow(Icons.Rounded.Bluetooth, "Bluetooth", "Paired devices & scanning") { SystemActionsHelper.openBluetoothSettings(context) }
                SettingsNavRow(Icons.Rounded.Settings, "Airplane Mode", "Wireless radio settings") { SystemActionsHelper.openAirplaneSettings(context) }
                SettingsNavRow(Icons.Rounded.Tune, "Display & Brightness", "Refresh rate, dark mode & brightness") { SystemActionsHelper.openDisplaySettings(context) }
                SettingsNavRow(Icons.Rounded.Settings, "Sound & Volume", "Ringtones, media & Do Not Disturb") { SystemActionsHelper.openVolumePanel(context) }
            }
        }
        item {
            CyberSectionCard("Hardware & Diagnostics") {
                SettingsNavRow(Icons.Rounded.BatteryStd, "Battery", "${metrics.batteryLevel}% • ${metrics.batteryTempC}°C") { SystemActionsHelper.openBatterySettings(context) }
                SettingsNavRow(Icons.Rounded.Storage, "Storage", "${DeviceMetricsProvider.formatBytes(metrics.storageUsedBytes)} used of ${DeviceMetricsProvider.formatBytes(metrics.storageTotalBytes)}") { SystemActionsHelper.openStorageSettings(context) }
                SettingsNavRow(Icons.Rounded.Info, "Device Info", "${metrics.manufacturer} ${metrics.model} • Android ${metrics.androidVersion}") { SystemActionsHelper.openDeviceInfo(context) }
                SettingsNavRow(Icons.Rounded.Apps, "All Apps Settings", "Permissions & defaults") { SystemActionsHelper.openAppSettings(context) }
            }
        }
        item {
            HonestInfoBanner(
                "CYBER OS respects Android 10–16 security rules. Ordinary launchers cannot directly reboot the phone without root/system signature. Use the optional Accessibility Power Menu shortcut for Lock & Restart."
            )
        }
    }
}

@Composable
private fun AnimationsSettingsScreen(settings: LauncherSettings, prefs: LauncherPreferencesRepository, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 32.dp)) {
        item { StudioTopBar("Animation Engine", "Motion feel, speed & battery modes", onBack) }
        item {
            CyberSectionCard("Motion Style") {
                SettingsChipRow("Animation Style", AnimationStyle.entries, settings.animationStyle, { it.label }) { st ->
                    scope.launch { prefs.updateSettings { s -> s.copy(animationStyle = st) } }
                }
                SettingsSliderRow("Animation Speed", "${String.format("%.1f", settings.animationSpeed)}×", settings.animationSpeed, 0.5f..2.0f) {
                    scope.launch { prefs.updateSettings { s -> s.copy(animationSpeed = it) } }
                }
            }
        }
        item {
            CyberSectionCard("Individual Animations") {
                SettingsToggleRow("App Open / Close Animation", checked = settings.appOpenAnimation) {
                    scope.launch { prefs.updateSettings { s -> s.copy(appOpenAnimation = it) } }
                }
                SettingsToggleRow("Folder Opening Animation", checked = settings.folderOpenAnimation) {
                    scope.launch { prefs.updateSettings { s -> s.copy(folderOpenAnimation = it) } }
                }
                SettingsToggleRow("Widget Transitions", checked = settings.widgetTransitionAnimation) {
                    scope.launch { prefs.updateSettings { s -> s.copy(widgetTransitionAnimation = it) } }
                }
                SettingsToggleRow("Low-Performance Mode", "Reduces heavy blur and page effects for older phones", settings.lowPerformanceMode) {
                    scope.launch { prefs.updateSettings { s -> s.copy(lowPerformanceMode = it) } }
                }
                SettingsToggleRow("Reduced Motion", "Disables decorative transitions for accessibility", settings.reducedMotion) {
                    scope.launch { prefs.updateSettings { s -> s.copy(reducedMotion = it) } }
                }
            }
        }
    }
}

@Composable
private fun PrivacyCenterScreen(
    settings: LauncherSettings,
    appRepository: AppRepository,
    prefs: LauncherPreferencesRepository,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val apps by appRepository.apps.collectAsState()
    var unlocked by remember { mutableStateOf(!settings.requireBiometricForPrivacy) }
    val hiddenApps = remember(apps) { apps.filter { it.isHidden || it.isPrivate } }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 32.dp)) {
        item { StudioTopBar("Privacy Center", "Hidden apps, biometric lock & permissions", onBack) }
        item {
            HonestInfoBanner(
                "CYBER OS works offline, contains zero ads or tracking SDKs, and never reads personal messages, contacts, or credentials inside other applications."
            )
        }
        item {
            CyberSectionCard("Security Controls") {
                SettingsToggleRow("Require Biometric for Privacy Center", checked = settings.requireBiometricForPrivacy) {
                    scope.launch { prefs.updateSettings { s -> s.copy(requireBiometricForPrivacy = it) } }
                }
                SettingsToggleRow("Hide Private Apps from Search", checked = settings.hidePrivateFromSearch) {
                    scope.launch { prefs.updateSettings { s -> s.copy(hidePrivateFromSearch = it) } }
                }
            }
        }
        if (!unlocked) {
            item {
                CyberSectionCard("Protected Vault") {
                    Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Rounded.Lock, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(36.dp))
                        Spacer(Modifier.height(8.dp))
                        Text("Verify identity to view hidden apps", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(10.dp))
                        Button(onClick = {
                            val activity = context as? FragmentActivity
                            if (activity != null && BiometricHelper.canAuthenticate(activity)) {
                                BiometricHelper.authenticate(
                                    activity = activity,
                                    onSuccess = { unlocked = true },
                                    onError = { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() }
                                )
                            } else {
                                unlocked = true
                            }
                        }) { Text("Unlock with Biometrics") }
                    }
                }
            }
        } else {
            item {
                CyberSectionCard("Hidden & Private Apps (${hiddenApps.size})") {
                    if (hiddenApps.isEmpty()) {
                        Text(
                            "No hidden apps yet. Long-press any app on Home or Drawer → Hide App.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(16.dp)
                        )
                    } else {
                        hiddenApps.forEach { app ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Icon(Icons.Rounded.VisibilityOff, null, tint = MaterialTheme.colorScheme.primary)
                                    Spacer(Modifier.width(10.dp))
                                    Column {
                                        Text(app.displayLabel, style = MaterialTheme.typography.titleSmall)
                                        Text(app.packageName, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                TextButton(onClick = {
                                    scope.launch { appRepository.updateOverride(app.componentKey) { it.copy(isHidden = false, isPrivate = false) } }
                                }) { Text("Unhide") }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BackupRestoreScreen(
    database: CyberLauncherDatabase,
    prefs: LauncherPreferencesRepository,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val backupManager = remember { BackupManager(context, database, prefs) }

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            scope.launch {
                backupManager.exportToUri(uri)
                    .onSuccess { bytes -> Toast.makeText(context, "Backup exported ($bytes bytes)", Toast.LENGTH_LONG).show() }
                    .onFailure { Toast.makeText(context, "Export failed: ${it.message}", Toast.LENGTH_LONG).show() }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                backupManager.importFromUri(uri)
                    .onSuccess { Toast.makeText(context, "Backup restored successfully", Toast.LENGTH_LONG).show() }
                    .onFailure { Toast.makeText(context, "Import failed: ${it.message}", Toast.LENGTH_LONG).show() }
            }
        }
    }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 32.dp)) {
        item { StudioTopBar("Backup & Restore", "Save layout, widgets, themes & preferences", onBack) }
        item {
            HonestInfoBanner(
                "Backups are stored locally as open JSON. They contain only launcher layout, folder structure, widget style configs, themes, icon & font choices, and quick notes — never personal app data or credentials."
            )
        }
        item {
            CyberSectionCard("Local Backup") {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { exportLauncher.launch("cyber-os-launcher-backup.json") },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Export Backup (.json)") }
                    OutlinedButton(
                        onClick = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Import & Restore Backup") }
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                backupManager.restoreDefaults()
                                Toast.makeText(context, "Default settings restored. Return home to re-seed.", Toast.LENGTH_LONG).show()
                            }
                        },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFEF4444)),
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Restore Factory Defaults") }
                }
            }
        }
    }
}

@Composable
private fun KeyboardStudioScreen(settings: LauncherSettings, prefs: LauncherPreferencesRepository, onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val imeEnabled = remember { CyberKeyboardService.isEnabled(context) }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 32.dp)) {
        item { StudioTopBar("Cyber OS Keyboard", "Real built-in Android soft keyboard", onBack) }
        item {
            HonestInfoBanner(
                if (imeEnabled) "CYBER OS Keyboard is ENABLED! Tap 'Switch Active Keyboard' below to start typing with it."
                else "Enable 'CYBER OS Keyboard' in Android Input Method settings, then select it to type with themed AMOLED, Rainbow, iOS Dark, or Sage Mint keys."
            )
        }
        item {
            CyberSectionCard("Setup & Activation") {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            runCatching {
                                context.startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("1. Enable CYBER OS Keyboard") }
                    OutlinedButton(
                        onClick = {
                            val imm = context.getSystemService(android.content.Context.INPUT_METHOD_SERVICE) as? android.view.inputmethod.InputMethodManager
                            imm?.showInputMethodPicker()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("2. Switch Active Keyboard") }
                }
            }
        }
        item {
            CyberSectionCard("Keyboard Theme") {
                SettingsChipRow("Style", KeyboardThemeStyle.entries, settings.keyboardTheme, { it.label }) { kt ->
                    scope.launch { prefs.updateSettings { s -> s.copy(keyboardTheme = kt) } }
                }
            }
        }
    }
}

@Composable
private fun NotificationSettingsScreen(settings: LauncherSettings, prefs: LauncherPreferencesRepository, onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val enabled = remember { CyberNotificationListenerService.isEnabled(context) }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 32.dp)) {
        item { StudioTopBar("Notifications & Badges", "Unread counters & Dynamic Island pill", onBack) }
        item {
            HonestInfoBanner(
                if (enabled) "Notification Access is ACTIVE. Live badges and the in-launcher Notification Center are working."
                else "Grant Notification Access so CYBER OS can display real unread badges on app icons and live alerts inside the Control Center."
            )
            if (!enabled) {
                Button(
                    onClick = { SystemActionsHelper.openNotificationSettings(context) },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)
                ) { Text("Open Notification Access Settings") }
            }
        }
        item {
            CyberSectionCard("Badges & Header Pill") {
                SettingsToggleRow("Red Unread Badges on App Icons", checked = settings.showNotificationBadges) {
                    scope.launch { prefs.updateSettings { s -> s.copy(showNotificationBadges = it) } }
                }
                SettingsToggleRow("Dynamic Island Alert Pill", "Shows active alert count in top status bar", settings.enableDynamicIslandPill) {
                    scope.launch { prefs.updateSettings { s -> s.copy(enableDynamicIslandPill = it) } }
                }
            }
        }
    }
}

@Composable
private fun PinnedShortcutsManagerScreen(database: CyberLauncherDatabase, onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val shortcuts by database.pinnedShortcutDao().observeAll().collectAsState(initial = emptyList())
    var siteName by remember { mutableStateOf("") }
    var siteUrl by remember { mutableStateOf("https://") }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 32.dp)) {
        item { StudioTopBar("Pinned Web Shortcuts", "Saved Chrome & web shortcuts never vanish", onBack) }
        item {
            HonestInfoBanner(
                "Android isolates Chrome shortcuts inside each launcher's private database — switching launchers cannot auto-import Vivo's private list. Use 'Add Website Shortcut' below or Chrome → ⋮ → Add to Home screen. Once saved here, CYBER OS keeps them in their EXACT cell even when changing themes!"
            )
        }
        item {
            CyberSectionCard("Add Website / Chrome Shortcut") {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    androidx.compose.material3.OutlinedTextField(
                        value = siteName,
                        onValueChange = { siteName = it },
                        label = { Text("Shortcut Name (e.g. YouTube Web)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    androidx.compose.material3.OutlinedTextField(
                        value = siteUrl,
                        onValueChange = { siteUrl = it },
                        label = { Text("URL (https://...)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            val cleanUrl = siteUrl.trim().let { if (it.startsWith("http")) it else "https://$it" }
                            val label = siteName.trim().ifBlank { cleanUrl.removePrefix("https://").removePrefix("http://").substringBefore("/") }
                            if (cleanUrl.length > 8) {
                                scope.launch {
                                    val viewIntent = Intent(Intent.ACTION_VIEW, android.net.Uri.parse(cleanUrl)).toUri(Intent.URI_INTENT_SCHEME)
                                    PinnedShortcutHelper.saveAndPlaceShortcut(
                                        context = context,
                                        shortcutId = "web_${cleanUrl.hashCode()}",
                                        packageName = "com.android.chrome",
                                        label = label,
                                        intentUri = viewIntent,
                                        iconDrawable = null,
                                        iconBitmap = null,
                                        isSystemShortcut = false
                                    )
                                    siteName = ""
                                    siteUrl = "https://"
                                    Toast.makeText(context, "\"$label\" pinned permanently to Home!", Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Pin Website Shortcut to Home") }
                }
            }
        }
        item {
            CyberSectionCard("Saved Shortcuts (${shortcuts.size})") {
                if (shortcuts.isEmpty()) {
                    Text(
                        "No pinned shortcuts saved yet. Add one above or use Chrome → ⋮ → Add to Home screen.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(16.dp)
                    )
                } else {
                    shortcuts.forEach { sc ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(sc.label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(sc.packageName, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                            }
                            TextButton(onClick = { PinnedShortcutHelper.launchShortcut(context, sc) }) { Text("Open") }
                            androidx.compose.material3.IconButton(onClick = {
                                scope.launch {
                                    database.homeItemDao().getAll()
                                        .filter { it.pinnedShortcutId == sc.id }
                                        .forEach { database.homeItemDao().delete(it) }
                                    database.pinnedShortcutDao().deleteById(sc.id)
                                }
                            }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Remove", tint = Color(0xFFEF4444))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AboutCyberOsScreen(deviceMetricsProvider: DeviceMetricsProvider, onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val metrics = remember { deviceMetricsProvider.readMetrics() }
    val currentVersion = remember {
        runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "6.0.0"
        }.getOrDefault("6.0.0")
    }
    var checking by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf("Tap below to check GitHub Releases for a newer version.") }
    var updateInfo by remember { mutableStateOf<AppUpdateInfo?>(null) }
    var downloading by remember { mutableStateOf(false) }
    var downloadProgress by remember { mutableStateOf(0f) }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 32.dp)) {
        item { StudioTopBar("About CYBER OS", "Open-source Android launcher & updater", onBack) }
        item {
            CyberSectionCard {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("OS", color = MaterialTheme.colorScheme.primary, fontSize = 24.sp, fontWeight = FontWeight.Black)
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("CYBER OS LAUNCHER", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Version $currentVersion  •  MIT Open Source", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                    Spacer(Modifier.height(6.dp))
                    Text("github.com/Xcyberking/Cyber-Launcher", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                }
            }
        }
        item {
            CyberSectionCard("In-App Software Update") {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(statusText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (downloading) {
                        androidx.compose.material3.LinearProgressIndicator(
                            progress = { downloadProgress },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(8.dp))
                        )
                        Text("${(downloadProgress * 100).toInt()}% downloaded", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                    }
                    val found = updateInfo
                    if (found != null && found.isUpdateAvailable && !downloading) {
                        Text("New version v${found.latestVersion} available!", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text(found.releaseNotes.take(260), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Button(
                            onClick = {
                                downloading = true
                                downloadProgress = 0f
                                scope.launch {
                                    AppUpdateManager.downloadApk(context, found.apkDownloadUrl, found.latestVersion) { p ->
                                        downloadProgress = p
                                    }.onSuccess { file ->
                                        downloading = false
                                        AppUpdateManager.installApk(context, file)
                                            .onFailure { Toast.makeText(context, it.message, Toast.LENGTH_LONG).show() }
                                    }.onFailure {
                                        downloading = false
                                        statusText = "Download failed: ${it.message}"
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Download & Install v${found.latestVersion}") }
                    }
                    OutlinedButton(
                        enabled = !checking && !downloading,
                        onClick = {
                            checking = true
                            statusText = "Checking GitHub Releases..."
                            scope.launch {
                                AppUpdateManager.checkForUpdate(currentVersion)
                                    .onSuccess { info ->
                                        updateInfo = info
                                        statusText = if (info.isUpdateAvailable) {
                                            "Update found: v${info.latestVersion} (installed: v${info.currentVersion})"
                                        } else {
                                            "You are on the latest version (v${info.currentVersion})."
                                        }
                                    }
                                    .onFailure { statusText = "Update check failed: ${it.message}" }
                                checking = false
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(if (checking) "Checking..." else "Check for Updates") }
                }
            }
        }
        item {
            HonestInfoBanner(
                "About Play Protect: Android shows unknown-app warnings for any sideloaded APK outside Google Play Store. No legitimate app can turn off Play Protect automatically. Release builds use a dedicated release keystore and official Android App Bundle (.aab) ready for Play Store publishing."
            )
        }
        item {
            CyberSectionCard("Device Compatibility") {
                InfoKV("Manufacturer", metrics.manufacturer)
                InfoKV("Model", metrics.model)
                InfoKV("Android Version", "${metrics.androidVersion} (API ${metrics.sdkInt})")
                InfoKV("Primary ABI", metrics.primaryAbi)
                InfoKV("Default Launcher", if (metrics.isDefaultLauncher) "Yes (Active)" else "No")
                InfoKV("Supported Range", "Android 10 (API 29) – Android 16 (API 36)")
            }
        }
    }
}

@Composable
private fun InfoKV(key: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(key, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
        Text(value, color = MaterialTheme.colorScheme.onBackground, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
    }
}
