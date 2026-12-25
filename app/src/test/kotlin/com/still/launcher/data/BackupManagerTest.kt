package com.still.launcher.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupManagerTest {

    @Test
    fun exportAndImportRoundTripPreservesAllSettingsIncludingGraphicsWallpaperAndLock() {
        val original = LauncherSettings(
            polarity = ThemePolarity.PAPER,
            accent = AccentPreset.SLATE,
            iconStyle = IconStyle.TEXT_ONLY,
            fontScale = FontScalePreset.LARGE,
            graphicsQuality = GraphicsQuality.BEST,
            wallpaperPreset = StillWallpaper.HALFTONE_HORIZON,
            customWallpaperPath = "/data/user/0/com.still.launcher/files/still_custom_wallpaper.jpg",
            wallpaperDimAlpha = 0.75f,
            use24HourClock = true,
            clockFormat = ClockFormat.ANALOG,
            showHomeIcons = false,
            showNotificationDots = false,
            favoriteKeys = listOf("com.a/Main/0", "folder:social", "com.b/Main/0"),
            folders = listOf(
                HomeFolder(
                    id = "social",
                    name = "Social Media",
                    appKeys = listOf("com.ig/Main/0", "com.x/Main/0"),
                ),
            ),
            hasSeededFavorites = true,
            hasCompletedOnboarding = true,
            doubleTapAction = GestureAction.LOCK_SCREEN,
            focusModeEnabled = true,
            focusFavoritesOnlyLock = true,
            mindfulPauseSeconds = 5,
            focusBlockedAppKeys = setOf("com.distraction/Main/0"),
            pausedAppKeys = setOf("com.social/Main/0"),
            hiddenAppKeys = setOf("com.noise/Main/0"),
            notificationRules = mapOf("com.social" to NotificationRule.SNOOZE),
            notificationSnoozeMinutes = 120,
            silenceFocusAppsNotifications = false,
            customLabels = mapOf("com.a/Main/0" to "Dial"),
            swipeLeftAction = GestureAction.LAUNCH_APP,
            gestureAppTargets = mapOf(GestureSlot.SWIPE_LEFT.name to "com.cam/Main/0"),
        )

        val exported = BackupManager.exportToJson(original)
        val restored = BackupManager.importFromJson(exported).getOrThrow()

        assertEquals(original, restored)
    }

    @Test
    fun effectiveHiddenKeysCombinesHiddenAndFocusBlockedOnlyWhenFocusActive() {
        val base = LauncherSettings(
            hiddenAppKeys = setOf("com.hidden/A/0"),
            focusBlockedAppKeys = setOf("com.video/A/0"),
            focusModeEnabled = false,
        )
        assertEquals(setOf("com.hidden/A/0"), base.effectiveHiddenKeys)

        val focusOn = base.copy(focusModeEnabled = true)
        assertEquals(setOf("com.hidden/A/0", "com.video/A/0"), focusOn.effectiveHiddenKeys)
    }

    @Test
    fun importIgnoresLegacyRemovedFieldsGracefully() {
        val legacyJson = """
            {
              "schemaVersion": 1,
              "appVersion": "1.0.0",
              "settings": {
                "showMantra": true,
                "mantraText": "Focus.",
                "geometryIntensity": 0.9,
                "use24HourClock": true
              }
            }
        """.trimIndent()
        val restored = BackupManager.importFromJson(legacyJson).getOrThrow()
        assertTrue(restored.use24HourClock)
        assertEquals(GestureAction.LOCK_SCREEN, restored.doubleTapAction)
    }

    @Test
    fun importRejectsEmptyOrMalformedJson() {
        assertTrue(BackupManager.importFromJson("").isFailure)
        assertTrue(BackupManager.importFromJson("{not-valid-json").isFailure)
    }

    @Test
    fun importRejectsUnsupportedFutureSchemaVersion() {
        val futureJson = """{"schemaVersion": 99, "appVersion": "9.0.0", "settings": {}}"""
        assertTrue(BackupManager.importFromJson(futureJson).isFailure)
    }

    @Test
    fun onboardingFlagDefaultsFalseAndRoundTripsCleanly() {
        val fresh = LauncherSettings()
        assertEquals(false, fresh.hasCompletedOnboarding)

        val completed = fresh.copy(
            hasCompletedOnboarding = true,
            clockFormat = ClockFormat.INLINE,
            favoriteKeys = listOf("folder:work"),
            folders = listOf(HomeFolder(id = "work", name = "Work", appKeys = listOf("com.mail/Main/0"))),
        )
        val restored = BackupManager.importFromJson(BackupManager.exportToJson(completed)).getOrThrow()
        assertTrue(restored.hasCompletedOnboarding)
        assertEquals(ClockFormat.INLINE, restored.clockFormat)
        assertEquals(1, restored.folders.size)
        assertEquals("Work", restored.folders.first().name)
        assertEquals(listOf("folder:work"), restored.favoriteKeys)
    }
}
