package com.still.launcher.data

import androidx.compose.runtime.Immutable
import com.still.launcher.BuildConfig
import kotlinx.serialization.Serializable

@Immutable
data class AppEntry(
    val packageName: String,
    val activityName: String,
    val userSerialNumber: Long = 0L,
    val rawLabel: String,
    val customLabel: String? = null,
    val isWorkProfile: Boolean = false,
) {
    val componentKey: String
        get() = "$packageName/$activityName/$userSerialNumber"

    val displayLabel: String
        get() = customLabel?.takeIf { it.isNotBlank() } ?: rawLabel

    val sectionLetter: Char
        get() {
            val first = displayLabel.trim().firstOrNull()?.uppercaseChar() ?: '#'
            return if (first in 'A'..'Z') first else '#'
        }
}

@Immutable
data class AppSection(
    val letter: Char,
    val apps: List<AppEntry>,
)

@Serializable
enum class ThemePolarity(val label: String) {
    OBSIDIAN("Obsidian"),
    PAPER("Warm Paper"),
}

@Serializable
enum class AccentPreset(val label: String) {
    SAGE("Sage"),
    CHALK("Monochrome"),
    STONE("Stone"),
    SLATE("Slate"),
}

@Serializable
enum class IconStyle(val label: String) {
    MONOCHROME_OUTLINE("Monochrome outline"),
    MONOCHROME_SYSTEM("Monochrome system"),
    TEXT_ONLY("Text only"),
}

@Serializable
enum class FontScalePreset(val label: String) {
    COMPACT("Compact"),
    DEFAULT("Default"),
    LARGE("Large"),
}

@Serializable
enum class ClockFormat(val label: String) {
    STACKED("Stacked"),
    INLINE("Inline"),
    ANALOG("Analog"),
}

@Serializable
enum class StillWallpaper(val label: String, val caption: String) {
    QUIET_GEOMETRY("Quiet Geometry", "Sweeping hairline arc and matte tonal plane"),
    DRAFTING_GRID("Drafting Grid", "Swiss millimeter grid with corner crop marks"),
    MONOLITH("Monolith", "Sculptural diagonal monolith light and shadow"),
    HALFTONE_HORIZON("Halftone", "Tactile print dot-matrix dissolving upward"),
    TOPOGRAPHY("Topography", "Concentric elevation contour hairlines"),
    RULED_HORIZON("Horizon", "Twin hairline datum with a quiet dusk wash"),
    SOLSTICE_ECLIPSE("Solstice", "Matte tonal disc crossed by a fine meridian"),
    NONE("Pure Surface", "Matte Obsidian or Warm Paper, zero artwork"),
}

@Serializable
enum class GraphicsQuality(val label: String, val summary: String) {
    PERFORMANCE(
        label = "Performance",
        summary = "Instant transitions, zero shaders, minimal GPU overhead.",
    ),
    DEFAULT(
        label = "Default",
        summary = "Balanced damped motion, Quiet Geometry backdrop, crisp 60–120fps.",
    ),
    BEST(
        label = "Best",
        summary = "Full tactile motion, live drag parallax, staggered settles, and ambient sheen.",
    ),
}

@Serializable
enum class GestureAction(val label: String) {
    NONE("Do nothing"),
    OPEN_DRAWER("Open app drawer"),
    OPEN_SEARCH("Open app search"),
    EXPAND_NOTIFICATIONS("Expand notifications"),
    LOCK_SCREEN("Lock screen"),
    TOGGLE_FOCUS_MODE("Toggle focus mode"),
    OPEN_SETTINGS("Open settings"),
    LAUNCH_APP("Launch an app"),
}

@Serializable
enum class NotificationRule(val label: String) {
    ALLOW("Allow"),
    HIDE("Hide"),
    SNOOZE("Snooze"),
    BLOCK("Block"),
}

@Immutable
@Serializable
data class CaughtNotification(
    val id: String,
    val key: String,
    val packageName: String,
    val appLabel: String,
    val title: String,
    val text: String,
    val bigText: String = "",
    val subText: String = "",
    val channelId: String? = null,
    val postedAtMillis: Long,
    val rule: NotificationRule = NotificationRule.HIDE,
    val isRead: Boolean = false,
) {
    val fullBody: String
        get() = bigText.ifBlank { text }

    val hasExpandableBody: Boolean
        get() = fullBody.length > 96 || fullBody.contains('\n') || (bigText.isNotBlank() && bigText != text)
}

@Immutable
data class QuietDigestAppGroup(
    val packageName: String,
    val appLabel: String,
    val items: List<CaughtNotification>,
) {
    val count: Int get() = items.size
    val unreadCount: Int get() = items.count { !it.isRead }
    val latest: CaughtNotification get() = items.first()
}

@Serializable
enum class GestureSlot(val label: String) {
    SWIPE_UP("Swipe up"),
    SWIPE_DOWN("Swipe down"),
    SWIPE_LEFT("Swipe left"),
    SWIPE_RIGHT("Swipe right"),
    DOUBLE_TAP("Double tap"),
}

@Immutable
@Serializable
data class HomeFolder(
    val id: String,
    val name: String,
    val appKeys: List<String> = emptyList(),
) {
    val homeSlotKey: String
        get() = "$FOLDER_KEY_PREFIX$id"

    companion object {
        const val FOLDER_KEY_PREFIX = "folder:"

        fun isFolderKey(key: String): Boolean = key.startsWith(FOLDER_KEY_PREFIX)
        fun folderIdFromKey(key: String): String? =
            if (isFolderKey(key)) key.removePrefix(FOLDER_KEY_PREFIX) else null
    }
}

sealed interface HomeItem {
    val slotKey: String

    @Immutable
    data class PinnedApp(val entry: AppEntry) : HomeItem {
        override val slotKey: String get() = entry.componentKey
    }

    @Immutable
    data class Folder(
        val folder: HomeFolder,
        val apps: List<AppEntry>,
    ) : HomeItem {
        override val slotKey: String get() = folder.homeSlotKey
    }
}

@Immutable
@Serializable
data class LauncherSettings(
    val polarity: ThemePolarity = ThemePolarity.OBSIDIAN,
    val accent: AccentPreset = AccentPreset.SAGE,
    val iconStyle: IconStyle = IconStyle.MONOCHROME_OUTLINE,
    val fontScale: FontScalePreset = FontScalePreset.DEFAULT,
    val graphicsQuality: GraphicsQuality = GraphicsQuality.DEFAULT,
    val showGeometryBackdrop: Boolean = true,
    val wallpaperPreset: StillWallpaper = StillWallpaper.QUIET_GEOMETRY,
    val customWallpaperPath: String? = null,
    val wallpaperDimAlpha: Float = 0.60f,
    val use24HourClock: Boolean = false,
    val clockFormat: ClockFormat = ClockFormat.STACKED,
    val showClock: Boolean = true,
    val showDate: Boolean = true,
    val showBattery: Boolean = true,
    val showHomeIcons: Boolean = true,
    val showNotificationDots: Boolean = true,
    val favoriteKeys: List<String> = emptyList(),
    val folders: List<HomeFolder> = emptyList(),
    val hasSeededFavorites: Boolean = false,
    val hasCompletedOnboarding: Boolean = false,
    val showDrawerIcons: Boolean = true,
    val showAlphabetIndex: Boolean = true,
    val autoOpenKeyboardOnDrawer: Boolean = false,
    val autoLaunchSingleMatch: Boolean = true,
    val swipeUpAction: GestureAction = GestureAction.OPEN_DRAWER,
    val swipeDownAction: GestureAction = GestureAction.EXPAND_NOTIFICATIONS,
    val swipeLeftAction: GestureAction = GestureAction.OPEN_SEARCH,
    val swipeRightAction: GestureAction = GestureAction.NONE,
    val doubleTapAction: GestureAction = GestureAction.LOCK_SCREEN,
    val gestureAppTargets: Map<String, String> = emptyMap(),
    val focusModeEnabled: Boolean = false,
    val focusFavoritesOnlyLock: Boolean = false,
    val mindfulPauseSeconds: Int = 3,
    val focusBlockedAppKeys: Set<String> = emptySet(),
    val pausedAppKeys: Set<String> = emptySet(),
    val hiddenAppKeys: Set<String> = emptySet(),
    val notificationRules: Map<String, NotificationRule> = emptyMap(),
    val notificationSnoozeMinutes: Int = 60,
    val silenceFocusAppsNotifications: Boolean = true,
    val customLabels: Map<String, String> = emptyMap(),
    val launchCounts: Map<String, Int> = emptyMap(),
) {
    fun actionFor(slot: GestureSlot): GestureAction = when (slot) {
        GestureSlot.SWIPE_UP -> swipeUpAction
        GestureSlot.SWIPE_DOWN -> swipeDownAction
        GestureSlot.SWIPE_LEFT -> swipeLeftAction
        GestureSlot.SWIPE_RIGHT -> swipeRightAction
        GestureSlot.DOUBLE_TAP -> doubleTapAction
    }

    fun withAction(slot: GestureSlot, action: GestureAction): LauncherSettings = when (slot) {
        GestureSlot.SWIPE_UP -> copy(swipeUpAction = action)
        GestureSlot.SWIPE_DOWN -> copy(swipeDownAction = action)
        GestureSlot.SWIPE_LEFT -> copy(swipeLeftAction = action)
        GestureSlot.SWIPE_RIGHT -> copy(swipeRightAction = action)
        GestureSlot.DOUBLE_TAP -> copy(doubleTapAction = action)
    }

    fun withoutHomeApp(packageName: String, userSerial: Long): LauncherSettings {
        // AppEntry.componentKey includes the activity between package and profile.
        fun matches(key: String) = key.startsWith("$packageName/") && key.endsWith("/$userSerial")
        return copy(
            favoriteKeys = favoriteKeys.filterNot(::matches),
            folders = folders.map { it.copy(appKeys = it.appKeys.filterNot(::matches)) },
        )
    }

    /** Effective set of keys hidden from Drawer & Search (always-hidden + Focus-blocked when Focus Mode is on). */
    val effectiveHiddenKeys: Set<String>
        get() = if (focusModeEnabled) hiddenAppKeys + focusBlockedAppKeys else hiddenAppKeys
}

@Serializable
data class StillBackupPayload(
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    val appVersion: String = BuildConfig.VERSION_NAME,
    val settings: LauncherSettings = LauncherSettings(),
) {
    companion object {
        const val CURRENT_SCHEMA_VERSION = 1
    }
}
