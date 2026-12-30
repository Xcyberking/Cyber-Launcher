package com.cyberos.launcher.home

import android.graphics.BitmapFactory
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import com.cyberos.launcher.core.db.PinnedShortcutEntity
import com.cyberos.launcher.core.shortcuts.PinnedShortcutHelper
import com.cyberos.launcher.gestures.CyberNotificationListenerService
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.cyberos.launcher.core.apps.AppRepository
import com.cyberos.launcher.core.db.CyberLauncherDatabase
import com.cyberos.launcher.core.db.FolderEntity
import com.cyberos.launcher.core.db.HomeItemEntity
import com.cyberos.launcher.core.db.QuickNoteEntity
import com.cyberos.launcher.core.device.DeviceMetricsProvider
import com.cyberos.launcher.core.model.AppInfo
import com.cyberos.launcher.core.model.BuiltInWidgetType
import com.cyberos.launcher.core.model.HomeItemType
import com.cyberos.launcher.core.model.LauncherSettings
import com.cyberos.launcher.core.model.PageTransition
import com.cyberos.launcher.core.model.WidgetStyleConfig
import com.cyberos.launcher.core.ui.ColorUtils
import com.cyberos.launcher.fonts.FontManager
import com.cyberos.launcher.gestures.GestureActionDispatcher
import com.cyberos.launcher.icons.CyberAppIcon
import com.cyberos.launcher.icons.IconPackManager
import com.cyberos.launcher.widgets.CyberAppWidgetController
import com.cyberos.launcher.widgets.CyberBuiltInWidgetCard
import com.cyberos.launcher.widgets.RealAppWidgetContainer
import com.cyberos.launcher.widgets.WidgetStyleParser
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.absoluteValue

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CyberHomeScreen(
    appRepository: AppRepository,
    database: CyberLauncherDatabase,
    widgetController: CyberAppWidgetController,
    iconPackManager: IconPackManager,
    deviceMetricsProvider: DeviceMetricsProvider,
    settings: LauncherSettings,
    onOpenSettingsRoute: (String) -> Unit,
    onRequestAddSystemWidget: (page: Int) -> Unit,
    onRequestPickWidgetPhoto: (itemId: Long) -> Unit,
    externalCloseOverlaysSignal: Int = 0
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val accent = ColorUtils.parseHex(settings.accentHex)
    val fontFamily = remember(settings.fontPreset, settings.importedFontPath) {
        FontManager.resolveFontFamily(settings.fontPreset, settings.importedFontPath)
    }
    val widgetFontFamily = remember(settings.widgetFontPreset, settings.importedFontPath) {
        FontManager.resolveFontFamily(settings.widgetFontPreset, settings.importedFontPath)
    }

    val apps by appRepository.apps.collectAsState()
    val homeItems by database.homeItemDao().observeAll().collectAsState(initial = emptyList())
    val folders by database.folderDao().observeAll().collectAsState(initial = emptyList())
    val overrides by database.appOverrideDao().observeAll().collectAsState(initial = emptyList())
    val customCategories by database.customCategoryDao().observeAll().collectAsState(initial = emptyList())
    val notes by database.quickNoteDao().observeAll().collectAsState(initial = emptyList())
    val pinnedShortcuts by database.pinnedShortcutDao().observeAll().collectAsState(initial = emptyList())
    val badgeCounts by CyberNotificationListenerService.badgeCounts.collectAsState()
    val activeNotifications by CyberNotificationListenerService.notifications.collectAsState()
    var controlCenterTab by remember { mutableStateOf(0) }

    val customIconPaths = remember(overrides) {
        overrides.mapNotNull { ov -> ov.customIconPath?.let { ov.componentKey to it } }.toMap()
    }
    val appByKey = remember(apps) { apps.associateBy { it.componentKey } }
    val appByPkg = remember(apps) { apps.associateBy { it.packageName } }
    val folderById = remember(folders) { folders.associateBy { it.id } }
    val shortcutById = remember(pinnedShortcuts) { pinnedShortcuts.associateBy { it.id } }

    var showDrawer by remember { mutableStateOf(false) }
    var showEditMode by remember { mutableStateOf(false) }
    var showControlCenter by remember { mutableStateOf(false) }
    var showAddWidgetDialog by remember { mutableStateOf(false) }
    var selectedAppForMenu by remember { mutableStateOf<AppInfo?>(null) }
    var selectedHomeItemForMenu by remember { mutableStateOf<HomeItemEntity?>(null) }
    var renameAppTarget by remember { mutableStateOf<AppInfo?>(null) }
    var activeFolder by remember { mutableStateOf<FolderEntity?>(null) }
    var addToFolderTarget by remember { mutableStateOf<AppInfo?>(null) }
    var editWidgetTarget by remember { mutableStateOf<HomeItemEntity?>(null) }
    var editNoteTarget by remember { mutableStateOf<HomeItemEntity?>(null) }

    LaunchedEffect(externalCloseOverlaysSignal) {
        if (externalCloseOverlaysSignal > 0) {
            showDrawer = false
            showEditMode = false
            showControlCenter = false
            showAddWidgetDialog = false
            activeFolder = null
        }
    }

    val dockItems = remember(homeItems) {
        homeItems.filter { it.isInDock }.sortedBy { it.cellX }
    }
    val desktopItems = remember(homeItems) {
        homeItems.filter { !it.isInDock }
    }
    val maxPage = remember(desktopItems) {
        (desktopItems.maxOfOrNull { it.page } ?: 0).coerceAtLeast(1)
    }
    val pageCount = if (showEditMode) maxPage + 2 else maxPage + 1
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { pageCount.coerceAtLeast(2) })

    val dispatchGesture: (com.cyberos.launcher.core.model.GestureAction) -> Unit = { action ->
        GestureActionDispatcher.dispatch(
            context = context,
            action = action,
            onOpenAppDrawer = { showDrawer = true },
            onOpenControlCenter = { showControlCenter = true },
            onOpenEditMode = { showEditMode = true },
            onOpenSearch = { showDrawer = true },
            onOpenSettings = { onOpenSettingsRoute("dashboard") },
            onOpenWallpapers = { onOpenSettingsRoute("wallpapers") },
            onOpenWidgets = { showAddWidgetDialog = true }
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Vertical gesture wrapper on empty areas
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .pointerInput(settings.doubleTapAction, settings.longPressAction) {
                    detectTapGestures(
                        onDoubleTap = { dispatchGesture(settings.doubleTapAction) },
                        onLongPress = { dispatchGesture(settings.longPressAction) }
                    )
                }
                .pointerInput(settings.swipeUpAction, settings.swipeDownAction) {
                    var dragSum = 0f
                    detectVerticalDragGestures(
                        onDragStart = { dragSum = 0f },
                        onVerticalDrag = { _, dragAmount -> dragSum += dragAmount },
                        onDragEnd = {
                            if (dragSum < -110f) {
                                dispatchGesture(settings.swipeUpAction)
                            } else if (dragSum > 110f) {
                                dispatchGesture(settings.swipeDownAction)
                            }
                        }
                    )
                }
        ) {
            // Optional status header
            if (settings.showStatusHeader) {
                StatusHeaderBar(
                    accent = accent,
                    fontFamily = fontFamily,
                    deviceMetricsProvider = deviceMetricsProvider,
                    isEditMode = showEditMode,
                    notificationCount = if (settings.enableDynamicIslandPill) activeNotifications.size else 0,
                    onOpenNotifications = {
                        controlCenterTab = 1
                        showControlCenter = true
                    },
                    onOpenControlCenter = {
                        controlCenterTab = 0
                        showControlCenter = true
                    },
                    onExitEditMode = { showEditMode = false }
                )
            }

            // Multi-page Desktop Pager
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { pageIndex ->
                val pageOffset = (pagerState.currentPage - pageIndex) + pagerState.currentPageOffsetFraction
                val pageItems = desktopItems.filter { it.page == pageIndex }

                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .graphicsLayer {
                            if (!settings.reducedMotion && !settings.lowPerformanceMode) {
                                applyPageTransition(settings.pageTransition, pageOffset, this)
                            }
                        }
                ) {
                    val cols = settings.gridColumns.coerceIn(3, 6)
                    val rows = settings.gridRows.coerceIn(4, 8)
                    val cellW = maxWidth / cols
                    val cellH = maxHeight / rows

                    if (showEditMode) {
                        // Subtle edit grid guide
                        Column(modifier = Modifier.fillMaxSize()) {
                            repeat(rows) {
                                Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                                    repeat(cols) {
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxSize()
                                                .padding(2.dp)
                                                .border(
                                                    0.5.dp,
                                                    accent.copy(alpha = 0.22f),
                                                    RoundedCornerShape(12.dp)
                                                )
                                        )
                                    }
                                }
                            }
                        }
                    }

                    pageItems.forEach { item ->
                        val clampedX = item.cellX.coerceIn(0, (cols - 1).coerceAtLeast(0))
                        val clampedY = item.cellY.coerceIn(0, (rows - 1).coerceAtLeast(0))
                        val effSpanX = item.spanX.coerceIn(1, (cols - clampedX).coerceAtLeast(1))
                        val effSpanY = item.spanY.coerceIn(1, (rows - clampedY).coerceAtLeast(1))
                        val itemW = cellW * effSpanX
                        val itemH = cellH * effSpanY

                        Box(
                            modifier = Modifier
                                .offset(x = cellW * clampedX, y = cellH * clampedY)
                                .size(width = itemW, height = itemH)
                                .padding(if (showEditMode) 3.dp else (settings.iconSpacingDp / 2f).dp)
                        ) {
                            when (item.itemType) {
                                HomeItemType.APP.name -> {
                                    val app = item.packageName?.let { pkg ->
                                        appByKey["$pkg/${item.activityName.orEmpty()}"] ?: appByPkg[pkg]
                                    }
                                    if (app != null) {
                                        HomeAppTile(
                                            app = app,
                                            settings = settings,
                                            fontFamily = fontFamily,
                                            iconPackManager = iconPackManager,
                                            customIconPath = customIconPaths[app.componentKey],
                                            badgeCount = if (settings.showNotificationBadges) badgeCounts[app.packageName] ?: 0 else 0,
                                            accent = accent,
                                            isEditMode = showEditMode,
                                            onClick = {
                                                if (showEditMode) {
                                                    selectedHomeItemForMenu = item
                                                } else {
                                                    scope.launch { appRepository.launchApp(app, settings.appOpenAnimation) }
                                                }
                                            },
                                            onLongClick = {
                                                selectedHomeItemForMenu = item
                                                selectedAppForMenu = app
                                            }
                                        )
                                    }
                                }

                                HomeItemType.SHORTCUT.name -> {
                                    val shortcut = item.pinnedShortcutId?.let { shortcutById[it] }
                                    if (shortcut != null) {
                                        PinnedShortcutTile(
                                            shortcut = shortcut,
                                            settings = settings,
                                            fontFamily = fontFamily,
                                            accent = accent,
                                            isEditMode = showEditMode,
                                            onClick = {
                                                if (showEditMode) selectedHomeItemForMenu = item
                                                else PinnedShortcutHelper.launchShortcut(context, shortcut)
                                            },
                                            onLongClick = { selectedHomeItemForMenu = item }
                                        )
                                    }
                                }

                                HomeItemType.FOLDER.name -> {
                                    val folder = item.folderId?.let { folderById[it] }
                                    if (folder != null) {
                                        HomeFolderTile(
                                            folder = folder,
                                            appByKey = appByKey,
                                            settings = settings,
                                            fontFamily = fontFamily,
                                            iconPackManager = iconPackManager,
                                            customIconPaths = customIconPaths,
                                            accent = accent,
                                            onClick = { activeFolder = folder },
                                            onLongClick = { selectedHomeItemForMenu = item }
                                        )
                                    }
                                }

                                HomeItemType.BUILTIN_WIDGET.name -> {
                                    val widgetType = runCatching {
                                        BuiltInWidgetType.valueOf(item.builtInWidgetType ?: "")
                                    }.getOrNull()
                                    if (widgetType != null) {
                                        val style = WidgetStyleParser.parse(item.widgetStyleJson)
                                        val notePreview = notes.firstOrNull { it.widgetItemId == item.id }?.content
                                            ?: notes.firstOrNull()?.content
                                            ?: ""
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .combinedClickable(
                                                    onClick = {
                                                        if (showEditMode) editWidgetTarget = item
                                                    },
                                                    onLongClick = { editWidgetTarget = item }
                                                )
                                        ) {
                                            CyberBuiltInWidgetCard(
                                                type = widgetType,
                                                style = style,
                                                fontFamily = widgetFontFamily,
                                                notePreview = notePreview,
                                                countdownTitle = settings.countdownTitle,
                                                countdownDateIso = settings.countdownTargetDate,
                                                activeNotificationCount = activeNotifications.size,
                                                onSearchClick = { showDrawer = true },
                                                onNoteClick = { editNoteTarget = item },
                                                onNotificationsClick = {
                                                    controlCenterTab = 1
                                                    showControlCenter = true
                                                },
                                                onOpenSettings = { onOpenSettingsRoute("dashboard") },
                                                onToggleTorch = {
                                                    deviceMetricsProvider.toggleFlashlight()
                                                        .onFailure {
                                                            Toast.makeText(context, it.message ?: "Unavailable", Toast.LENGTH_SHORT).show()
                                                        }
                                                }
                                            )
                                            if (showEditMode) {
                                                WidgetEditBadge(
                                                    accent = accent,
                                                    onEdit = { editWidgetTarget = item },
                                                    onDelete = {
                                                        scope.launch { database.homeItemDao().delete(item) }
                                                    },
                                                    modifier = Modifier.align(Alignment.TopEnd)
                                                )
                                            }
                                        }
                                    }
                                }

                                HomeItemType.APP_WIDGET.name -> {
                                    val appWidgetId = item.appWidgetId ?: -1
                                    val style = WidgetStyleParser.parse(item.widgetStyleJson)
                                    if (appWidgetId >= 0) {
                                        Box(modifier = Modifier.fillMaxSize()) {
                                            RealAppWidgetContainer(
                                                widgetController = widgetController,
                                                appWidgetId = appWidgetId,
                                                style = style,
                                                widthDp = itemW.value.toInt().coerceAtLeast(60),
                                                heightDp = itemH.value.toInt().coerceAtLeast(60)
                                            )
                                            if (showEditMode) {
                                                WidgetEditBadge(
                                                    accent = accent,
                                                    onEdit = { editWidgetTarget = item },
                                                    onDelete = {
                                                        widgetController.deleteWidgetId(appWidgetId)
                                                        scope.launch { database.homeItemDao().delete(item) }
                                                    },
                                                    modifier = Modifier.align(Alignment.TopEnd)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Page indicator dots
            if (settings.showPageIndicator) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(pagerState.pageCount) { i ->
                        val active = pagerState.currentPage == i
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .height(6.dp)
                                .width(if (active) 20.dp else 6.dp)
                                .clip(CircleShape)
                                .background(if (active) accent else Color.White.copy(alpha = 0.35f))
                        )
                    }
                }
            }

            // Edit Mode Bar OR Custom Dock
            if (showEditMode) {
                EditModeToolbar(
                    accent = accent,
                    fontFamily = fontFamily,
                    onAddWidget = { showAddWidgetDialog = true },
                    onAddFolder = {
                        scope.launch {
                            val fid = database.folderDao().insert(FolderEntity(title = "Folder"))
                            database.homeItemDao().insert(
                                HomeItemEntity(
                                    page = pagerState.currentPage,
                                    cellX = 0,
                                    cellY = (settings.gridRows - 2).coerceAtLeast(0),
                                    spanX = 1,
                                    spanY = 1,
                                    itemType = HomeItemType.FOLDER.name,
                                    folderId = fid
                                )
                            )
                        }
                    },
                    onWallpapers = { onOpenSettingsRoute("wallpapers") },
                    onThemes = { onOpenSettingsRoute("themes") },
                    onSettings = { onOpenSettingsRoute("dashboard") },
                    onDone = { showEditMode = false }
                )
            } else if (settings.showDock) {
                HomeDockBar(
                    dockItems = dockItems,
                    appByKey = appByKey,
                    appByPkg = appByPkg,
                    settings = settings,
                    fontFamily = fontFamily,
                    iconPackManager = iconPackManager,
                    customIconPaths = customIconPaths,
                    badgeCounts = badgeCounts,
                    accent = accent,
                    onLaunchApp = { app ->
                        scope.launch { appRepository.launchApp(app, settings.appOpenAnimation) }
                    },
                    onLongPressApp = { item, app ->
                        selectedHomeItemForMenu = item
                        selectedAppForMenu = app
                    },
                    onOpenDrawer = { showDrawer = true }
                )
            }
        }

        // App Drawer Overlay
        AppDrawerOverlay(
            visible = showDrawer,
            apps = apps,
            customCategories = customCategories.map { it.name },
            customIconPaths = customIconPaths,
            settings = settings,
            fontFamily = fontFamily,
            iconPackManager = iconPackManager,
            badgeCounts = badgeCounts,
            onDismiss = { showDrawer = false },
            onLaunchApp = { app ->
                scope.launch { appRepository.launchApp(app, settings.appOpenAnimation) }
            },
            onAppLongPress = { app ->
                selectedHomeItemForMenu = null
                selectedAppForMenu = app
            },
            onOpenSettings = {
                showDrawer = false
                onOpenSettingsRoute("dashboard")
            }
        )
    }

    // Control Center Dialog
    if (showControlCenter) {
        ControlCenterDialog(
            accentColor = accent,
            fontFamily = fontFamily,
            deviceMetricsProvider = deviceMetricsProvider,
            initialTab = controlCenterTab,
            onDismiss = { showControlCenter = false },
            onOpenSettings = { onOpenSettingsRoute("control_center") }
        )
    }

    // Add Widget Dialog (Built-in + Real Third-Party AppWidgets)
    if (showAddWidgetDialog) {
        AddWidgetSheetDialog(
            accent = accent,
            fontFamily = fontFamily,
            onDismiss = { showAddWidgetDialog = false },
            onSelectBuiltIn = { type ->
                scope.launch {
                    database.homeItemDao().insert(
                        HomeItemEntity(
                            page = pagerState.currentPage,
                            cellX = 0,
                            cellY = 0,
                            spanX = type.defaultSpanX.coerceAtMost(settings.gridColumns),
                            spanY = type.defaultSpanY.coerceAtMost(settings.gridRows),
                            itemType = HomeItemType.BUILTIN_WIDGET.name,
                            builtInWidgetType = type.name,
                            widgetStyleJson = WidgetStyleParser.encode(
                                WidgetStyleConfig(accentHex = settings.accentHex)
                            )
                        )
                    )
                }
                showAddWidgetDialog = false
            },
            onOpenSystemWidgetPicker = {
                showAddWidgetDialog = false
                onRequestAddSystemWidget(pagerState.currentPage)
            }
        )
    }

    // App Long Press Menu (Real shortcuts + actions)
    selectedAppForMenu?.let { app ->
        val shortcuts = remember(app.packageName) { appRepository.getAppShortcuts(app) }
        val homeItem = selectedHomeItemForMenu
        AppActionsDialog(
            app = app,
            shortcuts = shortcuts,
            homeItem = homeItem,
            accent = accent,
            fontFamily = fontFamily,
            onDismiss = {
                selectedAppForMenu = null
                selectedHomeItemForMenu = null
            },
            onLaunchShortcut = { sc ->
                appRepository.launchShortcut(sc)
                selectedAppForMenu = null
            },
            onAddToHome = {
                scope.launch {
                    database.homeItemDao().insert(
                        HomeItemEntity(
                            page = pagerState.currentPage,
                            cellX = 0,
                            cellY = (settings.gridRows - 1).coerceAtLeast(0),
                            spanX = 1,
                            spanY = 1,
                            itemType = HomeItemType.APP.name,
                            packageName = app.packageName,
                            activityName = app.activityName
                        )
                    )
                    Toast.makeText(context, "${app.displayLabel} added to home", Toast.LENGTH_SHORT).show()
                }
                selectedAppForMenu = null
            },
            onAddToFolder = {
                addToFolderTarget = app
                selectedAppForMenu = null
            },
            onRename = {
                renameAppTarget = app
                selectedAppForMenu = null
            },
            onToggleHide = {
                scope.launch {
                    appRepository.updateOverride(app.componentKey) { it.copy(isHidden = !it.isHidden) }
                }
                selectedAppForMenu = null
            },
            onAppInfo = {
                appRepository.openAppInfo(app.packageName)
                selectedAppForMenu = null
            },
            onUninstall = {
                appRepository.requestUninstall(app.packageName)
                selectedAppForMenu = null
            },
            onRemoveFromHome = {
                homeItem?.let { item ->
                    scope.launch { database.homeItemDao().delete(item) }
                }
                selectedAppForMenu = null
                selectedHomeItemForMenu = null
            }
        )
    }

    // Rename app dialog
    renameAppTarget?.let { app ->
        var text by remember { mutableStateOf(app.displayLabel) }
        AlertDialog(
            onDismissRequest = { renameAppTarget = null },
            title = { Text("Custom App Label", fontFamily = fontFamily) },
            text = {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("Display name") },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    scope.launch {
                        appRepository.updateOverride(app.componentKey) {
                            it.copy(customLabel = text.trim().ifBlank { null })
                        }
                    }
                    renameAppTarget = null
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { renameAppTarget = null }) { Text("Cancel") }
            }
        )
    }

    // Add to Folder dialog
    addToFolderTarget?.let { app ->
        AlertDialog(
            onDismissRequest = { addToFolderTarget = null },
            title = { Text("Add to Folder", fontFamily = fontFamily) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    folders.forEach { folder ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    scope.launch {
                                        val keys = parseStringList(folder.memberKeysJson).toMutableList()
                                        if (app.componentKey !in keys) keys.add(app.componentKey)
                                        database.folderDao().update(folder.copy(memberKeysJson = Json.encodeToString(keys)))
                                    }
                                    addToFolderTarget = null
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Folder, contentDescription = null, tint = accent)
                            Spacer(Modifier.width(10.dp))
                            Text(folder.title, fontFamily = fontFamily)
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                val fid = database.folderDao().insert(
                                    FolderEntity(
                                        title = app.displayCategory,
                                        memberKeysJson = Json.encodeToString(listOf(app.componentKey))
                                    )
                                )
                                database.homeItemDao().insert(
                                    HomeItemEntity(
                                        page = pagerState.currentPage,
                                        cellX = 1,
                                        cellY = (settings.gridRows - 2).coerceAtLeast(0),
                                        spanX = 1,
                                        spanY = 1,
                                        itemType = HomeItemType.FOLDER.name,
                                        folderId = fid
                                    )
                                )
                            }
                            addToFolderTarget = null
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.CreateNewFolder, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("New Folder with ${app.displayLabel}")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { addToFolderTarget = null }) { Text("Close") }
            }
        )
    }

    // Folder Expanded Modal
    activeFolder?.let { folder ->
        val freshFolder = folderById[folder.id] ?: folder
        val keys = remember(freshFolder.memberKeysJson) { parseStringList(freshFolder.memberKeysJson) }
        var editingTitle by remember(freshFolder.title) { mutableStateOf(freshFolder.title) }
        Dialog(onDismissRequest = { activeFolder = null }) {
            Surface(shape = RoundedCornerShape(28.dp), color = Color(0xF50E1422)) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = editingTitle,
                            onValueChange = { editingTitle = it },
                            singleLine = true,
                            label = { Text("Folder Name") },
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = {
                            scope.launch {
                                database.folderDao().update(freshFolder.copy(title = editingTitle.ifBlank { "Folder" }))
                            }
                        }) {
                            Icon(Icons.Rounded.Check, contentDescription = "Save", tint = accent)
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    val folderApps = keys.mapNotNull { appByKey[it] }
                    if (folderApps.isEmpty()) {
                        Text(
                            "Empty folder. Long-press any app → Add to Folder.",
                            color = Color(0xFF94A3B8),
                            fontSize = 12.sp,
                            fontFamily = fontFamily
                        )
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(3),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.height(220.dp)
                        ) {
                            items(folderApps, key = { it.componentKey }) { app ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.clickable {
                                        activeFolder = null
                                        scope.launch { appRepository.launchApp(app, settings.appOpenAnimation) }
                                    }
                                ) {
                                    CyberAppIcon(
                                        app = app,
                                        size = 48.dp,
                                        iconShape = settings.iconShape,
                                        iconPackManager = iconPackManager,
                                        iconPackPackage = settings.iconPackPackage,
                                        customIconPath = customIconPaths[app.componentKey],
                                        accentColor = accent
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        app.displayLabel,
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        fontFamily = fontFamily
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        TextButton(onClick = {
                            scope.launch {
                                homeItems.filter { it.folderId == freshFolder.id }.forEach {
                                    database.homeItemDao().delete(it)
                                }
                                database.folderDao().deleteById(freshFolder.id)
                            }
                            activeFolder = null
                        }) {
                            Text("Delete Folder", color = Color(0xFFEF4444))
                        }
                        TextButton(onClick = { activeFolder = null }) { Text("Close") }
                    }
                }
            }
        }
    }

    // Move Home Item (Folder / App) simple controls when tapped in edit mode
    if (showEditMode && selectedHomeItemForMenu != null && selectedAppForMenu == null) {
        val item = selectedHomeItemForMenu!!
        MoveAndEditItemDialog(
            item = item,
            maxCols = settings.gridColumns,
            maxRows = settings.gridRows,
            onDismiss = { selectedHomeItemForMenu = null },
            onUpdate = { updated ->
                scope.launch { database.homeItemDao().update(updated) }
                selectedHomeItemForMenu = updated
            },
            onDelete = {
                scope.launch { database.homeItemDao().delete(item) }
                selectedHomeItemForMenu = null
            }
        )
    }

    // Widget Position, Size & Style Editor
    editWidgetTarget?.let { widgetItem ->
        WidgetCustomizeDialog(
            item = widgetItem,
            maxCols = settings.gridColumns,
            maxRows = settings.gridRows,
            accent = accent,
            fontFamily = fontFamily,
            onDismiss = { editWidgetTarget = null },
            onPickPhoto = { onRequestPickWidgetPhoto(widgetItem.id) },
            onSave = { updated ->
                scope.launch { database.homeItemDao().update(updated) }
                editWidgetTarget = null
            },
            onDelete = {
                widgetItem.appWidgetId?.let { widgetController.deleteWidgetId(it) }
                scope.launch { database.homeItemDao().delete(widgetItem) }
                editWidgetTarget = null
            }
        )
    }

    // Quick Note Widget Editor
    editNoteTarget?.let { noteItem ->
        val current = notes.firstOrNull { it.widgetItemId == noteItem.id }
        var text by remember(current?.content) { mutableStateOf(current?.content.orEmpty()) }
        AlertDialog(
            onDismissRequest = { editNoteTarget = null },
            title = { Text("Quick Note", fontFamily = fontFamily) },
            text = {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    placeholder = { Text("Write a reminder or cyber memo...") },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    scope.launch {
                        database.quickNoteDao().upsert(
                            QuickNoteEntity(
                                id = current?.id ?: 0L,
                                widgetItemId = noteItem.id,
                                content = text,
                                updatedAt = System.currentTimeMillis()
                            )
                        )
                    }
                    editNoteTarget = null
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { editNoteTarget = null }) { Text("Cancel") }
            }
        )
    }
}

private fun applyPageTransition(
    transition: PageTransition,
    pageOffset: Float,
    layer: androidx.compose.ui.graphics.GraphicsLayerScope
) {
    val abs = pageOffset.absoluteValue.coerceIn(0f, 1f)
    when (transition) {
        PageTransition.SLIDE -> Unit
        PageTransition.DEPTH -> {
            layer.alpha = 1f - abs * 0.45f
            val scale = 0.88f + (1f - abs) * 0.12f
            layer.scaleX = scale
            layer.scaleY = scale
        }
        PageTransition.ZOOM -> {
            val scale = 0.84f + (1f - abs) * 0.16f
            layer.scaleX = scale
            layer.scaleY = scale
            layer.alpha = 1f - abs * 0.35f
        }
        PageTransition.CUBE -> {
            layer.rotationY = pageOffset * -28f
            layer.cameraDistance = 12f * layer.density
        }
        PageTransition.FADE -> {
            layer.alpha = 1f - abs
        }
        PageTransition.MINIMAL -> {
            layer.alpha = 1f - abs * 0.25f
        }
    }
}

@Composable
private fun StatusHeaderBar(
    accent: Color,
    fontFamily: FontFamily,
    deviceMetricsProvider: DeviceMetricsProvider,
    isEditMode: Boolean,
    notificationCount: Int = 0,
    onOpenNotifications: () -> Unit = {},
    onOpenControlCenter: () -> Unit,
    onExitEditMode: () -> Unit
) {
    val metrics = remember { deviceMetricsProvider.readMetrics() }
    val dateLabel = remember { SimpleDateFormat("EEE, dd MMM", Locale.getDefault()).format(Date()).uppercase() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(accent))
            Spacer(Modifier.width(8.dp))
            Text(
                text = if (isEditMode) "EDIT MODE" else dateLabel,
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = fontFamily,
                letterSpacing = 1.2.sp
            )
        }
        // Subtle Dynamic Island Notification Pill
        if (!isEditMode && notificationCount > 0) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xE605070B))
                    .border(0.8.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
                    .clickable(onClick = onOpenNotifications)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(Color(0xFFEF4444)))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "$notificationCount alert${if (notificationCount > 1) "s" else ""}",
                    color = Color.White,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = fontFamily
                )
            }
        }
        if (isEditMode) {
            TextButton(onClick = onExitEditMode) {
                Text("Done", color = accent, fontWeight = FontWeight.Bold, fontFamily = fontFamily)
            }
        } else {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.Black.copy(alpha = 0.36f))
                    .border(0.75.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(14.dp))
                    .clickable(onClick = onOpenControlCenter)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.BatteryStd, contentDescription = null, tint = accent, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
                Text("${metrics.batteryLevel}%", color = Color.White, fontSize = 11.sp, fontFamily = fontFamily)
                Spacer(Modifier.width(6.dp))
                Icon(Icons.Rounded.Tune, contentDescription = "Control Center", tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(14.dp))
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PinnedShortcutTile(
    shortcut: PinnedShortcutEntity,
    settings: LauncherSettings,
    fontFamily: FontFamily,
    accent: Color,
    isEditMode: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val bmp = remember(shortcut.iconPath) {
        if (shortcut.iconPath.isNotBlank()) runCatching { BitmapFactory.decodeFile(shortcut.iconPath) }.getOrNull()
        else null
    }
    val shape = remember(settings.iconShape) { IconPackManager.shapeFor(settings.iconShape) }
    val size = (settings.iconSizeDp * settings.iconScale).coerceIn(38f, 68f).dp
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(16.dp))
            .then(if (isEditMode) Modifier.border(0.75.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(16.dp)) else Modifier)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(2.dp)
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(shape)
                .background(Color(0xFF141822))
                .border(1.dp, accent.copy(alpha = 0.45f), shape),
            contentAlignment = Alignment.Center
        ) {
            if (bmp != null) {
                Image(bmp.asImageBitmap(), shortcut.label, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            } else {
                Text(shortcut.label.take(2).uppercase(), color = accent, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
        if (settings.showLabels) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = shortcut.label,
                color = Color.White,
                fontSize = (11f * settings.fontSizeScale).sp,
                fontFamily = fontFamily,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HomeAppTile(
    app: AppInfo,
    settings: LauncherSettings,
    fontFamily: FontFamily,
    iconPackManager: IconPackManager,
    customIconPath: String?,
    badgeCount: Int = 0,
    accent: Color,
    isEditMode: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(16.dp))
            .then(if (isEditMode) Modifier.border(0.75.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(16.dp)) else Modifier)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(2.dp)
    ) {
        CyberAppIcon(
            app = app,
            size = (settings.iconSizeDp * settings.iconScale).coerceIn(38f, 68f).dp,
            iconShape = settings.iconShape,
            iconPackManager = iconPackManager,
            iconPackPackage = settings.iconPackPackage,
            builtInStyle = settings.builtInIconPack,
            customIconPath = customIconPath,
            badgeCount = badgeCount,
            badgeColor = ColorUtils.parseHex(settings.badgeColorHex, Color(0xFFEF4444)),
            useCustomGlyphIcons = settings.useCustomGlyphIcons,
            accentColor = accent
        )
        if (settings.showLabels) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = app.displayLabel,
                color = Color.White,
                fontSize = (11f * settings.fontSizeScale).sp,
                fontFamily = fontFamily,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HomeFolderTile(
    folder: FolderEntity,
    appByKey: Map<String, AppInfo>,
    settings: LauncherSettings,
    fontFamily: FontFamily,
    iconPackManager: IconPackManager,
    customIconPaths: Map<String, String>,
    accent: Color,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val members = remember(folder.memberKeysJson, appByKey) {
        parseStringList(folder.memberKeysJson).mapNotNull { appByKey[it] }.take(9)
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(16.dp))
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
    ) {
        val folderBg = ColorUtils.parseHex(settings.folderBackgroundHex, Color(0xFF1C1F26)).copy(
            alpha = when (settings.folderStyle) {
                com.cyberos.launcher.core.model.FolderStyle.FROSTED_LIGHT -> 0.85f
                com.cyberos.launcher.core.model.FolderStyle.AMOLED_MINIMAL -> 0.94f
                else -> 0.72f
            }
        )
        val folderBorder = when (settings.folderStyle) {
            com.cyberos.launcher.core.model.FolderStyle.NEON_BORDER -> accent.copy(alpha = 0.75f)
            com.cyberos.launcher.core.model.FolderStyle.FROSTED_LIGHT -> Color.White.copy(alpha = 0.75f)
            else -> Color.White.copy(alpha = 0.16f)
        }
        Box(
            modifier = Modifier
                .size((settings.iconSizeDp * settings.iconScale).coerceIn(44f, 68f).dp)
                .clip(RoundedCornerShape(18.dp))
                .background(folderBg)
                .border(1.dp, folderBorder, RoundedCornerShape(18.dp))
                .padding(5.dp),
            contentAlignment = Alignment.Center
        ) {
            if (members.isEmpty()) {
                Icon(Icons.Rounded.Folder, contentDescription = null, tint = accent, modifier = Modifier.size(26.dp))
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    members.chunked(3).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            row.forEach { app ->
                                CyberAppIcon(
                                    app = app,
                                    size = 13.dp,
                                    iconShape = settings.iconShape,
                                    iconPackManager = iconPackManager,
                                    iconPackPackage = settings.iconPackPackage,
                                    builtInStyle = settings.builtInIconPack,
                                    customIconPath = customIconPaths[app.componentKey],
                                    accentColor = accent
                                )
                            }
                        }
                    }
                }
            }
        }
        if (settings.showLabels) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = folder.title,
                color = Color.White,
                fontSize = (11f * settings.fontSizeScale).sp,
                fontFamily = fontFamily,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HomeDockBar(
    dockItems: List<HomeItemEntity>,
    appByKey: Map<String, AppInfo>,
    appByPkg: Map<String, AppInfo>,
    settings: LauncherSettings,
    fontFamily: FontFamily,
    iconPackManager: IconPackManager,
    customIconPaths: Map<String, String>,
    badgeCounts: Map<String, Int> = emptyMap(),
    accent: Color,
    onLaunchApp: (AppInfo) -> Unit,
    onLongPressApp: (HomeItemEntity, AppInfo) -> Unit,
    onOpenDrawer: () -> Unit
) {
    val dockBg = when (settings.dockStyle) {
        com.cyberos.launcher.core.model.DockStyle.TRANSPARENT -> Color.Transparent
        com.cyberos.launcher.core.model.DockStyle.FROSTED_LIGHT -> Color.White.copy(alpha = 0.82f)
        com.cyberos.launcher.core.model.DockStyle.PASTEL_PILL -> ColorUtils.parseHex(settings.dockBackgroundHex, Color(0xFFECEEFF)).copy(alpha = 0.88f)
        com.cyberos.launcher.core.model.DockStyle.AMOLED_FLAT -> Color.Black.copy(alpha = 0.94f)
        else -> ColorUtils.parseHex(settings.dockBackgroundHex, Color(0xFF0B111E)).copy(alpha = 0.78f)
    }
    val dockBorder = when (settings.dockStyle) {
        com.cyberos.launcher.core.model.DockStyle.TRANSPARENT -> Color.Transparent
        com.cyberos.launcher.core.model.DockStyle.NEON_PILL -> accent.copy(alpha = 0.75f)
        com.cyberos.launcher.core.model.DockStyle.FROSTED_LIGHT -> Color.White.copy(alpha = 0.85f)
        else -> Color.White.copy(alpha = 0.14f)
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(if (settings.showDockBackground) dockBg else Color.Transparent)
            .then(
                if (settings.showDockBackground && settings.dockStyle != com.cyberos.launcher.core.model.DockStyle.TRANSPARENT) {
                    Modifier.border(if (settings.dockStyle == com.cyberos.launcher.core.model.DockStyle.NEON_PILL) 1.5.dp else 1.dp, dockBorder, RoundedCornerShape(28.dp))
                } else Modifier
            )
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        dockItems.take(settings.dockColumns.coerceIn(3, 6)).forEach { item ->
            val app = item.packageName?.let { pkg ->
                appByKey["$pkg/${item.activityName.orEmpty()}"] ?: appByPkg[pkg]
            }
            if (app != null) {
                Box(
                    modifier = Modifier.combinedClickable(
                        onClick = { onLaunchApp(app) },
                        onLongClick = { onLongPressApp(item, app) }
                    )
                ) {
                    CyberAppIcon(
                        app = app,
                        size = (settings.iconSizeDp * 0.96f).coerceIn(42f, 58f).dp,
                        iconShape = settings.iconShape,
                        iconPackManager = iconPackManager,
                        iconPackPackage = settings.iconPackPackage,
                        builtInStyle = settings.builtInIconPack,
                        customIconPath = customIconPaths[app.componentKey],
                        badgeCount = if (settings.showNotificationBadges) badgeCounts[app.packageName] ?: 0 else 0,
                        badgeColor = ColorUtils.parseHex(settings.badgeColorHex, Color(0xFFEF4444)),
                        useCustomGlyphIcons = settings.useCustomGlyphIcons,
                        accentColor = accent
                    )
                }
            }
        }

        // App Drawer pill button
        Box(
            modifier = Modifier
                .size((settings.iconSizeDp * 0.90f).coerceIn(42f, 54f).dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.22f))
                .border(1.dp, accent.copy(alpha = 0.65f), CircleShape)
                .clickable(onClick = onOpenDrawer),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.Apps, contentDescription = "App Drawer", tint = Color.White, modifier = Modifier.size(24.dp))
        }
    }
}

@Composable
private fun EditModeToolbar(
    accent: Color,
    fontFamily: FontFamily,
    onAddWidget: () -> Unit,
    onAddFolder: () -> Unit,
    onWallpapers: () -> Unit,
    onThemes: () -> Unit,
    onSettings: () -> Unit,
    onDone: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Color(0xEB0B1220))
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(24.dp))
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        EditBarButton(Icons.Rounded.Widgets, "Widget", fontFamily, onAddWidget)
        EditBarButton(Icons.Rounded.CreateNewFolder, "Folder", fontFamily, onAddFolder)
        EditBarButton(Icons.Rounded.Wallpaper, "Wall", fontFamily, onWallpapers)
        EditBarButton(Icons.Rounded.Palette, "Theme", fontFamily, onThemes)
        EditBarButton(Icons.Rounded.Settings, "Prefs", fontFamily, onSettings)
        IconButton(
            onClick = onDone,
            modifier = Modifier.clip(CircleShape).background(accent)
        ) {
            Icon(Icons.Rounded.Check, contentDescription = "Done", tint = Color.White)
        }
    }
}

@Composable
private fun EditBarButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    fontFamily: FontFamily,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clip(RoundedCornerShape(12.dp)).clickable(onClick = onClick).padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(20.dp))
        Text(label, color = Color(0xFFCBD5E1), fontSize = 10.sp, fontFamily = fontFamily)
    }
}

@Composable
private fun WidgetEditBadge(
    accent: Color,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier.padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(
            modifier = Modifier.size(28.dp).clip(CircleShape).background(accent).clickable(onClick = onEdit),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.Edit, contentDescription = "Edit", tint = Color.White, modifier = Modifier.size(16.dp))
        }
        Box(
            modifier = Modifier.size(28.dp).clip(CircleShape).background(Color(0xFFEF4444)).clickable(onClick = onDelete),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.Delete, contentDescription = "Remove", tint = Color.White, modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
private fun AddWidgetSheetDialog(
    accent: Color,
    fontFamily: FontFamily,
    onDismiss: () -> Unit,
    onSelectBuiltIn: (BuiltInWidgetType) -> Unit,
    onOpenSystemWidgetPicker: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(26.dp), color = Color(0xF50E1422)) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("ADD WIDGET", color = accent, fontWeight = FontWeight.Bold, fontSize = 13.sp, letterSpacing = 1.4.sp, fontFamily = fontFamily)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
                    }
                }
                Button(
                    onClick = onOpenSystemWidgetPicker,
                    colors = ButtonDefaults.buttonColors(containerColor = accent),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Rounded.Widgets, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Add Third-Party Android Widget", fontFamily = fontFamily)
                }
                Spacer(Modifier.height(12.dp))
                Text("CYBER OS WIDGETS", color = Color(0xFF94A3B8), fontSize = 10.sp, letterSpacing = 1.2.sp, fontFamily = fontFamily)
                Spacer(Modifier.height(8.dp))
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.height(340.dp)
                ) {
                    items(BuiltInWidgetType.entries) { wt ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFF162033))
                                .clickable { onSelectBuiltIn(wt) }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(wt.title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, fontFamily = fontFamily)
                                Text(wt.description, color = Color(0xFF94A3B8), fontSize = 11.sp, fontFamily = fontFamily)
                            }
                            Text("${wt.defaultSpanX}×${wt.defaultSpanY}", color = accent, fontWeight = FontWeight.Bold, fontSize = 12.sp, fontFamily = fontFamily)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppActionsDialog(
    app: AppInfo,
    shortcuts: List<com.cyberos.launcher.core.model.AppShortcutInfo>,
    homeItem: HomeItemEntity?,
    accent: Color,
    fontFamily: FontFamily,
    onDismiss: () -> Unit,
    onLaunchShortcut: (com.cyberos.launcher.core.model.AppShortcutInfo) -> Unit,
    onAddToHome: () -> Unit,
    onAddToFolder: () -> Unit,
    onRename: () -> Unit,
    onToggleHide: () -> Unit,
    onAppInfo: () -> Unit,
    onUninstall: () -> Unit,
    onRemoveFromHome: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(24.dp), color = Color(0xF5111827)) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(app.displayLabel, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp, fontFamily = fontFamily)
                Text(app.packageName, color = Color(0xFF64748B), fontSize = 11.sp, fontFamily = fontFamily)
                Spacer(Modifier.height(6.dp))

                shortcuts.forEach { sc ->
                    ActionRow(Icons.Rounded.Add, sc.shortLabel.ifBlank { sc.longLabel }, accent, fontFamily) {
                        onLaunchShortcut(sc)
                    }
                }

                if (homeItem == null) {
                    ActionRow(Icons.Rounded.Add, "Add to Home Screen", Color.White, fontFamily, onAddToHome)
                }
                ActionRow(Icons.Rounded.CreateNewFolder, "Add to Folder", Color.White, fontFamily, onAddToFolder)
                ActionRow(Icons.Rounded.Edit, "Custom Label", Color.White, fontFamily, onRename)
                ActionRow(Icons.Rounded.VisibilityOff, if (app.isHidden) "Unhide App" else "Hide App", Color.White, fontFamily, onToggleHide)
                ActionRow(Icons.Rounded.Info, "App Info", Color.White, fontFamily, onAppInfo)
                if (homeItem != null) {
                    ActionRow(Icons.Rounded.DeleteOutline, "Remove from Home", Color(0xFFF59E0B), fontFamily, onRemoveFromHome)
                }
                if (!app.isSystemApp) {
                    ActionRow(Icons.Rounded.Delete, "Uninstall", Color(0xFFEF4444), fontFamily, onUninstall)
                }
            }
        }
    }
}

@Composable
private fun ActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    tint: Color,
    fontFamily: FontFamily,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Text(title, color = tint, fontSize = 14.sp, fontFamily = fontFamily)
    }
}

@Composable
private fun MoveAndEditItemDialog(
    item: HomeItemEntity,
    maxCols: Int,
    maxRows: Int,
    onDismiss: () -> Unit,
    onUpdate: (HomeItemEntity) -> Unit,
    onDelete: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Position Item") },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Page ${item.page + 1}  •  Cell (${item.cellX}, ${item.cellY})")
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    IconButton(onClick = { onUpdate(item.copy(cellY = (item.cellY - 1).coerceAtLeast(0))) }) {
                        Icon(Icons.Rounded.ArrowUpward, contentDescription = "Up")
                    }
                    IconButton(onClick = { onUpdate(item.copy(cellY = (item.cellY + 1).coerceAtMost(maxRows - 1))) }) {
                        Icon(Icons.Rounded.ArrowDownward, contentDescription = "Down")
                    }
                    IconButton(onClick = { onUpdate(item.copy(cellX = (item.cellX - 1).coerceAtLeast(0))) }) {
                        Icon(Icons.Rounded.ArrowBack, contentDescription = "Left")
                    }
                    IconButton(onClick = { onUpdate(item.copy(cellX = (item.cellX + 1).coerceAtMost(maxCols - 1))) }) {
                        Icon(Icons.Rounded.ArrowForward, contentDescription = "Right")
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { onUpdate(item.copy(page = (item.page - 1).coerceAtLeast(0))) }) {
                        Text("Prev Page")
                    }
                    OutlinedButton(onClick = { onUpdate(item.copy(page = item.page + 1)) }) {
                        Text("Next Page")
                    }
                }
            }
        },
        confirmButton = { Button(onClick = onDismiss) { Text("Done") } },
        dismissButton = {
            TextButton(onClick = onDelete) { Text("Remove", color = Color(0xFFEF4444)) }
        }
    )
}

@Composable
private fun WidgetCustomizeDialog(
    item: HomeItemEntity,
    maxCols: Int,
    maxRows: Int,
    accent: Color,
    fontFamily: FontFamily,
    onDismiss: () -> Unit,
    onPickPhoto: () -> Unit,
    onSave: (HomeItemEntity) -> Unit,
    onDelete: () -> Unit
) {
    val initialStyle = remember(item.widgetStyleJson) { WidgetStyleParser.parse(item.widgetStyleJson) }
    var spanX by remember { mutableStateOf(item.spanX) }
    var spanY by remember { mutableStateOf(item.spanY) }
    var page by remember { mutableStateOf(item.page) }
    var cellX by remember { mutableStateOf(item.cellX) }
    var cellY by remember { mutableStateOf(item.cellY) }
    var alpha by remember { mutableFloatStateOf(initialStyle.alpha) }
    var radius by remember { mutableFloatStateOf(initialStyle.cornerRadiusDp) }
    var paddingDp by remember { mutableFloatStateOf(initialStyle.paddingDp) }
    var weatherCity by remember { mutableStateOf(initialStyle.weatherCity) }
    var weatherTemp by remember { mutableStateOf(initialStyle.weatherTempC) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(24.dp), color = Color(0xF5111827)) {
            LazyColumn(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Text("CUSTOMIZE WIDGET", color = accent, fontWeight = FontWeight.Bold, fontSize = 13.sp, letterSpacing = 1.2.sp, fontFamily = fontFamily)
                }
                item {
                    Text("Size: ${spanX}×${spanY}   •   Position: P${page + 1} (${cellX},${cellY})", color = Color.White, fontSize = 12.sp, fontFamily = fontFamily)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { spanX = (spanX - 1).coerceAtLeast(1) }) { Text("-W") }
                        OutlinedButton(onClick = { spanX = (spanX + 1).coerceAtMost(maxCols) }) { Text("+W") }
                        OutlinedButton(onClick = { spanY = (spanY - 1).coerceAtLeast(1) }) { Text("-H") }
                        OutlinedButton(onClick = { spanY = (spanY + 1).coerceAtMost(maxRows) }) { Text("+H") }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconButton(onClick = { cellX = (cellX - 1).coerceAtLeast(0) }) { Icon(Icons.Rounded.ArrowBack, null, tint = Color.White) }
                        IconButton(onClick = { cellX = (cellX + 1).coerceAtMost((maxCols - 1).coerceAtLeast(0)) }) { Icon(Icons.Rounded.ArrowForward, null, tint = Color.White) }
                        IconButton(onClick = { cellY = (cellY - 1).coerceAtLeast(0) }) { Icon(Icons.Rounded.ArrowUpward, null, tint = Color.White) }
                        IconButton(onClick = { cellY = (cellY + 1).coerceAtMost((maxRows - 1).coerceAtLeast(0)) }) { Icon(Icons.Rounded.ArrowDownward, null, tint = Color.White) }
                        TextButton(onClick = { page = (page + 1).coerceAtMost(6) }) { Text("P+1") }
                    }
                }
                item {
                    Text("Opacity: ${(alpha * 100).toInt()}%", color = Color(0xFFCBD5E1), fontSize = 12.sp)
                    Slider(value = alpha, onValueChange = { alpha = it }, valueRange = 0.15f..1f)
                    Text("Corner Radius: ${radius.toInt()} dp", color = Color(0xFFCBD5E1), fontSize = 12.sp)
                    Slider(value = radius, onValueChange = { radius = it }, valueRange = 4f..36f)
                    Text("Padding: ${paddingDp.toInt()} dp", color = Color(0xFFCBD5E1), fontSize = 12.sp)
                    Slider(value = paddingDp, onValueChange = { paddingDp = it }, valueRange = 2f..24f)
                }
                if (item.builtInWidgetType == BuiltInWidgetType.PHOTO.name) {
                    item {
                        Button(onClick = onPickPhoto, modifier = Modifier.fillMaxWidth()) {
                            Text("Choose Photo from Gallery")
                        }
                    }
                }
                if (item.builtInWidgetType == BuiltInWidgetType.WEATHER.name) {
                    item {
                        OutlinedTextField(value = weatherCity, onValueChange = { weatherCity = it }, label = { Text("City") }, singleLine = true)
                        OutlinedTextField(value = weatherTemp, onValueChange = { weatherTemp = it }, label = { Text("Temp °C") }, singleLine = true)
                    }
                }
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        TextButton(onClick = onDelete) { Text("Remove", color = Color(0xFFEF4444)) }
                        Row {
                            TextButton(onClick = onDismiss) { Text("Cancel") }
                            Button(
                                onClick = {
                                    val newStyle = initialStyle.copy(
                                        alpha = alpha,
                                        cornerRadiusDp = radius,
                                        paddingDp = paddingDp,
                                        weatherCity = weatherCity,
                                        weatherTempC = weatherTemp
                                    )
                                    onSave(
                                        item.copy(
                                            page = page,
                                            cellX = cellX,
                                            cellY = cellY,
                                            spanX = spanX,
                                            spanY = spanY,
                                            widgetStyleJson = WidgetStyleParser.encode(newStyle)
                                        )
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = accent)
                            ) {
                                Text("Save")
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun parseStringList(raw: String): List<String> {
    return runCatching { Json.decodeFromString<List<String>>(raw) }.getOrDefault(emptyList())
}
