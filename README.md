# still.

A quiet Android launcher built in Kotlin and Jetpack Compose. Obsidian background, thin lines, pinned essentials, and nothing pulling at your attention. No ads, no tracking, no internet permission.

## Download

Grab `still-launcher-v1.0.1.apk` (`2.1 MB`, R8-minified, release-signed) from [Releases](https://github.com/ziankyle-mi/still-launcher/releases/latest).

- **`still-launcher-v1.0.1.apk` (recommended):** No AccessibilityService declared, so it avoids Google Play Protect's Enhanced Fraud Protection sideload block. Double-tap uses Quiet Standby (OLED blackout until Android auto-locks).
- **`still-launcher-v1.0.1-instant-lock.apk` (optional):** Same app with the optional AccessibilityService for instant hardware lock, intended for ADB or power-user installs.

## What it does

- Home screen with a stacked tabular clock, date, offline battery percentage, up to 8 pinned apps, optional custom local wallpaper with a dark scrim, and a subtle Quiet Geometry backdrop.
- Alphabetical app drawer with a right-edge A to Z scrub rail, floating letter loupe, swipe down from the top to close, and dedicated Search and Settings buttons.
- Fast offline search with prefix and fuzzy matching, frequency tie-breaking, and optional auto-launch on a single match.
- Long-press any app to pin it, rename it, hide it completely, mute it during Focus mode, or add a 3s/5s mindful pause before it opens.
- Focus mode and a Hidden apps list under Settings where hidden apps stay out of Home, Drawer, and Search while still launchable privately when needed.
- Three Graphics & Motion presets (`Performance`, `Default`, `Best`) so it runs light on low-end phones or with full damped motion and drag parallax on faster ones.
- Configurable gestures (including double-tap to lock screen), Obsidian or Warm Paper surfaces, monochrome outline / monochrome system / text-only icons, and local JSON backup & restore.

## Permissions

- `QUERY_ALL_PACKAGES` to list and launch installed apps on-device.
- `EXPAND_STATUS_BAR` if you bind swipe-down to the notification shade.
- No `INTERNET`, no storage permissions, and no AccessibilityService in the standard release. Custom wallpapers go through Android Photo Picker and stay in private app storage.

## Build locally

```bash
./gradlew testStandardDebugUnitTest
./gradlew assembleStandardDebug lintStandardDebug
./gradlew assembleStandardRelease
```

Run on a connected device or emulator:

```bash
android emulator start medium_phone
android run
```
