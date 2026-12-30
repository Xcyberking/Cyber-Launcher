# Android Compatibility Report — CYBER OS LAUNCHER

**Target Range:** Android 10 (API 29) through Android 16 (API 36)  
**Compile SDK:** 36 | **Min SDK:** 29 | **Target SDK:** 36  
**Architectures:** Pure Kotlin/Java bytecode — compatible with `arm64-v8a`, `armeabi-v7a`, `x86`, and `x86_64`.

---

## Android Version API Matrix

| Android Version | API | Status | Notes |
| --- | --- | --- | --- |
| Android 10 | 29 | Supported | `RoleManager.ROLE_HOME`, dark mode, `WallpaperManager` Home/Lock flags. |
| Android 11 | 30 | Supported | Package visibility handled via `QUERY_ALL_PACKAGES` & `<queries>` declarations. |
| Android 12 / 12L | 31–32 | Supported | `updateAppWidgetSize` with `SizeF`, `SplashScreen` compat, `RenderEffect`-free fast blur fallback. |
| Android 13 | 33 | Supported | `PackageManager.ResolveInfoFlags` API used safely, `RECEIVER_NOT_EXPORTED` on dynamic `BroadcastReceiver`. |
| Android 14 | 34 | Supported | Explicit `exported` flags on all Activities and Services, edge-to-edge UI. |
| Android 15 | 35 | Supported | `enableEdgeToEdge()` with transparent status/navigation bars and system bar padding. |
| Android 16 | 36 | Supported | Built against `compileSdk = 36` / `targetSdk = 36` with AGP 8.13.2 & Compose BOM 2025.09.01. |

---

## Manufacturer / OEM Specific Limitations & Guidance

1. **Vivo (OriginOS / Funtouch OS)**
   - May aggressively restrict background services or require manual toggle under *Settings → Battery → Background Power Consumption* for `WallpaperRotationWorker`.
   - Default launcher switch is handled cleanly via `RoleManager` / `ACTION_HOME_SETTINGS`, though some builds add an extra confirmation prompt.
2. **Samsung (One UI)**
   - Good Lock / One UI Home lock screen customization remains system-controlled; CYBER OS links directly to Samsung Lock Screen settings and applies lock screen wallpaper via official `WallpaperManager.FLAG_LOCK`.
   - Gesture navigation bar hints work smoothly with `edgeToEdge()`.
3. **Xiaomi / Redmi / Poco (MIUI / HyperOS)**
   - Some HyperOS builds show a secondary confirmation when binding third-party AppWidgets (`ACTION_APPWIDGET_BIND`) or enabling Accessibility Services (*Restricted Settings* toggle in App Info on Android 13+ for sideloaded APKs).
   - Enable *Autostart* only if automatic wallpaper rotation is desired.
4. **Oppo / Realme / OnePlus (ColorOS / Realme UI / OxygenOS)**
   - Similar to MIUI on Android 13+: sideloaded APKs may require *App Info → ⋮ → Allow Restricted Settings* before enabling the optional `CyberAccessibilityService`.
   - Direct reboot is blocked by Android OS security on all non-root launchers; Power Menu is provided via official Accessibility global action.
5. **Google Pixel (Stock Android)**
   - Reference behavior: fastest widget binding, seamless `RoleManager.ROLE_HOME` switch, full adaptive/monochrome icon support.

---

## Honest API Disclosures

- **System Lock Screen:** Third-party launchers cannot replace Android's secure keyguard. CYBER OS provides preview styling, lock screen wallpaper setting, and direct official system settings links.
- **System-Wide Fonts:** Imported `.ttf`/`.otf` fonts apply strictly inside CYBER OS Launcher and its built-in widgets. System-wide font changes require OEM theme engines or root.
- **Direct Reboot / Power Off:** Restricted to privileged system apps; CYBER OS uses the official `AccessibilityService.GLOBAL_ACTION_POWER_DIALOG` when enabled by the user.
- **Weather Widget:** Provided as an offline-ready customizable local card with zero paid API keys or background location tracking.
