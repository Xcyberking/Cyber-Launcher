package com.cyberos.launcher.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SortByAlpha
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import com.cyberos.launcher.core.model.AppInfo
import com.cyberos.launcher.core.model.LauncherSettings
import com.cyberos.launcher.core.system.SystemActionsHelper
import com.cyberos.launcher.core.ui.ColorUtils
import com.cyberos.launcher.icons.CyberAppIcon
import com.cyberos.launcher.icons.IconPackManager

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppDrawerOverlay(
    visible: Boolean,
    apps: List<AppInfo>,
    customCategories: List<String>,
    customIconPaths: Map<String, String>,
    settings: LauncherSettings,
    fontFamily: FontFamily,
    iconPackManager: IconPackManager,
    badgeCounts: Map<String, Int> = emptyMap(),
    onDismiss: () -> Unit,
    onLaunchApp: (AppInfo) -> Unit,
    onAppLongPress: (AppInfo) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var showHiddenInDrawer by remember { mutableStateOf(settings.drawerShowHidden) }
    var ascending by remember(settings.drawerSortAscending) { mutableStateOf(settings.drawerSortAscending) }

    val accent = ColorUtils.parseHex(settings.accentHex)
    val surfaceColor = if (settings.drawerDarkSurface) Color(0xF0070B14) else Color(0xF5F8FAFC)
    val textColor = if (settings.drawerDarkSurface) Color.White else Color(0xFF0F172A)
    val subTextColor = if (settings.drawerDarkSurface) Color(0xFF94A3B8) else Color(0xFF475569)
    val cardBg = if (settings.drawerDarkSurface) Color(0xFF121926) else Color(0xFFE2E8F0)

    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically { it / 3 } + fadeIn(),
        exit = slideOutVertically { it / 3 } + fadeOut(),
        modifier = modifier
    ) {
        val visibleBase = remember(apps, showHiddenInDrawer, searchQuery, settings.hidePrivateFromSearch) {
            apps.filter { app ->
                val allowedByHidden = showHiddenInDrawer || !app.isHidden
                val allowedByPrivate = !app.isPrivate || (showHiddenInDrawer && !(settings.hidePrivateFromSearch && searchQuery.isNotBlank()))
                allowedByHidden && allowedByPrivate
            }
        }

        val categories = remember(visibleBase, customCategories, settings.drawerShowRecent) {
            buildList {
                add("All")
                if (settings.drawerShowRecent) {
                    add("Recent")
                    add("Frequent")
                }
                addAll(customCategories)
                visibleBase.map { it.displayCategory }.distinct().sorted().forEach { cat ->
                    if (cat !in this) add(cat)
                }
            }
        }

        val filteredApps = remember(visibleBase, searchQuery, selectedCategory, ascending) {
            val byCategory = when (selectedCategory) {
                "All" -> visibleBase
                "Recent" -> visibleBase.filter { it.lastLaunchedAt > 0L }.sortedByDescending { it.lastLaunchedAt }.take(12)
                "Frequent" -> visibleBase.filter { it.launchCount > 0 }.sortedByDescending { it.launchCount }.take(12)
                else -> visibleBase.filter { it.displayCategory.equals(selectedCategory, ignoreCase = true) }
            }
            val bySearch = if (searchQuery.isBlank()) {
                byCategory
            } else {
                val q = searchQuery.trim().lowercase()
                byCategory.filter {
                    it.displayLabel.lowercase().contains(q) ||
                        it.packageName.lowercase().contains(q) ||
                        it.displayCategory.lowercase().contains(q)
                }
            }
            if (selectedCategory == "Recent" || selectedCategory == "Frequent") {
                bySearch
            } else if (ascending) {
                bySearch.sortedBy { it.displayLabel.lowercase() }
            } else {
                bySearch.sortedByDescending { it.displayLabel.lowercase() }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(surfaceColor)
                .statusBarsPadding()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(10.dp))

            // Top handle + action bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "APP DRAWER",
                        color = accent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = fontFamily,
                        letterSpacing = 1.6.sp
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "${filteredApps.size}",
                        color = subTextColor,
                        fontSize = 12.sp,
                        fontFamily = fontFamily
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { ascending = !ascending }) {
                        Icon(Icons.Rounded.SortByAlpha, contentDescription = "Sort", tint = subTextColor)
                    }
                    IconButton(onClick = { showHiddenInDrawer = !showHiddenInDrawer }) {
                        Icon(
                            imageVector = if (showHiddenInDrawer) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                            contentDescription = "Toggle hidden apps",
                            tint = if (showHiddenInDrawer) accent else subTextColor
                        )
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Rounded.Settings, contentDescription = "Settings", tint = subTextColor)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Close", tint = textColor)
                    }
                }
            }

            // Search bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(cardBg)
                    .border(1.dp, accent.copy(alpha = 0.25f), RoundedCornerShape(18.dp))
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(10.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = "Search installed apps...",
                            color = subTextColor,
                            fontSize = 14.sp,
                            fontFamily = fontFamily
                        )
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        textStyle = TextStyle(color = textColor, fontSize = 14.sp, fontFamily = fontFamily),
                        cursorBrush = SolidColor(accent),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Rounded.Close, contentDescription = "Clear", tint = subTextColor, modifier = Modifier.size(18.dp))
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Category chips
            if (settings.drawerShowCategories) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 2.dp)
                ) {
                    items(categories) { cat ->
                        val selected = cat == selectedCategory
                        FilterChip(
                            selected = selected,
                            onClick = { selectedCategory = cat },
                            label = {
                                Text(
                                    text = cat,
                                    fontSize = 12.sp,
                                    fontFamily = fontFamily,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = accent,
                                selectedLabelColor = Color.White,
                                containerColor = cardBg,
                                labelColor = subTextColor
                            ),
                            border = null,
                            shape = RoundedCornerShape(14.dp)
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
            }

            // Web search helper when typing
            if (searchQuery.isNotBlank()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(accent.copy(alpha = 0.14f))
                        .clickable {
                            SystemActionsHelper.openWebSearch(context, searchQuery.trim())
                            onDismiss()
                        }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(28.dp).clip(CircleShape).background(accent),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Public, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "Search the web for \"${searchQuery.trim()}\"",
                        color = textColor,
                        fontSize = 13.sp,
                        fontFamily = fontFamily
                    )
                }
                Spacer(Modifier.height(8.dp))
            }

            // App Grid
            LazyVerticalGrid(
                columns = GridCells.Fixed(settings.drawerColumns.coerceIn(3, 6)),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(top = 8.dp, bottom = 36.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredApps, key = { it.componentKey }) { app ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .combinedClickable(
                                onClick = {
                                    onLaunchApp(app)
                                    onDismiss()
                                },
                                onLongClick = { onAppLongPress(app) }
                            )
                            .padding(vertical = 6.dp, horizontal = 4.dp)
                    ) {
                        CyberAppIcon(
                            app = app,
                            size = (settings.iconSizeDp * settings.iconScale).coerceIn(40f, 68f).dp,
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
                        if (settings.drawerShowLabels) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = app.displayLabel,
                                color = if (app.isHidden) subTextColor else textColor,
                                fontSize = (11.5f * settings.fontSizeScale).sp,
                                fontFamily = fontFamily,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}
