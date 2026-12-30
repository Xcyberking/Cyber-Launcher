package com.cyberos.launcher.settings

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FontDownload
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cyberos.launcher.core.apps.AppRepository
import com.cyberos.launcher.core.db.CyberLauncherDatabase
import com.cyberos.launcher.core.db.HomeItemEntity
import com.cyberos.launcher.core.model.BuiltInIconPackStyle
import com.cyberos.launcher.core.model.BuiltInWidgetType
import com.cyberos.launcher.core.model.ClockStyle
import com.cyberos.launcher.core.model.CyberThemeConfig
import com.cyberos.launcher.core.model.FontPreset
import com.cyberos.launcher.core.model.HomeItemType
import com.cyberos.launcher.core.model.IconShape
import com.cyberos.launcher.core.model.LauncherSettings
import com.cyberos.launcher.core.model.ThemeMode
import com.cyberos.launcher.core.model.WidgetStyleConfig
import com.cyberos.launcher.core.prefs.LauncherPreferencesRepository
import com.cyberos.launcher.core.system.SystemActionsHelper
import com.cyberos.launcher.core.ui.ColorUtils
import com.cyberos.launcher.fonts.FontManager
import com.cyberos.launcher.icons.CyberAppIcon
import com.cyberos.launcher.icons.IconPackManager
import com.cyberos.launcher.themes.ThemeCatalog
import com.cyberos.launcher.themes.ThemeRepository
import com.cyberos.launcher.wallpapers.WallpaperCatalog
import com.cyberos.launcher.wallpapers.WallpaperRepository
import com.cyberos.launcher.wallpapers.WallpaperRotationWorker
import com.cyberos.launcher.wallpapers.WallpaperTarget
import com.cyberos.launcher.widgets.CyberBuiltInWidgetCard
import com.cyberos.launcher.widgets.WidgetStyleParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ThemeStudioScreen(
    settings: LauncherSettings,
    database: CyberLauncherDatabase,
    prefs: LauncherPreferencesRepository,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val themeRepo = remember { ThemeRepository(database) }
    var allThemes by remember { mutableStateOf(ThemeCatalog.builtInThemes) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var showImportDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        allThemes = themeRepo.getAllThemes()
    }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 32.dp)) {
        item { StudioTopBar("Theme Studio", "AMOLED, Light, Dark, Gradient & Glass", onBack) }
        item {
            CyberSectionCard("Mode & Schedule") {
                SettingsChipRow(
                    title = "Theme Mode",
                    items = ThemeMode.entries,
                    selected = settings.themeMode,
                    labelOf = { it.label },
                    onSelect = { mode -> scope.launch { prefs.updateSettings { it.copy(themeMode = mode) } } }
                )
                if (settings.themeMode == ThemeMode.SCHEDULED) {
                    SettingsSliderRow(
                        title = "Auto Dark Starts",
                        valueLabel = "${settings.autoDarkStartHour}:00",
                        value = settings.autoDarkStartHour.toFloat(),
                        range = 16f..23f,
                        onValueChange = { h -> scope.launch { prefs.updateSettings { it.copy(autoDarkStartHour = h.toInt()) } } }
                    )
                    SettingsSliderRow(
                        title = "Auto Dark Ends",
                        valueLabel = "${settings.autoDarkEndHour}:00",
                        value = settings.autoDarkEndHour.toFloat(),
                        range = 4f..10f,
                        onValueChange = { h -> scope.launch { prefs.updateSettings { it.copy(autoDarkEndHour = h.toInt()) } } }
                    )
                }
            }
        }
        item {
            CyberSectionCard("Accent Color") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(ThemeCatalog.accentPalette) { hex ->
                        AccentColorSwatch(
                            hex = hex,
                            selected = settings.accentHex.equals(hex, ignoreCase = true),
                            onClick = { scope.launch { prefs.updateSettings { it.copy(accentHex = hex) } } }
                        )
                    }
                }
            }
        }
        item {
            CyberSectionCard("Theme Presets") {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    allThemes.chunked(2).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            row.forEach { theme ->
                                val active = settings.activeThemeId == theme.id
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(ColorUtils.parseHex(theme.surfaceHex))
                                        .border(
                                            if (active) 2.dp else 1.dp,
                                            if (active) ColorUtils.parseHex(theme.primaryHex) else Color.White.copy(alpha = 0.1f),
                                            RoundedCornerShape(18.dp)
                                        )
                                        .clickable {
                                            scope.launch {
                                                prefs.updateSettings {
                                                    it.copy(
                                                        activeThemeId = theme.id,
                                                        accentHex = theme.primaryHex,
                                                        themeMode = theme.mode
                                                    )
                                                }
                                            }
                                        }
                                        .padding(12.dp)
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Box(Modifier.size(18.dp).clip(CircleShape).background(ColorUtils.parseHex(theme.primaryHex)))
                                        Box(Modifier.size(18.dp).clip(CircleShape).background(ColorUtils.parseHex(theme.backgroundHex)))
                                        Box(Modifier.size(18.dp).clip(CircleShape).background(ColorUtils.parseHex(theme.secondaryHex)))
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        theme.name,
                                        color = ColorUtils.parseHex(theme.onBackgroundHex),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        maxLines = 1
                                    )
                                    Text(
                                        theme.mode.label,
                                        color = ColorUtils.parseHex(theme.onSurfaceHex),
                                        fontSize = 10.sp
                                    )
                                }
                            }
                            if (row.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
        item {
            CyberSectionCard("Create, Import & Export") {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(onClick = { showCreateDialog = true }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.Add, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Create")
                    }
                    OutlinedButton(onClick = { showImportDialog = true }, modifier = Modifier.weight(1f)) {
                        Text("Import JSON")
                    }
                    OutlinedButton(
                        onClick = {
                            val current = allThemes.firstOrNull { it.id == settings.activeThemeId } ?: ThemeCatalog.cyberBlue
                            val exported = themeRepo.exportThemeJson(current)
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cm.setPrimaryClip(ClipData.newPlainText("CyberTheme", exported))
                            Toast.makeText(context, "Theme JSON copied to clipboard", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text("Export") }
                }
            }
        }
    }

    if (showCreateDialog) {
        var name by remember { mutableStateOf("My Cyber Theme") }
        var primaryHex by remember { mutableStateOf(settings.accentHex) }
        var bgHex by remember { mutableStateOf("#000000") }
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Create Custom Theme") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Theme name") }, singleLine = true)
                    OutlinedTextField(value = primaryHex, onValueChange = { primaryHex = it }, label = { Text("Accent hex (#2563EB)") }, singleLine = true)
                    OutlinedTextField(value = bgHex, onValueChange = { bgHex = it }, label = { Text("Background hex (#000000)") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    val custom = CyberThemeConfig(
                        id = "custom_${System.currentTimeMillis()}",
                        name = name.ifBlank { "Custom" },
                        mode = if (ColorUtils.luminance(bgHex) < 0.45f) ThemeMode.DARK else ThemeMode.LIGHT,
                        primaryHex = primaryHex,
                        backgroundHex = bgHex,
                        surfaceHex = bgHex,
                        isBuiltIn = false
                    )
                    scope.launch {
                        themeRepo.saveCustomTheme(custom)
                        allThemes = themeRepo.getAllThemes()
                        prefs.updateSettings { it.copy(activeThemeId = custom.id, accentHex = custom.primaryHex) }
                    }
                    showCreateDialog = false
                }) { Text("Save & Apply") }
            },
            dismissButton = { TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") } }
        )
    }

    if (showImportDialog) {
        var raw by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            title = { Text("Import Theme JSON") },
            text = {
                OutlinedTextField(value = raw, onValueChange = { raw = it }, label = { Text("Paste exported theme JSON") }, minLines = 4)
            },
            confirmButton = {
                Button(onClick = {
                    themeRepo.importThemeJson(raw)
                        .onSuccess { theme ->
                            scope.launch {
                                themeRepo.saveCustomTheme(theme)
                                allThemes = themeRepo.getAllThemes()
                                prefs.updateSettings { it.copy(activeThemeId = theme.id, accentHex = theme.primaryHex) }
                                Toast.makeText(context, "Imported ${theme.name}", Toast.LENGTH_SHORT).show()
                            }
                            showImportDialog = false
                        }
                        .onFailure { Toast.makeText(context, "Invalid theme JSON: ${it.message}", Toast.LENGTH_SHORT).show() }
                }) { Text("Import") }
            },
            dismissButton = { TextButton(onClick = { showImportDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
fun IconStudioScreen(
    settings: LauncherSettings,
    appRepository: AppRepository,
    iconPackManager: IconPackManager,
    database: CyberLauncherDatabase,
    prefs: LauncherPreferencesRepository,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val apps by appRepository.apps.collectAsState()
    val overrides by database.appOverrideDao().observeAll().collectAsState(initial = emptyList())
    val customIconPaths = remember(overrides) {
        overrides.mapNotNull { ov -> ov.customIconPath?.let { ov.componentKey to it } }.toMap()
    }
    val iconPacks = remember { iconPackManager.discoverIconPacks() }
    var pickingAppKey by remember { mutableStateOf<String?>(null) }

    val galleryPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        val key = pickingAppKey
        if (uri != null && key != null) {
            scope.launch {
                iconPackManager.saveCustomAppIcon(key, uri)
                    .onSuccess { path ->
                        appRepository.updateOverride(key) { it.copy(customIconPath = path) }
                        Toast.makeText(context, "Custom app icon saved", Toast.LENGTH_SHORT).show()
                    }
                    .onFailure { Toast.makeText(context, "Failed: ${it.message}", Toast.LENGTH_SHORT).show() }
            }
        }
    }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 32.dp)) {
        item { StudioTopBar("Icon Studio", "Dark iOS, Rainbow, shapes, packs & badges", onBack) }
        item {
            CyberSectionCard("Built-In Icon Packs") {
                BuiltInIconPackStyle.entries.forEach { packStyle ->
                    val selected = settings.builtInIconPack == packStyle && settings.iconPackPackage.isBlank()
                    val previewApp = apps.firstOrNull()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                scope.launch {
                                    prefs.updateSettings {
                                        it.copy(builtInIconPack = packStyle, iconPackPackage = "")
                                    }
                                }
                            }
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            if (previewApp != null) {
                                CyberAppIcon(
                                    app = previewApp,
                                    size = 44.dp,
                                    iconShape = settings.iconShape,
                                    iconPackManager = iconPackManager,
                                    builtInStyle = packStyle,
                                    badgeCount = if (settings.showNotificationBadges && packStyle == BuiltInIconPackStyle.IOS_DARK_GLASS) 3 else 0
                                )
                                Spacer(Modifier.width(12.dp))
                            }
                            Column {
                                Text(packStyle.label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(packStyle.subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                            }
                        }
                        if (selected) Icon(Icons.Rounded.Check, null, tint = MaterialTheme.colorScheme.primary)
                    }
                }
                SettingsToggleRow(
                    title = "Live Notification Badges",
                    subtitle = "Show red unread counters on app icons",
                    checked = settings.showNotificationBadges,
                    onCheckedChange = { c -> scope.launch { prefs.updateSettings { it.copy(showNotificationBadges = c) } } }
                )
            }
        }
        item {
            CyberSectionCard("Icon Shape & Size") {
                SettingsChipRow(
                    title = "Icon Shape",
                    items = IconShape.entries,
                    selected = settings.iconShape,
                    labelOf = { it.label },
                    onSelect = { s -> scope.launch { prefs.updateSettings { it.copy(iconShape = s) } } }
                )
                SettingsSliderRow(
                    title = "Icon Size",
                    valueLabel = "${settings.iconSizeDp.toInt()} dp",
                    value = settings.iconSizeDp,
                    range = 40f..68f,
                    onValueChange = { v -> scope.launch { prefs.updateSettings { it.copy(iconSizeDp = v) } } }
                )
                SettingsSliderRow(
                    title = "Icon Spacing",
                    valueLabel = "${settings.iconSpacingDp.toInt()} dp",
                    value = settings.iconSpacingDp,
                    range = 2f..18f,
                    onValueChange = { v -> scope.launch { prefs.updateSettings { it.copy(iconSpacingDp = v) } } }
                )
                SettingsToggleRow(
                    title = "Show App Labels",
                    checked = settings.showLabels,
                    onCheckedChange = { c -> scope.launch { prefs.updateSettings { it.copy(showLabels = c) } } }
                )
            }
        }
        item {
            CyberSectionCard("Installed Icon Packs") {
                Row(
                    modifier = Modifier.fillMaxWidth().clickable {
                        iconPackManager.clearCachedPack()
                        scope.launch { prefs.updateSettings { it.copy(iconPackPackage = "") } }
                    }.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("System Default Icons", style = MaterialTheme.typography.titleSmall)
                    if (settings.iconPackPackage.isBlank()) Icon(Icons.Rounded.Check, null, tint = MaterialTheme.colorScheme.primary)
                }
                if (iconPacks.isEmpty()) {
                    Text(
                        "No third-party icon packs installed yet. Install any ADW/Nova-compatible icon pack to select it here.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                } else {
                    iconPacks.forEach { pack ->
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable {
                                iconPackManager.clearCachedPack()
                                scope.launch { prefs.updateSettings { it.copy(iconPackPackage = pack.packageName) } }
                            }.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(pack.label, style = MaterialTheme.typography.titleSmall)
                                Text(pack.packageName, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                            }
                            if (settings.iconPackPackage == pack.packageName) {
                                Icon(Icons.Rounded.Check, null, tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
                OutlinedButton(
                    onClick = {
                        scope.launch {
                            database.appOverrideDao().clearAllCustomIcons()
                            prefs.updateSettings { it.copy(iconPackPackage = "", iconShape = IconShape.SQUIRCLE, iconSizeDp = 54f) }
                            Toast.makeText(context, "Icons reset to default", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.fillMaxWidth().padding(14.dp)
                ) {
                    Icon(Icons.Rounded.Refresh, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Reset All Default Icons")
                }
            }
        }
        item {
            CyberSectionCard("Custom Individual App Icons") {
                apps.take(24).forEach { app ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable {
                            pickingAppKey = app.componentKey
                            galleryPicker.launch("image/*")
                        }.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CyberAppIcon(
                            app = app,
                            size = 42.dp,
                            iconShape = settings.iconShape,
                            iconPackManager = iconPackManager,
                            iconPackPackage = settings.iconPackPackage,
                            builtInStyle = settings.builtInIconPack,
                            customIconPath = customIconPaths[app.componentKey]
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(app.displayLabel, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("Tap to pick gallery icon", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                        }
                        Icon(Icons.Rounded.Image, null, tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

@Composable
fun FontStudioScreen(
    settings: LauncherSettings,
    prefs: LauncherPreferencesRepository,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val fontPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            scope.launch {
                FontManager.importFontFromUri(context, uri)
                    .onSuccess { path ->
                        prefs.updateSettings { it.copy(fontPreset = FontPreset.IMPORTED, importedFontPath = path) }
                        Toast.makeText(context, "Custom font imported & applied", Toast.LENGTH_SHORT).show()
                    }
                    .onFailure { Toast.makeText(context, it.message ?: "Invalid font", Toast.LENGTH_LONG).show() }
            }
        }
    }

    val previewFamily = remember(settings.fontPreset, settings.importedFontPath) {
        FontManager.resolveFontFamily(settings.fontPreset, settings.importedFontPath)
    }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 32.dp)) {
        item { StudioTopBar("Font Studio", "Launcher & widget typography engine", onBack) }
        item {
            HonestInfoBanner(
                "Font changes apply across CYBER OS Launcher and its built-in widgets. System-wide font replacement across other apps requires device/manufacturer theme engine support."
            )
        }
        item {
            CyberSectionCard("Live Preview") {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        "CYBER OS 2026",
                        fontFamily = previewFamily,
                        fontWeight = FontWeight(settings.fontWeight.coerceIn(300, 800)),
                        fontSize = (28f * settings.fontSizeScale).sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "The quick brown fox jumps over the lazy dog • 01:23:45",
                        fontFamily = previewFamily,
                        fontSize = (14f * settings.fontSizeScale).sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        item {
            CyberSectionCard("Launcher Font Style") {
                FontPreset.entries.forEach { preset ->
                    val selected = settings.fontPreset == preset
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable {
                            if (preset == FontPreset.IMPORTED && settings.importedFontPath.isBlank()) {
                                fontPicker.launch("*/*")
                            } else {
                                scope.launch { prefs.updateSettings { it.copy(fontPreset = preset) } }
                            }
                        }.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(preset.label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text(preset.description, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                        }
                        if (selected) Icon(Icons.Rounded.Check, null, tint = MaterialTheme.colorScheme.primary)
                    }
                }
                Button(
                    onClick = { fontPicker.launch("*/*") },
                    modifier = Modifier.fillMaxWidth().padding(14.dp)
                ) {
                    Icon(Icons.Rounded.FontDownload, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Import TTF / OTF Font File")
                }
            }
        }
        item {
            CyberSectionCard("Size, Weight & Widgets") {
                SettingsSliderRow(
                    title = "Font Size Scale",
                    valueLabel = "${(settings.fontSizeScale * 100).toInt()}%",
                    value = settings.fontSizeScale,
                    range = 0.85f..1.30f,
                    onValueChange = { v -> scope.launch { prefs.updateSettings { it.copy(fontSizeScale = v) } } }
                )
                SettingsSliderRow(
                    title = "Font Weight",
                    valueLabel = settings.fontWeight.toString(),
                    value = settings.fontWeight.toFloat(),
                    range = 300f..800f,
                    steps = 4,
                    onValueChange = { v -> scope.launch { prefs.updateSettings { it.copy(fontWeight = v.toInt()) } } }
                )
                SettingsChipRow(
                    title = "Widget Typography",
                    items = FontPreset.entries,
                    selected = settings.widgetFontPreset,
                    labelOf = { it.label },
                    onSelect = { p -> scope.launch { prefs.updateSettings { it.copy(widgetFontPreset = p) } } }
                )
            }
        }
    }
}

@Composable
fun WallpaperStudioScreen(
    settings: LauncherSettings,
    database: CyberLauncherDatabase,
    prefs: LauncherPreferencesRepository,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repo = remember { WallpaperRepository(context, database) }
    val entities by database.wallpaperDao().observeAll().collectAsState(initial = emptyList())
    var selectedTarget by remember { mutableStateOf(WallpaperTarget.BOTH) }
    var gradStart by remember { mutableStateOf("#020617") }
    var gradEnd by remember { mutableStateOf("#1D4ED8") }

    LaunchedEffect(Unit) {
        repo.ensureDefaultsSeeded()
    }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            scope.launch {
                repo.saveCustomPhoto(uri, "Photo ${System.currentTimeMillis() % 1000}")
                    .onSuccess { entity ->
                        repo.applyEntity(entity, selectedTarget, settings.wallpaperBlurRadius, settings.wallpaperBrightness)
                        Toast.makeText(context, "Custom photo applied to ${selectedTarget.label}", Toast.LENGTH_SHORT).show()
                    }
                    .onFailure { Toast.makeText(context, "Failed: ${it.message}", Toast.LENGTH_SHORT).show() }
            }
        }
    }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 32.dp)) {
        item { StudioTopBar("Wallpaper Studio", "HD procedural, live, gradient & photo wallpapers", onBack) }
        item {
            CyberSectionCard("Apply Target & Effects") {
                SettingsChipRow(
                    title = "Set Wallpaper For",
                    items = WallpaperTarget.entries,
                    selected = selectedTarget,
                    labelOf = { it.label },
                    onSelect = { selectedTarget = it }
                )
                SettingsSliderRow(
                    title = "Blur Radius",
                    valueLabel = "${settings.wallpaperBlurRadius.toInt()}",
                    value = settings.wallpaperBlurRadius,
                    range = 0f..25f,
                    onValueChange = { v -> scope.launch { prefs.updateSettings { it.copy(wallpaperBlurRadius = v) } } }
                )
                SettingsSliderRow(
                    title = "Brightness",
                    valueLabel = "${(settings.wallpaperBrightness * 100).toInt()}%",
                    value = settings.wallpaperBrightness,
                    range = 0.4f..1.4f,
                    onValueChange = { v -> scope.launch { prefs.updateSettings { it.copy(wallpaperBrightness = v) } } }
                )
                SettingsToggleRow(
                    title = "Auto-Rotate Wallpapers",
                    subtitle = "Rotates favorites using WorkManager every ${settings.wallpaperRotateIntervalHours}h",
                    checked = settings.wallpaperAutoRotate,
                    onCheckedChange = { enabled ->
                        scope.launch {
                            prefs.updateSettings { it.copy(wallpaperAutoRotate = enabled) }
                            WallpaperRotationWorker.schedule(context, enabled, settings.wallpaperRotateIntervalHours)
                        }
                    }
                )
                Row(modifier = Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { photoPicker.launch("image/*") }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.Image, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Custom Photo")
                    }
                    OutlinedButton(onClick = { SystemActionsHelper.openLiveWallpaperPicker(context) }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.Wallpaper, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Live Wallpaper")
                    }
                }
            }
        }
        item {
            CyberSectionCard("Gradient Creator") {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(72.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Brush.linearGradient(listOf(ColorUtils.parseHex(gradStart), ColorUtils.parseHex(gradEnd))))
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = gradStart, onValueChange = { gradStart = it }, label = { Text("Start hex") }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(value = gradEnd, onValueChange = { gradEnd = it }, label = { Text("End hex") }, modifier = Modifier.weight(1f), singleLine = true)
                    }
                    Button(
                        onClick = {
                            scope.launch {
                                val bmp = repo.renderGradientBitmap(gradStart, gradEnd, 135f, 1080, 2400, settings.wallpaperBlurRadius, settings.wallpaperBrightness)
                                repo.applyBitmap(bmp, selectedTarget)
                                repo.saveGradientPreset("Gradient $gradStart", gradStart, gradEnd)
                                Toast.makeText(context, "Gradient wallpaper applied!", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Generate & Apply Gradient") }
                }
            }
        }
        item {
            CyberSectionCard("Offline HD Collection (${entities.size})") {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    entities.chunked(2).forEach { pair ->
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            pair.forEach { entity ->
                                var thumb by remember(entity.id) { mutableStateOf<Bitmap?>(null) }
                                LaunchedEffect(entity.id) {
                                    thumb = withContext(Dispatchers.Default) {
                                        val preset = WallpaperCatalog.presets.firstOrNull { it.id == entity.id }
                                        if (preset != null) repo.renderProceduralBitmap(preset, 270, 520)
                                        else if (entity.type == "GRADIENT") repo.renderGradientBitmap(entity.primaryColorHex, entity.secondaryColorHex, 135f, 270, 520)
                                        else null
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(170.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(ColorUtils.parseHex(entity.primaryColorHex))
                                        .clickable {
                                            scope.launch {
                                                repo.applyEntity(entity, selectedTarget, settings.wallpaperBlurRadius, settings.wallpaperBrightness)
                                                    .onSuccess { Toast.makeText(context, "${entity.title} applied!", Toast.LENGTH_SHORT).show() }
                                                    .onFailure { Toast.makeText(context, "Error: ${it.message}", Toast.LENGTH_SHORT).show() }
                                            }
                                        }
                                ) {
                                    thumb?.let {
                                        Image(it.asImageBitmap(), entity.title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                                    }
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .align(Alignment.BottomCenter)
                                            .background(Color.Black.copy(alpha = 0.55f))
                                            .padding(horizontal = 10.dp, vertical = 6.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(entity.title, color = Color.White, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                        IconButton(
                                            onClick = { scope.launch { repo.toggleFavorite(entity.id, !entity.isFavorite) } },
                                            modifier = Modifier.size(22.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (entity.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                                contentDescription = "Favorite",
                                                tint = if (entity.isFavorite) Color(0xFFEF4444) else Color.White,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WidgetStudioScreen(
    settings: LauncherSettings,
    database: CyberLauncherDatabase,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val fontFamily = remember(settings.widgetFontPreset, settings.importedFontPath) {
        FontManager.resolveFontFamily(settings.widgetFontPreset, settings.importedFontPath)
    }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 32.dp)) {
        item { StudioTopBar("Widget Studio", "Live built-in & third-party Android widgets", onBack) }
        item {
            HonestInfoBanner(
                "Tap any widget below to add it directly to Page 1 of your actual home screen. For third-party Android AppWidgets, long-press empty space on Home → Widgets → Add Third-Party Android Widget."
            )
        }
        items(BuiltInWidgetType.entries) { wt ->
            CyberSectionCard(wt.title) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (wt.defaultSpanY == 1) 82.dp else 140.dp)
                        .padding(12.dp)
                ) {
                    CyberBuiltInWidgetCard(
                        type = wt,
                        style = WidgetStyleConfig(accentHex = settings.accentHex),
                        fontFamily = fontFamily
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(wt.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                    Spacer(Modifier.width(8.dp))
                    Button(onClick = {
                        scope.launch {
                            database.homeItemDao().insert(
                                HomeItemEntity(
                                    page = 0,
                                    cellX = 0,
                                    cellY = 0,
                                    spanX = wt.defaultSpanX.coerceAtMost(settings.gridColumns),
                                    spanY = wt.defaultSpanY.coerceAtMost(settings.gridRows),
                                    itemType = HomeItemType.BUILTIN_WIDGET.name,
                                    builtInWidgetType = wt.name,
                                    widgetStyleJson = WidgetStyleParser.encode(WidgetStyleConfig(accentHex = settings.accentHex))
                                )
                            )
                            Toast.makeText(context, "${wt.title} added to Home Screen", Toast.LENGTH_SHORT).show()
                        }
                    }) { Text("Add") }
                }
            }
        }
    }
}

@Composable
fun LockScreenStudioScreen(
    settings: LauncherSettings,
    prefs: LauncherPreferencesRepository,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val timeText = remember { SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()) }
    val dateText = remember { SimpleDateFormat("EEEE, dd MMMM", Locale.getDefault()).format(Date()) }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 32.dp)) {
        item { StudioTopBar("Lock Screen Studio", "Official Android lock screen integrations", onBack) }
        item {
            HonestInfoBanner(
                "Android's security model does not permit third-party launchers to replace the secure system keyguard. CYBER OS provides real lock screen wallpaper setup, style previews, and direct links to official manufacturer lock screen, notification, and shortcut settings."
            )
        }
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .height(220.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFF061126), Color(0xFF000000))))
                    .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f), RoundedCornerShape(28.dp)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Rounded.Lock, null, tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(18.dp))
                    Spacer(Modifier.height(8.dp))
                    Text(
                        timeText,
                        color = ColorUtils.parseHex(settings.lockClockColorHex, Color.White),
                        fontSize = 52.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (settings.lockShowDate) {
                        Text(dateText, color = Color.White.copy(alpha = 0.78f), fontSize = 13.sp)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(settings.lockClockStyle.label, color = MaterialTheme.colorScheme.primary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        item {
            CyberSectionCard("Clock Design") {
                SettingsChipRow(
                    title = "Clock Style",
                    items = ClockStyle.entries,
                    selected = settings.lockClockStyle,
                    labelOf = { it.label },
                    onSelect = { s -> scope.launch { prefs.updateSettings { it.copy(lockClockStyle = s) } } }
                )
                SettingsToggleRow(
                    title = "Show Date in Preview",
                    checked = settings.lockShowDate,
                    onCheckedChange = { c -> scope.launch { prefs.updateSettings { it.copy(lockShowDate = c) } } }
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(ThemeCatalog.accentPalette) { hex ->
                        AccentColorSwatch(hex, settings.lockClockColorHex.equals(hex, true)) {
                            scope.launch { prefs.updateSettings { it.copy(lockClockColorHex = hex) } }
                        }
                    }
                }
            }
        }
        item {
            CyberSectionCard("System Lock Screen Actions") {
                SettingsNavRow(Icons.Rounded.Lock, "System Lock Screen Settings", "Clocks, shortcuts, notifications & AOD") {
                    SystemActionsHelper.openLockScreenDisplaySettings(context)
                }
                SettingsNavRow(Icons.Rounded.Wallpaper, "Security & Screen Lock", "PIN, fingerprint, pattern & biometrics") {
                    SystemActionsHelper.openSecuritySettings(context)
                }
            }
        }
    }
}
