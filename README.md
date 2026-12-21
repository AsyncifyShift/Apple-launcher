# GlassUI

An open-source Android launcher, overlay Control Center panel, and customizable lock screen inspired by modern frosted-glass mobile interfaces. Built with Kotlin, Jetpack Compose, Material 3, DataStore Preferences, and hardware-accelerated `RenderEffect` blur.

> **Legal Notice:** GlassUI contains **zero** Apple assets, fonts, SF Symbols, icons, or wallpapers. Typography uses the open-licensed **Inter** font, iconography uses **Material Symbols / Icons Rounded**, and all bundled wallpapers are original generated abstract glass artwork. GlassUI is not affiliated with, endorsed by, or sponsored by Apple Inc.

## Android Platform Limits (By Design)

A standard Android app cannot replace the system-privileged lock screen or SystemUI quick panel. GlassUI works cleanly within Android's security model:

- **Control Center:** Implemented as an overlay panel hosted inside an `AccessibilityService` using `TYPE_ACCESSIBILITY_OVERLAY` (with `canRetrieveWindowContent="false"` so screen text is never read). Also ships with a native Quick Settings `TileService`.
- **Lock Screen:** Implemented as a custom activity (`setShowWhenLocked`, `setTurnScreenOn`) shown over the real system keyguard. Swiping up invokes `KeyguardManager.requestDismissKeyguard()` so your PIN, pattern, or biometrics are **never bypassed**.
- **Launcher:** Registered with `MAIN` + `HOME` + `DEFAULT` intent filters so you can choose GlassUI as your default Home app.

## Features

### Home Launcher
- Multi-page horizontal home screen with live clock hero, battery ring widget, and calendar card
- Floating frosted-glass dock with pin/unpin controls
- Interactive app folders with rename, remove, and delete actions
- Swipe-up app drawer with instant search and themed icon shapes (Squircle, Rounded, Circle, Teardrop)
- Long-press actions to pin, organize into folders, hide apps, or open system App Info
- Custom wallpaper presets + zero-permission Android Photo Picker

### Control Center Overlay
- 2x2 Connectivity capsule (Wi-Fi, Bluetooth, Airplane, Mobile Data via `Settings.Panel` / system intents)
- Vertical glass Brightness (`Settings.System`) and Media Volume (`AudioManager`) capsule sliders
- Utility tiles for Flashlight (`CameraManager` torch), Rotation Lock, Do Not Disturb, and Screen Record shortcut
- Live Media Player card powered by `MediaSessionManager` + `NotificationListenerService`
- Top-right edge swipe open, swipe-up / tap-outside dismiss, spring animations, haptic feedback, light/dark glass modes

### Lock Screen
- Large clock and date with customizable font weight, color, and depth/blur effect
- Grouped notification cards via `NotificationListenerService` with swipe-to-dismiss
- Bottom-corner Flashlight and Camera shortcuts
- **Safe-Mode Escape:** Hold **Volume Up + Volume Down** together for 1.5 seconds (or toggle off in Settings) to immediately disable the custom lock screen so you can never be locked out

## Screenshots

| Home Launcher | Control Center | Lock Screen | Studio Settings |
| :---: | :---: | :---: | :---: |
| _Add screenshot_ | _Add screenshot_ | _Add screenshot_ | _Add screenshot_ |

## Permissions & Why

Every permission is optional; denying any permission degrades gracefully without crashing.

| Permission | Why It Is Requested |
| :--- | :--- |
| `SYSTEM_ALERT_WINDOW` | Floats the Control Center panel over active apps |
| Accessibility Service | Enables the top-right edge gesture handle with window-content reading disabled |
| Notification Listener | Streams active notifications to the Lock Screen and media controls to Control Center |
| `WRITE_SETTINGS` | Updates real system brightness and auto-rotate lock |
| Battery Optimization Exemption | Prevents OEM power managers from killing the gesture handle |
| Default Home Role | Makes GlassUI your primary Home Screen |
| `POST_NOTIFICATIONS` / `FOREGROUND_SERVICE_SPECIAL_USE` | Displays the low-priority notification while the Lock Screen listener runs |

## Build Steps

1. Clone this repository and open the root folder in Android Studio.
2. Sync Gradle using the bundled wrapper (`./gradlew`).
3. Run unit and Robolectric tests:
   ```bash
   ./gradlew :app:testDebugUnitTest
   ```
4. Build a debug APK:
   ```bash
   ./gradlew :app:assembleDebug
   ```

## Per-Brand Known Issues & Battery Tips

- **Xiaomi / Redmi / POCO (MIUI / HyperOS):** Enable Autostart, set Battery saver to *No restrictions*, and allow pop-up windows in the background.
- **Samsung One UI:** Add GlassUI to *Never sleeping apps* and select *Unrestricted* battery usage.
- **Huawei / Honor:** Switch App launch to manual and enable Auto-launch, Secondary launch, and Run in background.
- **Oppo / OnePlus / Realme:** Enable *Allow background activity* and *Allow auto-launch*, and lock GlassUI in Recents.

## Advanced Optional Tiers

See [`docs/ADVANCED_TIERS.md`](docs/ADVANCED_TIERS.md) for architecture notes on:
1. Optional **Shizuku** integration (privileged toggles without root)
2. Optional **LSPosed / Xposed** module (SystemUI theming for rooted devices)

## License

Licensed under the [Apache License 2.0](LICENSE).
