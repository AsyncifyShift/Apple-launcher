# Changelog

All notable changes to GlassUI follow [Semantic Versioning](https://semver.org/).

## [1.1.0] - 2026-12-21
### Added
- Full luminous frosted-glass redesign inspired by modern Living Flow mobile interfaces (no proprietary logos, fonts, wallpapers, or trademarks)
- Specular gradient rims, active inner light glow, cached noise grain, finger-following `pointerInput` spotlight, elastic squash/overshoot press springs, and rubber-band over-drag sliders
- Floating island pill bottom navigation bar
- Adjustable glass transparency, wallpaper-based dynamic accent extraction, **Reduce Effects** switch, and **Easy Mode**
- Lock Screen with 5 giant clock styles (`Stacked`, `Outlined`, `Bold`, `Minimal`, `Depth`), unlock morph animation, expandable top **Flow Pill**, and static **Scam-Safety Tip** card
- Optional secondary **GlassUI PIN** dial-pad keypad with `FLAG_SECURE`, salted `PBKDF2-HMAC-SHA256` hash wrapped in `AndroidKeyStore` AES-256-GCM, 5-attempt exponential lockout, wrong-PIN shake animation, and `BiometricPrompt` alternative (Mode 1 default still delegates straight to Android keyguard)
- Bento Control Center with floating-island scale/fade origin animation and persisted reorderable jiggle tiles
- Launcher quick wallpaper swatch strip, honest **Pinned Quick Picks** widget, spring folders, and icon zoom launch animation
- Live luminous preview card in GlassUI Studio Settings
- `GlassPinManagerTest` Robolectric tests verifying hashing, wrong attempts, and exponential lockout

## [1.0.0] - 2026-12-21
### Added
- Initial GlassUI launcher, Control Center overlay, Lock Screen, onboarding, settings, Robolectric tests, and GitHub workflows
