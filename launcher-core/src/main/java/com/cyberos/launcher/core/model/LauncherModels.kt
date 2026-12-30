package com.cyberos.launcher.core.model

import android.graphics.drawable.Drawable
import kotlinx.serialization.Serializable

@Serializable
enum class AppCategory(val label: String) {
    COMMUNICATION("Communication"),
    SOCIAL("Social"),
    MEDIA("Media & Video"),
    PRODUCTIVITY("Productivity"),
    GAMES("Games"),
    TOOLS("Tools & Utilities"),
    FINANCE("Finance"),
    SHOPPING("Shopping"),
    PHOTOGRAPHY("Photography"),
    SYSTEM("System"),
    CUSTOM("Custom"),
    OTHER("Other")
}

data class AppInfo(
    val packageName: String,
    val activityName: String,
    val label: String,
    val customLabel: String? = null,
    val icon: Drawable? = null,
    val category: AppCategory = AppCategory.OTHER,
    val customCategory: String? = null,
    val isSystemApp: Boolean = false,
    val isHidden: Boolean = false,
    val isPrivate: Boolean = false,
    val launchCount: Int = 0,
    val lastLaunchedAt: Long = 0L,
    val firstInstallTime: Long = 0L
) {
    val componentKey: String get() = "$packageName/$activityName"
    val displayLabel: String get() = customLabel?.takeIf { it.isNotBlank() } ?: label
    val displayCategory: String get() = customCategory?.takeIf { it.isNotBlank() } ?: category.label
}

data class AppShortcutInfo(
    val id: String,
    val packageName: String,
    val shortLabel: String,
    val longLabel: String,
    val icon: Drawable? = null
)

@Serializable
enum class HomeItemType {
    APP,
    FOLDER,
    SHORTCUT,
    BUILTIN_WIDGET,
    APP_WIDGET
}

@Serializable
enum class BuiltInIconPackStyle(val label: String, val subtitle: String) {
    SYSTEM("System Default", "Original app icons with custom shape"),
    IOS_DARK_GLASS("iOS Dark Glass", "Dark charcoal squircles with glass reflection & real glyphs"),
    RAINBOW_DARK("Dark Rainbow", "AMOLED black icons with vivid neon rainbow borders"),
    MONOCHROME("Minimal Mono", "Clean high-contrast monochrome vector glyphs"),
    PASTEL_GLASS("Pastel Glass", "Soft pastel frosted plates with crisp glyphs"),
    SAGE_MINT("Sage Mint", "Dark forest slate with mint green vector glyphs"),
    NEON_CYBER("Cyber Neon", "Black icons with glowing electric blue borders"),
    PURE_AMOLED("Pure AMOLED", "True #000000 black with razor-sharp white glyphs"),
    NOTHING_DOTS("Nothing Dots", "Monochrome dot-matrix minimal glyphs"),
    EMERALD_HEX("Emerald Hex", "Dark brushed charcoal with neon green accents"),
    SLATE_NEO("Slate Neumorphic", "Soft raised matte blue-grey 3D buttons"),
    MATTE_CARBON("Matte Carbon", "Deep carbon squircles with vivid crisp symbols")
}

@Serializable
enum class DockStyle(val label: String) {
    DARK_GLASS("Dark Glass"),
    FROSTED_LIGHT("Frosted Light"),
    NEON_PILL("Neon Pill"),
    AMOLED_FLAT("Pure AMOLED"),
    TRANSPARENT("Minimal Clear"),
    PASTEL_PILL("Pastel Pill")
}

@Serializable
enum class FolderStyle(val label: String) {
    DARK_GLASS("Dark Glass"),
    FROSTED_LIGHT("Frosted Light"),
    NEON_BORDER("Neon Border"),
    AMOLED_MINIMAL("Pure AMOLED"),
    PASTEL_SOFT("Pastel Soft")
}

@Serializable
enum class WidgetDesignStyle(val label: String) {
    DARK_GLASS("Dark Glass"),
    NEON_GLOW("Neon Glow"),
    AMOLED("AMOLED"),
    FROSTED_GLASS("Frosted Glass"),
    GRADIENT("Gradient"),
    MINIMAL("Minimal"),
    CYBER_DASHBOARD("Cyber Dashboard")
}

@Serializable
enum class SearchBarStyle(val label: String) {
    GLASS_PILL("Glass Pill"),
    NEON_OUTLINE("Neon Outline"),
    LIGHT_FROST("Light Frost"),
    AMOLED_FLAT("Pure AMOLED"),
    MINIMAL("Minimal")
}

@Serializable
enum class ThemeLayoutTemplate(val label: String) {
    CYBER_DASHBOARD("Cyber Dashboard"),
    IOS_DARK_GLASS("iOS Dark Glass"),
    MINIMAL_WHITE("Minimal White"),
    PASTEL_SOFT("Pastel Soft"),
    SAGE_BOTANICAL("Sage Botanical"),
    DARK_RAINBOW("Dark Rainbow"),
    NOTHING_DOTS("Nothing Dots"),
    EMERALD_HEX("Emerald Hex"),
    MATTE_GRAPHITE("Matte Graphite"),
    SLATE_NEUMORPHIC("Slate Neumorphic"),
    CARBON_DOT_MESH("Carbon Dot Mesh"),
    CLASSIC_GRID("Classic Grid")
}

@Serializable
enum class KeyboardThemeStyle(val label: String) {
    AMOLED_BLUE("AMOLED Blue"),
    RAINBOW_DARK("Dark Rainbow"),
    IOS_DARK("iOS Dark Glass"),
    SAGE_MINT("Sage Mint"),
    LIGHT_CLEAN("Pure White")
}

data class ActiveNotificationItem(
    val key: String,
    val packageName: String,
    val appName: String,
    val title: String,
    val text: String,
    val postTime: Long
)

@Serializable
enum class BuiltInWidgetType(val title: String, val defaultSpanX: Int, val defaultSpanY: Int, val description: String) {
    NEON_RING_CLOCK("Neon Ring Clock", 4, 2, "Glowing circular rainbow arc clock & date"),
    HEX_STEPS_GOAL("Steps Goal Bar", 4, 1, "Emerald steps counter with neon goal progress"),
    RED_DAYS_BAR("Days Left Bar", 4, 1, "Jet-black countdown pill with red progress bar"),
    WEEK_STRIP("Week Strip", 4, 1, "7-day horizontal strip with red today circle"),
    SQUARE_ANALOG_CLOCK("Square Analog", 2, 2, "True black square clock with red second hand"),
    DOT_MATRIX_BATTERY("Dot Battery", 2, 2, "LED dot-matrix battery percentage widget"),
    NEUMORPHIC_TOGGLES("Slate Toggles", 2, 2, "2x2 Wi-Fi, Bluetooth, Bell & Power pad"),
    DIGITAL_CLOCK("Digital Clock", 4, 2, "Minimal dot-matrix & geometric clock with date"),
    STACKED_CLOCK("Stacked Clock", 2, 2, "Bold vertical two-line HH / MM clock card"),
    ANALOG_CLOCK("Analog Clock", 2, 2, "Classic precision canvas analog dial"),
    FLIP_TIME_REMAINING("Flip Time Left", 4, 1, "Digital flip-clock boxes counting down today"),
    TODAY_LEFT("Today Left", 2, 2, "Live circular ring counting hours left today"),
    GRADIENT_BATTERY_PILL("Gradient Battery", 2, 2, "Vertical iridescent neon battery capsule"),
    POWER_GAUGE("Power Gauge", 2, 2, "Neumorphic charging ring & exact percent"),
    CAMERA_LENS_CARD("Camera Lens", 4, 1, "Glass camera lens card that opens Camera"),
    GLOW_MUSIC_CARD("Glow Music", 4, 2, "Neumorphic glowing player with rainbow bar"),
    COUNTDOWN("Countdown", 2, 2, "Birthday or event days-left tracker"),
    STEP_COUNTER("Steps Tracker", 2, 2, "Hardware step counter sensor card"),
    WEATHER("Weather Card", 4, 2, "Offline-ready weather status & city card"),
    CALENDAR("Calendar", 4, 2, "Date overview and compact monthly calendar"),
    BATTERY("Battery Gauge", 2, 2, "Live battery level, temperature & charging state"),
    MUSIC("Music Player", 4, 2, "Media playback controls & active session"),
    NOTIFICATIONS_BAR("Notifications", 4, 1, "Live active notification counter pill"),
    PHOTO("Photo Frame", 2, 2, "Custom gallery photo with rounded styling"),
    NOTES("Quick Notes", 4, 2, "Editable notes stored locally with Room"),
    SEARCH("Cyber Search", 4, 1, "Fast app search & web query pill"),
    DEVICE_INFO("Device Info", 4, 2, "Model, Android version, ABI & uptime"),
    RAM_STORAGE("RAM & Storage", 4, 2, "Live memory & storage utilization bars"),
    QUICK_SHORTCUTS("Quick Shortcuts", 4, 1, "Wi-Fi, Bluetooth, Torch, Camera & Settings")
}

@Serializable
enum class ThemeMode(val label: String) {
    LIGHT("Light"),
    DARK("Dark"),
    AMOLED("AMOLED"),
    SYSTEM("System"),
    SCHEDULED("Scheduled")
}

@Serializable
enum class IconShape(val label: String) {
    CIRCLE("Circle"),
    SQUIRCLE("Squircle"),
    ROUNDED_SQUARE("Rounded"),
    SQUARE("Square"),
    TEARDROP("Teardrop"),
    HEXAGON("Hexagon")
}

@Serializable
enum class PageTransition(val label: String) {
    SLIDE("Slide"),
    DEPTH("Depth"),
    CUBE("Cube"),
    ZOOM("Zoom"),
    FADE("Fade"),
    MINIMAL("Minimal")
}

@Serializable
enum class AnimationStyle(val label: String) {
    SMOOTH("Smooth"),
    CYBER("Cyber Crisp"),
    BOUNCY("Bouncy"),
    MINIMAL("Minimal")
}

@Serializable
enum class GestureAction(val label: String) {
    NONE("None"),
    OPEN_APP_DRAWER("Open App Drawer"),
    OPEN_NOTIFICATIONS("Expand Notifications"),
    OPEN_CONTROL_CENTER("Control Center"),
    LOCK_SCREEN("Lock Screen"),
    OPEN_EDIT_MODE("Home Edit Mode"),
    OPEN_SEARCH("Quick Search"),
    OPEN_SETTINGS("Launcher Settings"),
    OPEN_WALLPAPERS("Wallpaper Studio"),
    OPEN_WIDGETS("Widget Studio"),
    OPEN_CAMERA("Open Camera"),
    OPEN_POWER_MENU("Power Menu (Accessibility)")
}

@Serializable
enum class FontPreset(val label: String, val description: String, val sampleText: String = "Cyber OS") {
    CYBER_SANS("Cyber Sans", "Clean modern geometric sans-serif", "Cyber Sans"),
    ORBITRON("Orbitron Cyber", "Futuristic sci-fi HUD typography", "CYBER 2026"),
    PLAYFAIR("Playfair Serif", "Luxury editorial high-contrast serif", "Brighton Style"),
    PACIFICO("Pacifico Script", "Expressive brush cursive script", "Holiday Vibes"),
    DANCING_SCRIPT("Dancing Script", "Elegant flowing handwritten ink", "Black Swan"),
    FREDOKA("Fredoka Rounded", "Playful bubbly rounded glyph rhythm", "Bubbly Soft"),
    CINZEL("Cinzel Royal", "Classic engraved display capitals", "ROYAL OS"),
    JETBRAINS_MONO("JetBrains Mono", "Precision fixed-width hacker code", "12:30 [OS]"),
    SPACE_GROTESK("Space Grotesk", "Sharp contemporary UI grotesque", "Space UI"),
    RIGHTEOUS("Righteous Neon", "Bold geometric retro-future display", "NEON PULSE"),
    COMFORTAA("Comfortaa Soft", "Minimal airy circular sans-serif", "Minimal Soft"),
    DEFAULT("System Default", "Android device default typeface", "System Default"),
    SERIF("Editorial Serif", "Device classic serif typography", "Editorial"),
    MONO("Tech Monospace", "Device monospace font", "Monospace"),
    ROUNDED("Soft Rounded", "Balanced rounded feel", "Rounded"),
    IMPORTED("Custom Imported", "User-imported TTF or OTF font file", "Custom Font")
}

@Serializable
enum class ClockStyle(val label: String) {
    DIGITAL_MINIMAL("Digital Minimal"),
    DIGITAL_BOLD("Digital Bold Stack"),
    DIGITAL_MATRIX("Cyber Dot Matrix"),
    ANALOG_CLASSIC("Analog Classic"),
    ANALOG_RADAR("Analog Radar")
}

@Serializable
enum class WallpaperType {
    PROCEDURAL,
    GRADIENT,
    CUSTOM_PHOTO,
    LIVE
}

@Serializable
data class WidgetStyleConfig(
    val backgroundHex: String = "#CC0E131D",
    val accentHex: String = "#2563EB",
    val textHex: String = "#FFFFFF",
    val alpha: Float = 0.88f,
    val cornerRadiusDp: Float = 24f,
    val paddingDp: Float = 14f,
    val showBorder: Boolean = true,
    val customTitle: String = "",
    val photoUri: String = "",
    val weatherCity: String = "Local",
    val weatherTempC: String = "24",
    val weatherCondition: String = "Clear"
)

@Serializable
data class CyberThemeConfig(
    val id: String = "cyber_blue",
    val name: String = "Cyber Blue",
    val mode: ThemeMode = ThemeMode.AMOLED,
    val primaryHex: String = "#2563EB",
    val secondaryHex: String = "#60A5FA",
    val backgroundHex: String = "#000000",
    val surfaceHex: String = "#0D1117",
    val cardHex: String = "#141922",
    val onBackgroundHex: String = "#F8FAFC",
    val onSurfaceHex: String = "#CBD5E1",
    val borderHex: String = "#1E293B",
    val glassAlpha: Float = 0.78f,
    val isBuiltIn: Boolean = true,
    val useGradientBackground: Boolean = false,
    val gradientEndHex: String = "#0A192F"
)

@Serializable
data class LauncherSettings(
    // Home Screen
    val gridColumns: Int = 4,
    val gridRows: Int = 6,
    val dockColumns: Int = 4,
    val showDock: Boolean = true,
    val showDockBackground: Boolean = true,
    val iconSizeDp: Float = 54f,
    val iconSpacingDp: Float = 8f,
    val showLabels: Boolean = true,
    val infiniteScroll: Boolean = true,
    val pageTransition: PageTransition = PageTransition.SLIDE,
    val showStatusHeader: Boolean = true,
    val showPageIndicator: Boolean = true,
    val showSearchOnHome: Boolean = false,

    // App Drawer
    val drawerColumns: Int = 4,
    val drawerShowLabels: Boolean = true,
    val drawerShowCategories: Boolean = true,
    val drawerShowRecent: Boolean = true,
    val drawerShowHidden: Boolean = false,
    val drawerDarkSurface: Boolean = true,
    val drawerSortAscending: Boolean = true,

    // Theme
    val activeThemeId: String = "cyber_blue",
    val themeMode: ThemeMode = ThemeMode.AMOLED,
    val accentHex: String = "#2563EB",
    val autoDarkStartHour: Int = 19,
    val autoDarkEndHour: Int = 7,
    val dockStyle: DockStyle = DockStyle.DARK_GLASS,
    val folderStyle: FolderStyle = FolderStyle.DARK_GLASS,
    val widgetDesignStyle: WidgetDesignStyle = WidgetDesignStyle.DARK_GLASS,
    val searchBarStyle: SearchBarStyle = SearchBarStyle.GLASS_PILL,
    val badgeColorHex: String = "#EF4444",
    val dockBackgroundHex: String = "#0B111E",
    val folderBackgroundHex: String = "#141822",
    val widgetBackgroundHex: String = "#0E131D",
    val widgetBorderHex: String = "#33FFFFFF",
    val lineSpacingScale: Float = 1.0f,
    val useCustomGlyphIcons: Boolean = true,
    val favoriteThemeIdsJson: String = "[]",

    // Icons
    val iconShape: IconShape = IconShape.SQUIRCLE,
    val iconPackPackage: String = "",
    val builtInIconPack: BuiltInIconPackStyle = BuiltInIconPackStyle.IOS_DARK_GLASS,
    val customIconStyleId: String = "neumorphic_neon_ring",
    val iconScale: Float = 1.0f,
    val showNotificationBadges: Boolean = true,
    val enableDynamicIslandPill: Boolean = true,
    val keyboardTheme: KeyboardThemeStyle = KeyboardThemeStyle.AMOLED_BLUE,
    val countdownTitle: String = "Birthday",
    val countdownTargetDate: String = "2027-04-25",

    // Fonts
    val fontPreset: FontPreset = FontPreset.CYBER_SANS,
    val importedFontPath: String = "",
    val fontSizeScale: Float = 1.0f,
    val fontWeight: Int = 500,
    val widgetFontPreset: FontPreset = FontPreset.CYBER_SANS,

    // Wallpapers
    val wallpaperBlurRadius: Float = 0f,
    val wallpaperBrightness: Float = 1.0f,
    val wallpaperAutoRotate: Boolean = false,
    val wallpaperRotateIntervalHours: Int = 24,
    val liveWallpaperStyle: String = "cyber_grid",

    // Lock Screen Studio
    val lockClockStyle: ClockStyle = ClockStyle.DIGITAL_MINIMAL,
    val lockClockColorHex: String = "#FFFFFF",
    val lockShowDate: Boolean = true,
    val lockShowWeatherHint: Boolean = false,
    val lockShowShortcutLeft: String = "Phone",
    val lockShowShortcutRight: String = "Camera",

    // Gestures
    val doubleTapAction: GestureAction = GestureAction.LOCK_SCREEN,
    val swipeUpAction: GestureAction = GestureAction.OPEN_APP_DRAWER,
    val swipeDownAction: GestureAction = GestureAction.OPEN_NOTIFICATIONS,
    val twoFingerSwipeUpAction: GestureAction = GestureAction.OPEN_CONTROL_CENTER,
    val twoFingerSwipeDownAction: GestureAction = GestureAction.OPEN_SEARCH,
    val pinchAction: GestureAction = GestureAction.OPEN_EDIT_MODE,
    val longPressAction: GestureAction = GestureAction.OPEN_EDIT_MODE,
    val gestureAnimationEnabled: Boolean = true,

    // Animations
    val animationStyle: AnimationStyle = AnimationStyle.SMOOTH,
    val animationSpeed: Float = 1.0f,
    val appOpenAnimation: Boolean = true,
    val folderOpenAnimation: Boolean = true,
    val widgetTransitionAnimation: Boolean = true,
    val lowPerformanceMode: Boolean = false,
    val reducedMotion: Boolean = false,

    // Privacy
    val requireBiometricForPrivacy: Boolean = false,
    val requireBiometricForSettings: Boolean = false,
    val hidePrivateFromSearch: Boolean = true,

    // Onboarding
    val initialLayoutSeeded: Boolean = false
)

data class DeviceMetrics(
    val batteryLevel: Int,
    val isCharging: Boolean,
    val batteryTempC: Float,
    val ramUsedBytes: Long,
    val ramTotalBytes: Long,
    val storageUsedBytes: Long,
    val storageTotalBytes: Long,
    val model: String,
    val manufacturer: String,
    val androidVersion: String,
    val sdkInt: Int,
    val primaryAbi: String,
    val uptimeMillis: Long,
    val isDefaultLauncher: Boolean
) {
    val ramPercent: Float
        get() = if (ramTotalBytes > 0L) (ramUsedBytes.toFloat() / ramTotalBytes.toFloat()).coerceIn(0f, 1f) else 0f
    val storagePercent: Float
        get() = if (storageTotalBytes > 0L) (storageUsedBytes.toFloat() / storageTotalBytes.toFloat()).coerceIn(0f, 1f) else 0f
}
