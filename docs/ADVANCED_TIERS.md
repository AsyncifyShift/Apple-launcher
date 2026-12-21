# Optional Advanced Tiers

GlassUI keeps the main app strictly within standard Android APIs so any user can install it without root or ADB setup. Power users can optionally add two companion modules:

## 1. Shizuku Privileged Controls (Rootless)

Adds direct Wi-Fi, Mobile Data, NFC, and Bluetooth toggling without opening `Settings.Panel`.

- **Dependency:** `dev.rikka.shizuku:api` + `dev.rikka.shizuku:provider`
- **Integration point:** Implement a `ShizukuDeviceControls : DeviceControls` wrapper in `com.example.controlcenter` that delegates privileged calls when `Shizuku.checkSelfPermission() == PERMISSION_GRANTED` and falls back to `SystemController` otherwise.
- **No crash guarantee:** Always keep `SystemController` as the default fallback if Shizuku is stopped or denied.

## 2. LSPosed / Xposed SystemUI Theme Module (Rooted Users)

Reskins the genuine `com.android.systemui` Quick Settings shade and keyguard glass surfaces using runtime hooks.

- **Recommended module layout:** Separate `:xposed-theme` Gradle library with `xposed_init` metadata and `compileOnly` LSPosed API dependency.
- **Safety:** Always scope exclusively to `com.android.systemui` in LSPosed Manager and provide a quick-disable flag so a bad hook never causes a bootloop.
- **Note:** This module is intentionally excluded from standard APK releases to keep Play/open-source builds clean and self-contained.
