# GlassUI

An open-source Android launcher, bento Control Center overlay, and customizable lock screen inspired by modern luminous frosted-glass mobile design ("Living Flow" aesthetic). Built with Kotlin, Jetpack Compose, Material 3, DataStore Preferences, and hardware-accelerated `RenderEffect` blur.

> **Legal Notice:** GlassUI contains **zero** proprietary vendor logos, fonts, icons, or wallpapers. Typography uses the open-licensed **Inter** font, iconography uses **Material Symbols / Icons Rounded**, and all bundled wallpapers are original generated abstract glass artwork. GlassUI is not affiliated with, endorsed by, or sponsored by OPPO, ColorOS, Apple, or any phone manufacturer.

## Android Platform Limits & PIN Security (Read Carefully)

A standard Android app cannot replace the system-privileged lock screen, SystemUI quick panel, or real device PIN.

- **Control Center:** Implemented as an overlay panel hosted inside an `AccessibilityService` using `TYPE_ACCESSIBILITY_OVERLAY` (`canRetrieveWindowContent="false"`). Also ships with a native Quick Settings `TileService`.
- **Lock Screen:** Implemented as a custom activity (`setShowWhenLocked`, `setTurnScreenOn`) shown over the real system keyguard.
- **Two PIN Modes:**
  1. **Mode 1 (Default — No App PIN):** Swiping up directly calls `KeyguardManager.requestDismissKeyguard()` so Android's own PIN, pattern, or biometric screen appears.
  2. **Mode 2 (Optional Extra Layer — "GlassUI PIN"):** You may set a separate 4–6 digit GlassUI PIN in Settings. Only a salted `PBKDF2-HMAC-SHA256` hash (120,000 iterations) wrapped in an `AndroidKeyStore` AES-256-GCM key is stored. The keypad window sets `FLAG_SECURE` to block screenshots and screen recording, limits retries (exponential lockout after 5 wrong tries), and offers `BiometricPrompt`. After the correct GlassUI PIN, `requestDismissKeyguard()` is still called so **your real Android PIN is always required**.
- **Safe-Mode Escape:** Always available via the Settings toggle or holding **Volume Up + Volume Down** together for 1.5 seconds.
- **Launcher:** Registered with `MAIN` + `HOME` + `DEFAULT` intent filters.

## Features

### Living Flow Luminous Design System
- Frosted-glass surfaces with hardware-accelerated `RenderEffect` blur (Android 12+, tinted fallback below), specular edge highlights, active light glow, and subtle cached noise grain
- Elastic squash/overshoot spring motion, finger-following luminous spotlight (`pointerInput`), and haptics
- Light/Dark/System modes, manual accent picker, wallpaper-based dynamic accent color, adjustable blur strength, transparency, and large corner radii (`20–36dp`)
- **Reduce Effects** switch (disables blur, grain, spotlights, and jiggle for low-end devices) and **Easy Mode** (larger text, icons, and keypad keys)
- Floating island pill bottom navigation bar

### Lock Screen
- 5 giant clock styles: **Stacked**, **Outlined**, **Bold**, **Minimal**, and **Depth** (translucent horizon overlap)
- Fluid unlock morph transition
- Top **Flow Pill** for active media and notification count (expandable play/pause/next)
- Grouped frosted-glass notification cards with swipe-to-dismiss
- Static **Scam-Safety Tip** card (honest awareness reminder — zero call monitoring or fake AI claims)
- Elastic circular Flashlight and Camera shortcuts
- Optional **GlassUI PIN** dial pad (`FLAG_SECURE`, spring dots, shake on wrong PIN, lockout, biometrics)

### Bento Control Center
- 2x2 connectivity capsule (`Settings.Panel` / system intents) and live Media card
- Oversized rounded Brightness and Volume vertical sliders with rubber-band over-drag stretch
- **Reorderable utility tiles** (Flashlight, Rotation Lock, Do Not Disturb, Screen Record shortcut) with jiggle animation in edit mode
- Floating-island scale+fade open/close animation from top-right corner

### Launcher & Settings Studio
- Always-visible wallpaper quick-swatch strip on Home
- Honest **Pinned Quick Picks** widget based purely on the user's pinned dock apps
- Spring-expanding folders, icon zoom open animation, blurred app drawer with instant search, themed icon shapes, hidden apps manager
- Live luminous preview card in Settings reflecting blur, transparency, corner radius, and clock style in real time

## Screenshots

| Home Launcher | Bento Control Center | Lock Screen & Flow Pill | PIN Keypad | Settings Studio |
| :---: | :---: | :---: | :---: | :---: |
| _Add screenshot_ | _Add screenshot_ | _Add screenshot_ | _Add screenshot_ | _Add screenshot_ |

## Build & Verify

```bash
./gradlew :app:lintDebug :app:testDebugUnitTest :app:assembleDebug
```

## Real-Phone Verification Checklist

1. **Luminous Design:** Toggle Dark/Light mode, blur, transparency, corner radius, Reduce Effects, and Easy Mode in Style Settings.
2. **Launcher:** Tap wallpaper swatches on Home, open Pinned Quick Picks, create a folder, swipe up for the blurred app drawer, search and launch an app.
3. **Control Center:** Tap Flow Panel (or swipe down top-right), over-drag Brightness/Volume sliders for rubber-band stretch, tap **Reorder** to jiggle and swap utility tiles.
4. **Lock Screen:** Open Lock Preview, switch between all 5 clock styles, tap the top Flow Pill, swipe to dismiss notifications.
5. **PIN Keypad (Mode 2):** Set a GlassUI PIN in Settings, verify screenshots are blocked (`FLAG_SECURE`), enter 5 wrong PINs to verify lockout countdown, then test BiometricPrompt and Vol+/Vol- safe-mode escape.

## License

Licensed under the [Apache License 2.0](LICENSE).
