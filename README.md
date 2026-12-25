# still.

A quiet Android launcher built in Kotlin and Jetpack Compose. Obsidian ground, thin lines, pinned essentials, and nothing pulling at your attention. No ads, no tracking, no internet permission.

<p>
  <img src="docs/preview/home.png" alt="still. home screen" width="270" />
  &nbsp;&nbsp;&nbsp;
  <img src="docs/preview/apps.png" alt="still. app drawer" width="270" />
</p>

## Download

Get the signed `v1.0.4` APK (`2.1 MB`, R8-minified) from [Releases](https://github.com/ziankyle-mi/still-launcher/releases/latest).

- `still-launcher-v1.0.4.apk` is the default Play-Protect-clean build. It uses Quiet Standby (OLED blackout until Android auto-locks) for double-tap and opens native Android per-app notification settings in one tap.
- `still-launcher-v1.0.4-full.apk` adds live Notification Listener (per-app Block, Hide into Quiet Digest, and Snooze) plus Accessibility instant lock. Because Play Protect Enhanced Fraud Protection blocks browser-sideloaded APKs with Notification Listener or Accessibility, install this one over ADB or with Play Protect scan briefly paused.

## What it does

- Three clock formats (`Stacked`, `Inline`, and hairline `Analog`), date, offline battery percentage, up to 10 ordered Home apps and inline folders (e.g. Social Media, Work), optional local wallpaper with a dark scrim, and a Quiet Geometry backdrop.
- Hold empty space on Home to customize what stays visible or hidden (clock, date, battery, icons, geometry), switch clock formats, create or reorder folders, and add or remove Home apps on the spot.
- First-launch 4-step setup guide (replayable anytime under Settings → About).
- Alphabetical app drawer with a right-edge A to Z scrub rail, floating letter loupe, swipe down from the top to close, and separate Search and Settings buttons.
- Offline search with prefix and fuzzy matching, launch-count tie-breaking, and optional auto-launch on a single match.
- Long-press any app to pin, rename, hide, mute during Focus mode, or add a 3s or 5s mindful pause before opening.
- Hidden apps stay out of Home, Drawer, and Search, while remaining launchable privately inside Settings under Focus.
- Notifications page for managing per-app alerts, Do Not Disturb, and (in the `full` APK) live Block, Hide into Quiet Digest, and 15m / 1h / 2h Snooze rules.
- Three Graphics and Motion presets (`Performance`, `Default`, `Best`) so it stays fast on older phones or runs with full damped motion and drag parallax on newer ones.
- Configurable gestures, Obsidian or Warm Paper surfaces, monochrome outline / monochrome system / text-only icons, and local JSON backup and restore.

## Permissions

- `QUERY_ALL_PACKAGES` to list and launch installed apps on-device.
- `EXPAND_STATUS_BAR` if swipe-down is bound to notifications.
- Zero `INTERNET`, zero storage permissions, and zero AccessibilityService in the default release. Custom wallpapers go through Android Photo Picker and stay in private app storage.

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
