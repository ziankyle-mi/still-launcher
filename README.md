# still.

A quiet Android launcher built in Kotlin and Jetpack Compose. Obsidian ground, thin lines, pinned essentials, and nothing pulling at your attention. No ads, no tracking, no internet permission.

<p>
  <img src="docs/preview/home.png" alt="still. home screen" width="270" />
  &nbsp;&nbsp;&nbsp;
  <img src="docs/preview/apps.png" alt="still. app drawer" width="270" />
</p>

## Download

Download [the latest signed APK](https://github.com/ziankyle-mi/still-launcher/releases/latest). If you have **v1.0.7 through v1.0.9**, install the same edition directly over it to keep your settings.

**Already installed v1.0.10 or using v1.0.6 or earlier?** Those releases used a different signing key. Export your settings under **Backup & Restore** and verify the JSON file is saved outside the app before uninstalling. Then install v1.0.12 and import your backup. If v1.0.10 failed to install and you still have v1.0.9 or v1.0.11, you can update directly.

- **Standard** (`still-launcher-v1.0.12.apk`) omits both Accessibility and Notification Listener services completely (manifest and bytecode), includes Quiet Standby, shortcuts to Android notification settings, and 7 curated minimalist wallpapers.
- **Full** (`still-launcher-v1.0.12-full.apk`) adds live notification filtering, persistent Quiet Digest, snooze and accessibility lock.

Watch the 15-second preview in [vertical](https://github.com/ziankyle-mi/still-launcher/releases/download/v1.0.8/still-v1.0.8-vertical.mp4) or [widescreen](https://github.com/ziankyle-mi/still-launcher/releases/download/v1.0.8/still-v1.0.8-widescreen.mp4).

## Search calculator

Swipe up, tap the magnifying glass and type `24x15`, `24×15` or `24*15`. The result appears as `= 360`. Tap the result or press the keyboard search key to copy it. Try `15% of 800`, `sqrt(144)` or `(1200 + 350) / 4`. Calculations run offline.

## What it does

- Three clock formats (`Stacked`, `Inline`, and hairline `Analog`), date, offline battery percentage, up to 10 ordered Home apps and inline folders (e.g. Social Media, Work), optional local wallpaper with a dark scrim, and a Quiet Geometry backdrop.
- Hold empty space on Home to customize what stays visible or hidden (clock, date, battery, icons, geometry), switch clock formats, create or reorder folders, and add or remove Home apps on the spot.
- First-launch 4-step setup guide (replayable anytime under Settings → About).
- Alphabetical app drawer with a right-edge A to Z scrub rail, floating letter loupe, swipe down from the top to close, and separate Search and Settings buttons.
- Offline search with prefix, fuzzy, and typo-tolerant matching, launch-count tie-breaking, and auto-launch on a single match (toggleable in App Drawer settings).
- Long-press any app to pin, rename, hide, mute notifications (in the `full` APK), mute during Focus mode, or add a 3s or 5s mindful pause before opening.
- Multi-select in the App Drawer (`SELECT`) and Settings → Focus to hide, restore, or uninstall multiple apps at once.
- Hidden apps stay out of Home, Drawer, and Search, while remaining launchable privately inside Settings under Focus.
- Notifications page for managing per-app alerts, Do Not Disturb, and (in the `full` APK) live Block, Hide into a persistent app-grouped Quiet Digest, and 15m / 1h / 2h Snooze rules.
- Three Graphics and Motion presets (`Performance`, `Default`, `Best`) so it stays fast on older phones or runs with full damped motion and drag parallax on newer ones.
- Configurable gestures, Obsidian or Warm Paper surfaces, monochrome outline / monochrome system / text-only icons, and local JSON backup and restore.

## Permissions

- `QUERY_ALL_PACKAGES` to list and launch installed apps on-device.
- `EXPAND_STATUS_BAR` if swipe-down is bound to notifications.
- `REQUEST_DELETE_PACKAGES` to open Android’s confirmation dialog when you hold an app and tap **Uninstall**.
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
