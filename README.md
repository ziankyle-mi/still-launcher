# still.

A quiet Android launcher built in Kotlin and Jetpack Compose. Obsidian background, thin lines, pinned essentials, and nothing pulling at your attention. No ads, no tracking, no internet permission.

## Download

Grab the signed release APK (`2.1 MB`, R8-minified) from [Releases](https://github.com/ziankyle-mi/still-launcher/releases/tag/v1.0.0).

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
- Optional Accessibility lock service (`canRetrieveWindowContent="false"`, zero event listeners) only if you enable double-tap to lock screen.
- No `INTERNET` permission and no storage permissions. Custom wallpapers go through Android Photo Picker and stay in private app storage.

## Build locally

```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug lintDebug
./gradlew assembleRelease
```

Run on a connected device or emulator:

```bash
android emulator start medium_phone
android run
```
