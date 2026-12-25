# still.

A minimalist, focus-driven Android home launcher built in Kotlin and Jetpack Compose. Deep OLED obsidian, hairline architectural geometry, zero ads, zero tracking, and zero internet permission.

## What it does

- **Home:** Stacked extra-light clock (`tabular-nums`), tracked monospace date with accent rule, up to 8 pinned favorites, Quiet Geometry backdrop, and optional custom local wallpaper with calibrated scrim.
- **All Apps:** Single-column alphabetical list with a scrubbable right-edge A–Z index + floating loupe, and smooth swipe-down from top to close back to Home.
- **Fast Search:** Keyboard-first prefix and fuzzy app search with frequency tie-breaking, instant IME launch, and optional single-match auto-launch.
- **Focus Mode & App Hiding:** Mute specific apps while Focus mode is active, enforce an optional favorites-only lock, hide apps completely from Home/Drawer/Search (with private launch from Settings), and add a 3s/5s mindful pause prompt before opening flagged apps.
- **Graphics & Motion Tiers:** Choose between **Performance** (instant transitions, zero shaders), **Default** (damped ease-out motion + Quiet Geometry backdrop), and **Best** (live drag parallax, ambient architectural sheen, staggered settles, and A–Z scrub loupe).
- **Gestures & Customization:** Double-tap to lock screen (via minimal privacy-safe Accessibility lock action), configurable swipe up/down/left/right actions, Obsidian or Warm Paper polarity, curated accents (`Sage`, `Monochrome`, `Stone`, `Slate`), monochrome outline / monochrome system / text-only icon styles, and offline JSON backup & restore.

## Privacy & Android Permissions

- `QUERY_ALL_PACKAGES` — used strictly on-device via `LauncherApps` to list and launch installed apps.
- `EXPAND_STATUS_BAR` — optional normal permission used only when swipe-down is bound to the notification shade.
- **Accessibility Service (optional)** — used solely to invoke Android's `GLOBAL_ACTION_LOCK_SCREEN` on double-tap (`canRetrieveWindowContent="false"`, zero event listeners).
- **No `INTERNET` or storage permissions** — custom wallpapers use Android Photo Picker and stay in private app storage.

## Local Build & Test

```bash
# Unit tests
./gradlew testDebugUnitTest

# Debug APK & Android Lint
./gradlew assembleDebug lintDebug

# Release APK (R8 minified + shrunk)
./gradlew assembleRelease

# Boot emulator & run
android emulator start medium_phone
android run
```
