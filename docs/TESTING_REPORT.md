# Feature & Testing Report — CYBER OS LAUNCHER

## Automated Unit Tests (CI)

Executed automatically via GitHub Actions (`./gradlew testDebugUnitTest`):

- **`:launcher-core` (`LauncherCoreUnitTest`)**
  - Automatic app category classification (`Communication`, `Media`, `Tools`).
  - Human-readable RAM/Storage byte formatting (`GB`, `MB`).
  - Uptime formatter (`m`, `h m`, `d h`).
- **`:launcher-themes` (`ThemeEngineUnitTest`)**
  - Scheduled overnight auto-dark-mode hour range evaluation (e.g., 19:00 → 07:00).
  - Daytime schedule hour evaluation.
  - Built-in theme catalog integrity (`cyber_blue`, `amoled_pure`, `white_minimal`, `cyber_glass`).
- **`:launcher-backup` (`BackupSerializationUnitTest`)**
  - Complete JSON round-trip serialization of `CyberBackupPayload` (`LauncherSettings`, `HomeItemEntity`, `FolderEntity`).

## Build Verification Matrix (CI)

| Artifact | Gradle Task | Output |
| --- | --- | --- |
| Debug APK | `:app:assembleDebug` | `dist/cyber-os-launcher-debug.apk` |
| Release APK | `:app:assembleRelease` | `dist/cyber-os-launcher-release.apk` |
| Release AAB | `:app:bundleRelease` | `dist/cyber-os-launcher-release.aab` |

## Manual Device QA Checklist

- [ ] **Default Launcher Selection:** Open Settings → Set as Default Launcher → Press Home button → Verify CYBER OS opens cleanly.
- [ ] **App Launching & Package Broadcasts:** Tap apps from home/drawer/folders; install/uninstall an app and verify drawer refreshes.
- [ ] **App Shortcuts:** Long-press an app with dynamic shortcuts (e.g., Chrome, Settings) → Verify real shortcuts appear and launch.
- [ ] **Real Android AppWidgets:** Edit Mode → Add Widget → Add Third-Party Android Widget → Bind → Resize → Remove.
- [ ] **Built-in Widgets:** Verify all 12 built-in widgets update live (Digital/Analog clock, Battery, RAM/Storage, Device Info, Notes, Music controls, Search, Quick Shortcuts torch).
- [ ] **Theme Studio:** Switch AMOLED, Light, Gradient, Glassmorphism; create custom theme; export & re-import JSON.
- [ ] **Icon Studio:** Change icon shape, size, spacing; apply ADW/Nova icon pack; pick custom gallery image icon; reset defaults.
- [ ] **Font Studio:** Switch built-in fonts; import a `.ttf` or `.otf` font; verify launcher and widget typography update.
- [ ] **Wallpaper Studio:** Apply procedural HD wallpaper, gradient wallpaper, custom photo with blur/brightness, and live wallpaper (`CYBER OS Live Horizon`).
- [ ] **Gestures:** Enable optional Accessibility Service → Test double-tap lock, swipe-down notifications, swipe-up drawer, power menu.
- [ ] **Privacy Center:** Hide app → Enable biometric lock → Verify prompt gates hidden vault.
- [ ] **Backup & Restore:** Export `.json` via SAF → Reset defaults → Import `.json` → Verify layout, folders, widgets, and preferences return intact.
- [ ] **Rotation & Process Recreation:** Rotate screen and verify HomeActivity handles config changes smoothly without losing state.
