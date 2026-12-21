# Changelog

All notable changes to GlassUI follow [Semantic Versioning](https://semver.org/).

## [1.0.0] - 2026-12-21
### Added
- Frosted glass Home Launcher with pages, dock, folders, search, app hiding, themed icon shapes, and widgets
- Overlay Control Center panel via `AccessibilityService` + native Quick Settings `TileService`
- Live brightness (`Settings.System`), media volume (`AudioManager`), flashlight (`CameraManager`), rotation lock, Do Not Disturb, and `Settings.Panel` connectivity tiles
- Active media player card via `MediaSessionManager` and `NotificationListenerService`
- Custom Lock Screen activity with adjustable clock weight/color, depth blur, grouped swipe-to-dismiss notifications, camera/flashlight shortcuts, and Vol+/Vol- safe-mode escape
- Step-by-step live permissions onboarding with Xiaomi/Samsung/Huawei/Oppo battery tips
- Studio Settings with theme modes, accent tints, blur strength, corner radius, tile layout density, wallpaper presets, and Android Photo Picker
- Robolectric and ViewModel unit tests
- GitHub Actions CI and tag-based signed release workflows
