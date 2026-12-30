# CYBER OS LAUNCHER

<p align="center">
  <img src="website/assets/cyber-hero-banner.svg" alt="CYBER OS LAUNCHER Hero Banner" width="100%" />
</p>

<p align="center">
  <a href="https://xcyberking.github.io/Cyber-Launcher/"><img src="https://img.shields.io/badge/Website-Live%20Preview-2563EB?style=for-the-badge" alt="Live Website" /></a>
  <a href="https://github.com/Xcyberking/Cyber-Launcher/releases/download/v1.0.0/cyber-os-launcher-release.apk"><img src="https://img.shields.io/badge/Download-APK%20v1.0.0%20(5.6%20MB)-059669?style=for-the-badge" alt="Download Release APK" /></a>
  <a href="https://github.com/Xcyberking/Cyber-Launcher/actions/workflows/build.yml"><img src="https://img.shields.io/github/actions/workflow/status/Xcyberking/Cyber-Launcher/build.yml?style=for-the-badge&label=CI%20Build" alt="Android CI" /></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-blue?style=for-the-badge" alt="License: MIT" /></a>
</p>

**CYBER OS LAUNCHER** is a modern, open-source, native Android home screen launcher built with **Kotlin**, **Jetpack Compose**, **Material 3**, **Room**, **DataStore**, **WorkManager**, and official Android Launcher / AppWidget APIs.

- **Official Website:** [https://xcyberking.github.io/Cyber-Launcher/](https://xcyberking.github.io/Cyber-Launcher/)
- **Direct Release APK (5.6 MB):** [cyber-os-launcher-release.apk](https://github.com/Xcyberking/Cyber-Launcher/releases/download/v1.0.0/cyber-os-launcher-release.apk)
- **All Downloads (APK / Debug / AAB):** [GitHub Releases](https://github.com/Xcyberking/Cyber-Launcher/releases/tag/v1.0.0)

Designed with a minimalist, high-contrast visual identity inspired by clean geometric Android interfaces — **Premium Blue**, **Pure White**, and **Deep AMOLED Black** — without copying any proprietary assets.

## Feature Preview

| Widget Studio | Design Studios | Drawer, Control & Privacy |
| :---: | :---: | :---: |
| <img src="website/assets/feature-home-widgets.svg" alt="Widget Studio" width="100%" /> | <img src="website/assets/feature-studios.svg" alt="Design Studios" width="100%" /> | <img src="website/assets/feature-drawer-privacy.svg" alt="Drawer, Control & Privacy" width="100%" /> |

---

## Key Features

- **Real Native Home Launcher** (`CATEGORY_HOME` / `CATEGORY_DEFAULT`): selectable as the device default launcher across Android 10 (API 29) through Android 16 (API 36).
- **Multi-Page Home Screen**: customizable grid (3–6 cols × 4–8 rows), custom glass dock, folders, drag/position edit mode, custom labels, hidden apps, real `LauncherApps` shortcuts, customizable status header, and 6 page transitions (Slide, Depth, Cube, Zoom, Fade, Minimal).
- **Advanced Widget Studio**:
  - Real **Android `AppWidgetHost` + `AppWidgetManager`** support for third-party widgets (bind flow, configure activity, resize, style wrapper, removal).
  - **12 built-in live Cyber OS widgets**: Digital Clock, Analog Clock, Weather Card (offline-ready), Calendar, Battery Gauge, Music Player, Photo Frame, Quick Notes (Room-backed), Cyber Search, Device Info, RAM & Storage, and Quick Shortcuts.
- **Theme Studio**: Cyber Blue, Pure AMOLED, Obsidian Dark, White Minimal, Light Studio, Carbon Black, Deep Blue Gradient, Glassmorphism, custom theme creator, JSON import/export, accent swatches, and scheduled auto-dark mode.
- **Icon Studio**: Third-party ADW/Nova/GO icon pack discovery & `appfilter.xml` parsing, 6 custom shapes (Circle, Squircle, Rounded, Square, Teardrop, Hexagon), size/spacing sliders, custom gallery image per-app icon override, and reset defaults.
- **Font Studio**: Built-in curated typography presets + real `.ttf`/`.otf` import via Storage Access Framework, size & weight sliders, and separate widget font selection. *(Launcher & widget typography only; system-wide font replacement depends on OEM support.)*
- **Wallpaper Studio**: Offline procedural HD wallpaper generator, custom gradient creator, gallery photo wallpapers with blur & brightness controls, `WallpaperManager` Home/Lock/Both targeting, favorites, `WorkManager` auto-rotation, and **CYBER OS Live Horizon** animated `WallpaperService`.
- **Lock Screen Studio**: Honest Android-API-compliant preview & clock styling, lock screen wallpaper application, and quick links to official system Lock Screen / Security / AOD settings.
- **App Drawer**: All installed apps via `LauncherApps`/`PackageManager`, live search + web search shortcut, alphabetical sorting, Recent & Frequent tabs, auto + custom categories, hidden apps toggle, and customizable column grid.
- **Gestures & Accessibility**: Swipe up/down, double-tap, and long-press actions powered by optional `CyberAccessibilityService` (Lock Screen, Expand Notifications, Power Menu).
- **System Control Center**: Real Wi-Fi panel, Bluetooth, Airplane mode, Display/Brightness, Volume panel, Flashlight (`CameraManager.setTorchMode`), Battery, Storage, Device Info, App settings, Lock & Power Menu shortcuts.
- **Privacy Center**: Hidden/private apps management, optional `BiometricPrompt` lock, zero ads/trackers, offline-first operation.
- **Animation Engine**: Smooth, Cyber Crisp, Bouncy, Minimal styles, speed multiplier, Low-Performance Mode, and Reduced Motion Mode.
- **Backup & Restore**: Local JSON export/import via Storage Access Framework covering layout, folders, widget configs, themes, icon/font/gesture preferences, and quick notes.

---

## Modular Architecture

```
Cyber-Launcher/
├── app/                   # Application shell, HomeActivity, SettingsActivity, Manifest, CI resources
├── launcher-core/         # Models, Room DB, DataStore Prefs, AppRepository, DeviceMetrics, Biometrics
├── launcher-themes/       # Theme presets, custom theme engine, Material 3 CyberOsTheme
├── launcher-icons/        # Icon pack appfilter.xml parser, shapes, gallery overrides, CyberAppIcon
├── launcher-fonts/        # Built-in & TTF/OTF imported font manager, Typography builder
├── launcher-wallpapers/   # Procedural HD renderer, gradients, Live WallpaperService, WorkManager
├── launcher-widgets/      # AppWidgetHost controller + 12 live built-in Cyber OS widgets
├── launcher-gestures/     # AccessibilityService global actions + gesture dispatcher
├── launcher-backup/       # JSON backup/restore engine (kotlinx.serialization)
├── launcher-home/         # Home Pager, Dock, Folders, Edit Mode, App Drawer, Control Center
└── launcher-settings/     # Material 3 Settings Dashboard & all customization studios
```

---

## Build Instructions

### Prerequisites
- **Android Studio** (Meerkat / Narwhal or newer with JDK 17)
- **Android SDK 36** (Android 16) + Build-Tools 36.0.0
- Minimum supported device: **Android 10 (API 29)**

### Command Line
```bash
git clone https://github.com/Xcyberking/Cyber-Launcher.git
cd Cyber-Launcher

# Run unit tests
./gradlew testDebugUnitTest

# Build Debug APK
./gradlew :app:assembleDebug

# Build Release APK
./gradlew :app:assembleRelease

# Build Release Android App Bundle (.aab)
./gradlew :app:bundleRelease
```

### Release Signing (Optional)
Create `keystore.properties` in the project root (ignored by `.gitignore`):
```properties
storeFile=/path/to/your-release.jks
storePassword=YOUR_STORE_PASSWORD
keyAlias=YOUR_KEY_ALIAS
keyPassword=YOUR_KEY_PASSWORD
```
Or supply `KEYSTORE_PATH`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, and `KEY_PASSWORD` environment variables in CI.

---

## Documentation

- [Android Compatibility Report (Android 10–16 & OEMs)](docs/COMPATIBILITY_REPORT.md)
- [Feature & Testing Report](docs/TESTING_REPORT.md)

## Open Source License

Released under the [MIT License](LICENSE). Contributions, issues, and pull requests are welcome!
