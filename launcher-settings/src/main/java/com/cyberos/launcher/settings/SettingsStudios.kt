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
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.text.style.TextAlign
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
import com.cyberos.launcher.icons.IconPackCatalog100
import com.cyberos.launcher.icons.IconPackManager
import androidx.compose.material.icons.rounded.Undo
import com.cyberos.launcher.themes.CompleteThemeSpec
import com.cyberos.launcher.themes.ThemeRegistry20
import com.cyberos.launcher.themes.ThemeCatalog
import androidx.compose.material.icons.rounded.Undo
import com.cyberos.launcher.themes.CompleteThemeSpec
import com.cyberos.launcher.themes.ThemeRegistry20
import com.cyberos.launcher.themes.ThemeCatalog100
import com.cyberos.launcher.themes.ThemeRepository
import com.cyberos.launcher.wallpapers.OnlineWallpaperCatalog
import com.cyberos.launcher.wallpapers.WallpaperCatalog
import com.cyberos.launcher.wallpapers.WallpaperCatalog100
import com.cyberos.launcher.wallpapers.WallpaperRepository
import com.cyberos.launcher.wallpapers.WallpaperRotationWorker
import com.cyberos.launcher.wallpapers.WallpaperTarget
import com.cyberos.launcher.widgets.CyberBuiltInWidgetCard
import com.cyberos.launcher.widgets.WidgetStyleParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class ThemeBundleMeta(
    val themeId: String,
    val wallpaperId: String,
    val iconPack: BuiltInIconPackStyle,
    val font: FontPreset,
    val clockLabel: String = "10:00",
    val tag: String = "COMPLETE"
)

private val completeThemeBundles = mapOf(
    "cosmic_space" to ThemeBundleMeta("cosmic_space", "cosmic_planets", BuiltInIconPackStyle.IOS_DARK_GLASS, FontPreset.SPACE_GROTESK, "10:00", "SPACE"),
    "ios_dark_glass" to ThemeBundleMeta("ios_dark_glass", "ios_obsidian_mist", BuiltInIconPackStyle.IOS_DARK_GLASS, FontPreset.CYBER_SANS, "03:36", "iOS"),
    "dark_rainbow" to ThemeBundleMeta("dark_rainbow", "dark_rainbow_prism", BuiltInIconPackStyle.RAINBOW_DARK, FontPreset.RIGHTEOUS, "12:30", "PRISM"),
    "sage_mint" to ThemeBundleMeta("sage_mint", "sage_botanical", BuiltInIconPackStyle.SAGE_MINT, FontPreset.COMFORTAA, "12:56", "BOTANIC"),
    "periwinkle_pastel" to ThemeBundleMeta("periwinkle_pastel", "periwinkle_aura", BuiltInIconPackStyle.PASTEL_GLASS, FontPreset.FREDOKA, "22:19", "PASTEL"),
    "cyber_blue" to ThemeBundleMeta("cyber_blue", "cyber_horizon", BuiltInIconPackStyle.NEON_CYBER, FontPreset.ORBITRON, "09:42", "CYBER"),
    "amoled_pure" to ThemeBundleMeta("amoled_pure", "pure_amoled_grid", BuiltInIconPackStyle.MONOCHROME, FontPreset.JETBRAINS_MONO, "00:00", "AMOLED"),
    "aurora_gradient" to ThemeBundleMeta("aurora_gradient", "deep_blue_wave", BuiltInIconPackStyle.NEON_CYBER, FontPreset.SPACE_GROTESK, "07:06", "WAVE"),
    "indigo_eclipse" to ThemeBundleMeta("dark_obsidian", "indigo_eclipse", BuiltInIconPackStyle.RAINBOW_DARK, FontPreset.CINZEL, "11:11", "ROYAL"),
    "white_minimal" to ThemeBundleMeta("white_minimal", "white_minimal_wp", BuiltInIconPackStyle.PASTEL_GLASS, FontPreset.COMFORTAA, "08:00", "MINIMAL"),
    "light_studio" to ThemeBundleMeta("light_studio", "white_minimal_wp", BuiltInIconPackStyle.SYSTEM, FontPreset.PLAYFAIR, "09:30", "LIGHT"),
    "black_carbon" to ThemeBundleMeta("black_carbon", "carbon_minimal", BuiltInIconPackStyle.MONOCHROME, FontPreset.ORBITRON, "23:59", "CARBON"),
    "cyber_glass" to ThemeBundleMeta("cyber_glass", "electric_matrix", BuiltInIconPackStyle.IOS_DARK_GLASS, FontPreset.JETBRAINS_MONO, "14:20", "GLASS")
)

@Composable
fun ThemeStudioScreen(
    settings: LauncherSettings,
    appRepository: AppRepository,
    database: CyberLauncherDatabase,
    prefs: LauncherPreferencesRepository,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val themeRepo = remember { ThemeRepository(database) }
    val wpRepo = remember { WallpaperRepository(context, database) }
    var selectedCategory by remember { mutableStateOf("All") }
    var rearrangeLayout by remember { mutableStateOf(true) }
    var applyWallpaper by remember { mutableStateOf(true) }
    var applyingId by remember { mutableStateOf<String?>(null) }
    var previewSpec by remember { mutableStateOf<CompleteThemeSpec?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var showImportDialog by remember { mutableStateOf(false) }
    var hasRollback by remember { mutableStateOf(ThemeApplicationEngine.hasSnapshot(context)) }
    val favoriteIds = remember(settings.favoriteThemeIdsJson) {
        runCatching { kotlinx.serialization.json.Json.decodeFromString<List<String>>(settings.favoriteThemeIdsJson) }
            .getOrDefault(emptyList())
    }

    val categories = remember { listOf("All", "Favorites") + ThemeRegistry20.all20.map { it.category }.distinct() }
    val displayed20 = remember(selectedCategory, favoriteIds) {
        when (selectedCategory) {
            "All" -> ThemeRegistry20.all20
            "Favorites" -> ThemeRegistry20.all20.filter { it.id in favoriteIds }
            else -> ThemeRegistry20.all20.filter { it.category.equals(selectedCategory, ignoreCase = true) }
        }
    }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 84.dp)) {
        item { StudioTopBar("Theme Engine (20 Complete)", "Transforms Home, Icons, Widgets, Dock & Fonts", onBack) }
        item {
            CyberSectionCard("Apply Options & Rollback") {
                SettingsToggleRow(
                    title = "Rearrange Home Screen Layout",
                    subtitle = "Keeps pinned Chrome shortcuts & third-party AppWidgets safe",
                    checked = rearrangeLayout,
                    onCheckedChange = { rearrangeLayout = it }
                )
                SettingsToggleRow(
                    title = "Apply Matching Wallpaper",
                    subtitle = "Updates Home & Lock wallpaper via WallpaperManager",
                    checked = applyWallpaper,
                    onCheckedChange = { applyWallpaper = it }
                )
                if (hasRollback) {
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                ThemeApplicationEngine.resetToPreviousTheme(context, database, prefs)
                                    .onSuccess {
                                        hasRollback = ThemeApplicationEngine.hasSnapshot(context)
                                        Toast.makeText(context, "Reverted to previous theme!", Toast.LENGTH_SHORT).show()
                                    }
                                    .onFailure { Toast.makeText(context, it.message ?: "Reset failed", Toast.LENGTH_SHORT).show() }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Icon(Icons.Rounded.Undo, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Reset to Previous Theme")
                    }
                }
            }
        }
        item {
            SettingsChipRow("Filter", categories, selectedCategory, { it }) { selectedCategory = it }
        }
        items(displayed20.chunked(2)) { row ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                row.forEach { spec ->
                    val theme = spec.config
                    val wpPreset = remember(spec.wallpaperId) { WallpaperCatalog100.findById(spec.wallpaperId) }
                    var previewBmp by remember(spec.id) { mutableStateOf<Bitmap?>(null) }
                    LaunchedEffect(spec.id) {
                        previewBmp = withContext(Dispatchers.Default) {
                            wpRepo.renderProceduralBitmap(wpPreset, 260, 460)
                        }
                    }
                    val active = settings.activeThemeId == spec.id
                    val isFav = spec.id in favoriteIds
                    val themeFont = remember(spec.fontPreset) { FontManager.resolveFontFamily(spec.fontPreset) }
                    val accentColor = ColorUtils.parseHex(theme.primaryHex)

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(282.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(ColorUtils.parseHex(theme.backgroundHex))
                            .border(
                                width = if (active) 2.5.dp else 1.dp,
                                color = if (active) accentColor else Color.White.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(24.dp)
                            )
                            .clickable { previewSpec = spec }
                    ) {
                        previewBmp?.let {
                            Image(it.asImageBitmap(), spec.name, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                        }
                        Box(
                            modifier = Modifier.fillMaxSize().background(
                                Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.30f), Color.Transparent, Color.Black.copy(alpha = 0.85f)))
                            )
                        )
                        // Favorite toggle
                        IconButton(
                            onClick = {
                                scope.launch {
                                    val updated = if (isFav) favoriteIds - spec.id else favoriteIds + spec.id
                                    prefs.updateSettings {
                                        it.copy(favoriteThemeIdsJson = kotlinx.serialization.json.Json.encodeToString(updated))
                                    }
                                }
                            },
                            modifier = Modifier.align(Alignment.TopStart).padding(4.dp).size(32.dp)
                        ) {
                            Icon(
                                if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = "Favorite",
                                tint = if (isFav) Color(0xFFEF4444) else Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        // Status pill
                        Box(
                            modifier = Modifier.align(Alignment.TopEnd).padding(10.dp).clip(RoundedCornerShape(10.dp))
                                .background(if (active) accentColor else Color.Black.copy(alpha = 0.6f)).padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(if (active) "ACTIVE" else spec.category.uppercase(), color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                        // Live clock preview
                        Column(
                            modifier = Modifier.align(Alignment.TopCenter).padding(top = 44.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("12:04", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold, fontFamily = themeFont)
                            Text(spec.layoutTemplate.label, color = Color.White.copy(alpha = 0.8f), fontSize = 9.sp, fontFamily = themeFont)
                        }
                        // Bottom info + 1-tap Apply
                        Column(modifier = Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(10.dp)) {
                            Text(spec.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${spec.iconPack.label} • ${spec.fontPreset.label}", color = Color.White.copy(alpha = 0.78f), fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Spacer(Modifier.height(6.dp))
                            Button(
                                enabled = applyingId == null,
                                onClick = {
                                    applyingId = spec.id
                                    scope.launch {
                                        ThemeApplicationEngine.applyCompleteTheme(
                                            context = context,
                                            spec = spec,
                                            database = database,
                                            prefs = prefs,
                                            appRepository = appRepository,
                                            rearrangeHomeLayout = rearrangeLayout,
                                            applyWallpaper = applyWallpaper
                                        ).onSuccess {
                                            hasRollback = true
                                            Toast.makeText(context, "${spec.name} applied! Press Home to see it.", Toast.LENGTH_LONG).show()
                                        }.onFailure {
                                            Toast.makeText(context, "Error: ${it.message}", Toast.LENGTH_LONG).show()
                                        }
                                        applyingId = null
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                                contentPadding = PaddingValues(vertical = 4.dp),
                                modifier = Modifier.fillMaxWidth().height(32.dp)
                            ) {
                                Text(if (applyingId == spec.id) "Applying..." else if (active) "Re-Apply" else "Apply Theme", fontSize = 11.sp, color = Color.White)
                            }
                        }
                    }
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
        item {
            CyberSectionCard("Create, Import & Export") {
                Row(modifier = Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { showCreateDialog = true }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.Add, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Save Mine")
                    }
                    OutlinedButton(onClick = { showImportDialog = true }, modifier = Modifier.weight(1f)) { Text("Import") }
                    OutlinedButton(
                        onClick = {
                            val current = ThemeRegistry20.findById(settings.activeThemeId)?.config ?: ThemeCatalog.cyberBlue
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cm.setPrimaryClip(ClipData.newPlainText("CyberTheme", themeRepo.exportThemeJson(current)))
                            Toast.makeText(context, "Theme JSON copied", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text("Export") }
                }
            }
        }
    }

    // Preview Modal Dialog
    previewSpec?.let { spec ->
        AlertDialog(
            onDismissRequest = { previewSpec = null },
            title = { Text(spec.name, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Category: ${spec.category}")
                    Text("Icon Pack: ${spec.iconPack.label} (${spec.iconShape.label})")
                    Text("Font: ${spec.fontPreset.label}")
                    Text("Widgets: ${spec.widgetDesignStyle.label}")
                    Text("Dock: ${spec.dockStyle.label}")
                    Text("Folders: ${spec.folderStyle.label}")
                    Text("Search Bar: ${spec.searchBarStyle.label}")
                    Text("Home Layout: ${spec.layoutTemplate.label}")
                }
            },
            confirmButton = {
                Button(onClick = {
                    val target = spec
                    previewSpec = null
                    scope.launch {
                        ThemeApplicationEngine.applyCompleteTheme(
                            context, target, database, prefs, appRepository, rearrangeLayout, applyWallpaper
                        ).onSuccess {
                            hasRollback = true
                            Toast.makeText(context, "${target.name} applied!", Toast.LENGTH_LONG).show()
                        }
                    }
                }) { Text("Apply Theme") }
            },
            dismissButton = { TextButton(onClick = { previewSpec = null }) { Text("Close") } }
        )
    }

    if (showCreateDialog) {
        var name by remember { mutableStateOf("My Cyber Theme") }
        var primaryHex by remember { mutableStateOf(settings.accentHex) }
        var bgHex by remember { mutableStateOf("#000000") }
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Save as My Theme") },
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
            text = { OutlinedTextField(value = raw, onValueChange = { raw = it }, label = { Text("Paste exported theme JSON") }, minLines = 4) },
            confirmButton = {
                Button(onClick = {
                    themeRepo.importThemeJson(raw)
                        .onSuccess { theme ->
                            scope.launch {
                                themeRepo.saveCustomTheme(theme)
                                prefs.updateSettings { it.copy(activeThemeId = theme.id, accentHex = theme.primaryHex) }
                                Toast.makeText(context, "Imported ${theme.name}", Toast.LENGTH_SHORT).show()
                            }
                            showImportDialog = false
                        }
                        .onFailure { Toast.makeText(context, "Invalid JSON: ${it.message}", Toast.LENGTH_SHORT).show() }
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

    var iconCategory by remember { mutableStateOf("All") }
    val filteredIconPacks = remember(iconCategory) {
        if (iconCategory == "All") IconPackCatalog100.all
        else IconPackCatalog100.all.filter { it.category.equals(iconCategory, ignoreCase = true) }
    }
    val activeStyleSpec = remember(settings.customIconStyleId) {
        IconPackCatalog100.findById(settings.customIconStyleId)
    }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 32.dp)) {
        item { StudioTopBar("Icon Studio (${IconPackCatalog100.all.size}+)", "Pin 3D/Clay/Gold icons to ANY launcher!", onBack) }
        item {
            HonestInfoBanner(
                "Tap any icon under 'Pin Styled Icon to Home' below to place it directly on your existing Vivo/Samsung/Xiaomi/Pixel launcher — NO need to change default launcher!"
            )
        }
        item {
            SettingsChipRow("Pack Style Categories", IconPackCatalog100.categories, iconCategory, { it }) { iconCategory = it }
        }
        items(filteredIconPacks.chunked(2)) { pair ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                pair.forEach { spec ->
                    val selected = settings.customIconStyleId == spec.id
                    val sampleApp = apps.firstOrNull()
                    val previewBmp = remember(spec.id, sampleApp?.componentKey) {
                        val src = sampleApp?.icon?.let { IconPackManager.drawableToBitmap(it) }
                        IconPackCatalog100.renderStyledIconBitmap(src, spec)
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(20.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .border(
                                if (selected) 2.dp else 1.dp,
                                if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                                RoundedCornerShape(20.dp)
                            )
                            .clickable {
                                scope.launch {
                                    prefs.updateSettings { it.copy(customIconStyleId = spec.id, iconPackPackage = "") }
                                }
                                Toast.makeText(context, "Icon style: ${spec.name}", Toast.LENGTH_SHORT).show()
                            }
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Image(previewBmp.asImageBitmap(), spec.name, modifier = Modifier.size(58.dp))
                        Spacer(Modifier.height(6.dp))
                        Text(spec.name, color = MaterialTheme.colorScheme.onBackground, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(if (selected) "✓ Active" else spec.category, color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 9.5.sp)
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
        item {
            CyberSectionCard("Pin Styled Icon to ANY Launcher (No Switch Needed!)") {
                apps.take(20).forEach { app ->
                    val srcBmp = remember(app.componentKey) { app.icon?.let { IconPackManager.drawableToBitmap(it) } }
                    val styledBmp = remember(app.componentKey, activeStyleSpec.id) {
                        IconPackCatalog100.renderStyledIconBitmap(srcBmp, activeStyleSpec)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(styledBmp.asImageBitmap(), app.displayLabel, modifier = Modifier.size(44.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(app.displayLabel, color = MaterialTheme.colorScheme.onBackground, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(activeStyleSpec.name, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                        }
                        Button(onClick = {
                            val ok = IconPackCatalog100.pinStyledAppToSystemLauncher(context, app, activeStyleSpec, srcBmp)
                            Toast.makeText(
                                context,
                                if (ok) "Confirm pin for ${app.displayLabel}!" else "Launcher does not support pinned shortcuts",
                                Toast.LENGTH_SHORT
                            ).show()
                        }) { Text("Pin", fontSize = 12.sp) }
                    }
                }
            }
        }
        item {
            CyberSectionCard("Built-In Icon Packs") {
                BuiltInIconPackStyle.entries.forEach { packStyle ->
                    val selected = settings.builtInIconPack == packStyle && settings.iconPackPackage.isBlank()
                    val previewApps = apps.take(3)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                scope.launch {
                                    prefs.updateSettings { it.copy(builtInIconPack = packStyle, iconPackPackage = "") }
                                }
                            }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(packStyle.label, color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(packStyle.subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                            Spacer(Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                previewApps.forEachIndexed { idx, app ->
                                    CyberAppIcon(
                                        app = app,
                                        size = 38.dp,
                                        iconShape = settings.iconShape,
                                        iconPackManager = iconPackManager,
                                        builtInStyle = packStyle,
                                        badgeCount = if (settings.showNotificationBadges && idx == 0 && packStyle == BuiltInIconPackStyle.IOS_DARK_GLASS) 3 else 0
                                    )
                                }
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
                SettingsChipRow("Icon Shape", IconShape.entries, settings.iconShape, { it.label }) { s ->
                    scope.launch { prefs.updateSettings { it.copy(iconShape = s) } }
                }
                SettingsSliderRow("Icon Size", "${settings.iconSizeDp.toInt()} dp", settings.iconSizeDp, 40f..68f) { v ->
                    scope.launch { prefs.updateSettings { it.copy(iconSizeDp = v) } }
                }
                SettingsSliderRow("Icon Spacing", "${settings.iconSpacingDp.toInt()} dp", settings.iconSpacingDp, 2f..18f) { v ->
                    scope.launch { prefs.updateSettings { it.copy(iconSpacingDp = v) } }
                }
                SettingsToggleRow("Show App Labels", checked = settings.showLabels) { c ->
                    scope.launch { prefs.updateSettings { it.copy(showLabels = c) } }
                }
            }
        }
        item {
            CyberSectionCard("Installed Third-Party Icon Packs") {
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
                                Text(pack.label, color = MaterialTheme.colorScheme.onBackground, style = MaterialTheme.typography.titleSmall)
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
                            prefs.updateSettings { it.copy(iconPackPackage = "", builtInIconPack = BuiltInIconPackStyle.IOS_DARK_GLASS, iconShape = IconShape.SQUIRCLE, iconSizeDp = 54f) }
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
                            Text(app.displayLabel, color = MaterialTheme.colorScheme.onBackground, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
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

    val galleryFonts = remember {
        listOf(
            FontPreset.ORBITRON,
            FontPreset.PLAYFAIR,
            FontPreset.PACIFICO,
            FontPreset.DANCING_SCRIPT,
            FontPreset.FREDOKA,
            FontPreset.CINZEL,
            FontPreset.JETBRAINS_MONO,
            FontPreset.SPACE_GROTESK,
            FontPreset.RIGHTEOUS,
            FontPreset.COMFORTAA,
            FontPreset.DEFAULT,
            FontPreset.IMPORTED
        )
    }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 32.dp)) {
        item { StudioTopBar("Font Store", "10 real bundled TTF fonts + custom import", onBack) }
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
                        "Active: ${settings.fontPreset.label} • 12:30:45",
                        fontFamily = previewFamily,
                        fontSize = (14f * settings.fontSizeScale).sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
        item {
            Text(
                text = "REAL FONT GALLERY",
                color = MaterialTheme.colorScheme.primary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.4.sp,
                modifier = Modifier.padding(start = 24.dp, top = 12.dp, bottom = 8.dp)
            )
        }
        items(galleryFonts.chunked(2)) { pair ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                pair.forEach { preset ->
                    val selected = settings.fontPreset == preset
                    val cardFont = remember(preset, settings.importedFontPath) {
                        FontManager.resolveFontFamily(preset, settings.importedFontPath)
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .height(106.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .border(
                                if (selected) 2.dp else 1.dp,
                                if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                                RoundedCornerShape(20.dp)
                            )
                            .clickable {
                                if (preset == FontPreset.IMPORTED && settings.importedFontPath.isBlank()) {
                                    fontPicker.launch("*/*")
                                } else {
                                    scope.launch {
                                        prefs.updateSettings { it.copy(fontPreset = preset, widgetFontPreset = preset) }
                                    }
                                    Toast.makeText(context, "Font applied: ${preset.label}", Toast.LENGTH_SHORT).show()
                                }
                            }
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = preset.sampleText,
                            fontFamily = cardFont,
                            fontSize = 20.sp,
                            color = MaterialTheme.colorScheme.onBackground,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = if (selected) "✓ ${preset.label}" else preset.label,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
        item {
            Button(
                onClick = { fontPicker.launch("*/*") },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Icon(Icons.Rounded.FontDownload, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Import Custom .TTF / .OTF Font")
            }
        }
        item {
            CyberSectionCard("Size, Weight & Notice") {
                SettingsSliderRow("Font Size Scale", "${(settings.fontSizeScale * 100).toInt()}%", settings.fontSizeScale, 0.85f..1.30f) { v ->
                    scope.launch { prefs.updateSettings { it.copy(fontSizeScale = v) } }
                }
                SettingsSliderRow("Font Weight", settings.fontWeight.toString(), settings.fontWeight.toFloat(), 300f..800f, 4) { v ->
                    scope.launch { prefs.updateSettings { it.copy(fontWeight = v.toInt()) } }
                }
            }
            HonestInfoBanner(
                "Fonts apply across CYBER OS Launcher, its App Drawer, Control Center, and all 17 built-in widgets. System-wide font replacement in other apps requires OEM theme support."
            )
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
    var selectedCategory by remember { mutableStateOf("All") }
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
                        Toast.makeText(context, "Applied to ${selectedTarget.label}", Toast.LENGTH_SHORT).show()
                    }
                    .onFailure { Toast.makeText(context, "Failed: ${it.message}", Toast.LENGTH_SHORT).show() }
            }
        }
    }

    val onlineItems = remember(selectedCategory) {
        if (selectedCategory == "All") OnlineWallpaperCatalog.items
        else OnlineWallpaperCatalog.items.filter { it.category.equals(selectedCategory, ignoreCase = true) }
    }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 32.dp)) {
        item { StudioTopBar("Wallpaper Store", "Real HD 4K photos, Cosmic Art & Live", onBack) }
        item {
            CyberSectionCard("Apply Target & Effects") {
                SettingsChipRow("Set Wallpaper For", WallpaperTarget.entries, selectedTarget, { it.label }) { selectedTarget = it }
                SettingsSliderRow("Blur Radius", "${settings.wallpaperBlurRadius.toInt()}", settings.wallpaperBlurRadius, 0f..25f) { v ->
                    scope.launch { prefs.updateSettings { it.copy(wallpaperBlurRadius = v) } }
                }
                SettingsSliderRow("Brightness", "${(settings.wallpaperBrightness * 100).toInt()}%", settings.wallpaperBrightness, 0.4f..1.4f) { v ->
                    scope.launch { prefs.updateSettings { it.copy(wallpaperBrightness = v) } }
                }
                SettingsToggleRow("Auto-Rotate Wallpapers", "Rotates favorites using WorkManager", settings.wallpaperAutoRotate) { enabled ->
                    scope.launch {
                        prefs.updateSettings { it.copy(wallpaperAutoRotate = enabled) }
                        WallpaperRotationWorker.schedule(context, enabled, settings.wallpaperRotateIntervalHours)
                    }
                }
                Row(modifier = Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { photoPicker.launch("image/*") }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.Image, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Gallery")
                    }
                    OutlinedButton(onClick = { SystemActionsHelper.openLiveWallpaperPicker(context) }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.Wallpaper, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Live")
                    }
                }
            }
        }
        item {
            SettingsChipRow("HD Photo Categories", OnlineWallpaperCatalog.categories, selectedCategory, { it }) {
                selectedCategory = it
            }
        }
        items(onlineItems.chunked(2)) { pair ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                pair.forEach { item ->
                    var thumb by remember(item.id) { mutableStateOf<Bitmap?>(null) }
                    LaunchedEffect(item.id) {
                        val cache = File(context.cacheDir, "wp_thumbs/${item.id}.jpg")
                        thumb = OnlineWallpaperCatalog.loadBitmap(item.thumbUrl, cache)
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(210.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(0xFF141925))
                            .clickable {
                                scope.launch {
                                    Toast.makeText(context, "Downloading HD ${item.title}...", Toast.LENGTH_SHORT).show()
                                    val fullFile = File(context.filesDir, "wallpapers/${item.id}.jpg")
                                    val bmp = OnlineWallpaperCatalog.loadBitmap(item.fullUrl, fullFile)
                                    if (bmp != null) {
                                        repo.applyBitmap(bmp, selectedTarget)
                                            .onSuccess { Toast.makeText(context, "${item.title} applied!", Toast.LENGTH_SHORT).show() }
                                            .onFailure { Toast.makeText(context, "Error: ${it.message}", Toast.LENGTH_SHORT).show() }
                                    } else {
                                        Toast.makeText(context, "No internet connection to fetch wallpaper", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }
                    ) {
                        thumb?.let {
                            Image(it.asImageBitmap(), item.title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.BottomCenter)
                                .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.78f))))
                                .padding(10.dp)
                        ) {
                            Text(item.title, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                            Text(item.category, color = Color(0xFF93C5FD), fontSize = 10.sp)
                        }
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
        item {
            CyberSectionCard("All 104+ Offline HD Wallpapers") {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    WallpaperCatalog100.allPresets.chunked(2).forEach { pair ->
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            pair.forEach { preset ->
                                var thumb by remember(preset.id) { mutableStateOf<Bitmap?>(null) }
                                LaunchedEffect(preset.id) {
                                    thumb = withContext(Dispatchers.Default) {
                                        repo.renderProceduralBitmap(preset, 240, 440)
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(160.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(ColorUtils.parseHex(preset.primaryHex))
                                        .clickable {
                                            scope.launch {
                                                repo.applyPreset(preset, selectedTarget, settings.wallpaperBlurRadius, settings.wallpaperBrightness)
                                                    .onSuccess { Toast.makeText(context, "${preset.title} applied!", Toast.LENGTH_SHORT).show() }
                                                    .onFailure { Toast.makeText(context, "Error: ${it.message}", Toast.LENGTH_SHORT).show() }
                                            }
                                        }
                                ) {
                                    thumb?.let {
                                        Image(it.asImageBitmap(), preset.title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                                    }
                                    Box(
                                        modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter)
                                            .background(Color.Black.copy(alpha = 0.56f)).padding(horizontal = 8.dp, vertical = 5.dp)
                                    ) {
                                        Text(preset.title, color = Color.White, fontSize = 10.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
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
                                Toast.makeText(context, "Gradient applied!", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Generate & Apply Gradient") }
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
        item { StudioTopBar("Widget Studio", "23 live built-in + 3 standalone launcher widgets", onBack) }
        item {
            HonestInfoBanner(
                "Tap Add to place any widget directly on your home screen. For third-party Android widgets, long-press empty space on Home → Widgets → Add Third-Party Android Widget."
            )
        }
        items(BuiltInWidgetType.entries) { wt ->
            CyberSectionCard(wt.title) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (wt.defaultSpanY == 1) 86.dp else 156.dp)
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
                "Android's security model does not permit third-party launchers to replace the secure system keyguard. CYBER OS provides real lock screen wallpaper setup, style previews, and direct links to official manufacturer lock screen settings."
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
                SettingsChipRow("Clock Style", ClockStyle.entries, settings.lockClockStyle, { it.label }) { s ->
                    scope.launch { prefs.updateSettings { it.copy(lockClockStyle = s) } }
                }
                SettingsToggleRow("Show Date in Preview", checked = settings.lockShowDate) { c ->
                    scope.launch { prefs.updateSettings { it.copy(lockShowDate = c) } }
                }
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
