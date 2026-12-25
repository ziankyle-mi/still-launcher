package com.still.launcher.ui

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.still.launcher.BuildConfig
import com.still.launcher.data.AccentPreset
import com.still.launcher.data.AppEntry
import com.still.launcher.data.AppRepository
import com.still.launcher.data.AppSection
import com.still.launcher.data.BackupManager
import com.still.launcher.data.CaughtNotification
import com.still.launcher.data.ClockFormat
import com.still.launcher.data.FontScalePreset
import com.still.launcher.data.GestureAction
import com.still.launcher.data.GestureSlot
import com.still.launcher.data.GraphicsQuality
import com.still.launcher.data.HomeFolder
import com.still.launcher.data.HomeItem
import com.still.launcher.data.IconStyle
import com.still.launcher.data.LauncherSettings
import com.still.launcher.data.NotificationRule
import com.still.launcher.data.SettingsRepository
import com.still.launcher.data.StillWallpaper
import com.still.launcher.data.ThemePolarity
import com.still.launcher.data.WallpaperStorage
import com.still.launcher.domain.AppSearchMatcher
import com.still.launcher.domain.QuickSearchUtility
import com.still.launcher.domain.SearchUtilityResolver
import com.still.launcher.util.NotificationFilterEngine
import com.still.launcher.util.StillLockAccessibilityService
import com.still.launcher.util.StillNotificationListenerService
import com.still.launcher.util.SystemActions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class LauncherDestination {
    HOME,
    ALL_APPS,
    SEARCH,
    SETTINGS,
}

enum class SettingsPage(val title: String) {
    ROOT("Settings"),
    APPEARANCE("Appearance"),
    HOME("Home"),
    DRAWER("App Drawer"),
    GESTURES("Gestures"),
    FOCUS("Focus"),
    NOTIFICATIONS("Notifications"),
    BACKUP("Backup & Restore"),
    ABOUT("About"),
}

@Immutable
data class LauncherUiState(
    val settings: LauncherSettings = LauncherSettings(),
    val isSettingsLoaded: Boolean = false,
    val isOnboardingReplayActive: Boolean = false,
    val onboardingStep: Int = 0,
    val allApps: List<AppEntry> = emptyList(),
    val favoriteApps: List<AppEntry> = emptyList(),
    val homeItems: List<HomeItem> = emptyList(),
    val drawerSections: List<AppSection> = emptyList(),
    val searchQuery: String = "",
    val searchResults: List<AppEntry> = emptyList(),
    val searchUtilities: List<QuickSearchUtility> = emptyList(),
    val destination: LauncherDestination = LauncherDestination.HOME,
    val settingsPage: SettingsPage = SettingsPage.ROOT,
    val activeActionApp: AppEntry? = null,
    val renamingApp: AppEntry? = null,
    val editingFolder: HomeFolder? = null,
    val mindfulPauseApp: AppEntry? = null,
    val showLockPermissionPrompt: Boolean = false,
    val showHomeCustomizeSheet: Boolean = false,
    val isSleepVeilActive: Boolean = false,
    val statusNotice: String? = null,
    val statusNoticeId: Long = 0L,
    val isDefaultHome: Boolean = false,
    val isLockServiceEnabled: Boolean = false,
    val isNotificationAccessGranted: Boolean = false,
    val quietDigest: List<CaughtNotification> = emptyList(),
    val unreadPackages: Set<String> = emptySet(),
    val wallpaperRevision: Int = 0,
) {
    val showOnboarding: Boolean
        get() = isOnboardingReplayActive || (isSettingsLoaded && !settings.hasCompletedOnboarding)
}

private data class TransientState(
    val searchQuery: String = "",
    val destination: LauncherDestination = LauncherDestination.HOME,
    val settingsPage: SettingsPage = SettingsPage.ROOT,
    val isOnboardingReplayActive: Boolean = false,
    val onboardingStep: Int = 0,
    val activeActionApp: AppEntry? = null,
    val renamingApp: AppEntry? = null,
    val editingFolderId: String? = null,
    val mindfulPauseApp: AppEntry? = null,
    val showLockPermissionPrompt: Boolean = false,
    val showHomeCustomizeSheet: Boolean = false,
    val isSleepVeilActive: Boolean = false,
    val statusNotice: String? = null,
    val statusNoticeId: Long = 0L,
    val isDefaultHome: Boolean = false,
    val isLockServiceEnabled: Boolean = false,
    val isNotificationAccessGranted: Boolean = false,
    val wallpaperRevision: Int = 0,
)

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val appRepository = AppRepository(application)
    private val settingsRepository = SettingsRepository(application)
    private val transient = MutableStateFlow(
        TransientState(
            isDefaultHome = SystemActions.isDefaultLauncher(application),
            isLockServiceEnabled = StillLockAccessibilityService.isEnabled(),
            isNotificationAccessGranted = BuildConfig.HAS_NOTIFICATION_LISTENER &&
                StillNotificationListenerService.isAccessGranted(application),
        ),
    )
    private var noticeJob: Job? = null

    val uiState: StateFlow<LauncherUiState> = combine(
        appRepository.apps,
        settingsRepository.settingsFlow,
        transient,
        NotificationFilterEngine.quietDigest,
        NotificationFilterEngine.unreadPackages,
    ) { rawApps, settings, nav, digest, unreadPkgs ->
        val decoratedApps = rawApps.map { entry ->
            val custom = settings.customLabels[entry.componentKey]
            if (custom != null) entry.copy(customLabel = custom) else entry
        }

        // Keep the live in-memory notification filter synchronized
        NotificationFilterEngine.rulesByPackage = settings.notificationRules
        NotificationFilterEngine.snoozeMinutes = settings.notificationSnoozeMinutes
        NotificationFilterEngine.focusModeActive = settings.focusModeEnabled
        NotificationFilterEngine.silenceFocusApps = settings.silenceFocusAppsNotifications
        NotificationFilterEngine.focusMutedPackages = decoratedApps
            .asSequence()
            .filter { it.componentKey in settings.focusBlockedAppKeys }
            .map { it.packageName }
            .toSet()
        NotificationFilterEngine.labelsByPackage = decoratedApps.associate {
            it.packageName to it.displayLabel
        }

        val byKey = decoratedApps.associateBy { it.componentKey }
        val foldersById = settings.folders.associateBy { it.id }
        val effectiveHidden = settings.effectiveHiddenKeys
        val homeItems = settings.favoriteKeys.mapNotNull { slotKey ->
            val folderId = HomeFolder.folderIdFromKey(slotKey)
            if (folderId != null) {
                val folder = foldersById[folderId] ?: return@mapNotNull null
                val folderApps = folder.appKeys
                    .mapNotNull { byKey[it] }
                    .filterNot { it.componentKey in effectiveHidden }
                HomeItem.Folder(folder = folder, apps = folderApps)
            } else {
                val app = byKey[slotKey] ?: return@mapNotNull null
                if (app.componentKey in effectiveHidden) null else HomeItem.PinnedApp(app)
            }
        }
        val favorites = homeItems.filterIsInstance<HomeItem.PinnedApp>().map { it.entry }
        val sections = AppSearchMatcher.groupBySection(
            apps = decoratedApps,
            hiddenKeys = effectiveHidden,
        )
        val searchResults = AppSearchMatcher.filterAndRank(
            apps = decoratedApps,
            query = nav.searchQuery,
            hiddenKeys = effectiveHidden,
            launchCounts = settings.launchCounts,
        )
        val searchUtilities = SearchUtilityResolver.resolve(nav.searchQuery)

        LauncherUiState(
            settings = settings,
            isSettingsLoaded = true,
            isOnboardingReplayActive = nav.isOnboardingReplayActive,
            onboardingStep = nav.onboardingStep,
            allApps = decoratedApps,
            favoriteApps = favorites,
            homeItems = homeItems,
            drawerSections = sections,
            searchQuery = nav.searchQuery,
            searchResults = searchResults,
            searchUtilities = searchUtilities,
            destination = nav.destination,
            settingsPage = nav.settingsPage,
            activeActionApp = nav.activeActionApp?.let { byKey[it.componentKey] ?: it },
            renamingApp = nav.renamingApp?.let { byKey[it.componentKey] ?: it },
            editingFolder = nav.editingFolderId?.let { foldersById[it] },
            mindfulPauseApp = nav.mindfulPauseApp?.let { byKey[it.componentKey] ?: it },
            showLockPermissionPrompt = nav.showLockPermissionPrompt,
            showHomeCustomizeSheet = nav.showHomeCustomizeSheet,
            isSleepVeilActive = nav.isSleepVeilActive,
            statusNotice = nav.statusNotice,
            statusNoticeId = nav.statusNoticeId,
            isDefaultHome = nav.isDefaultHome,
            isLockServiceEnabled = nav.isLockServiceEnabled,
            isNotificationAccessGranted = nav.isNotificationAccessGranted,
            quietDigest = digest,
            unreadPackages = if (settings.showNotificationDots && BuildConfig.HAS_NOTIFICATION_LISTENER) {
                unreadPkgs
            } else {
                emptySet()
            },
            wallpaperRevision = nav.wallpaperRevision,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LauncherUiState(),
    )

    init {
        viewModelScope.launch {
            combine(appRepository.apps, settingsRepository.settingsFlow) { apps, settings ->
                apps to settings
            }.collect { (apps, settings) ->
                if (!settings.hasSeededFavorites && apps.isNotEmpty()) {
                    val seeded = AppSearchMatcher.seedDefaultFavorites(apps, maxCount = 5)
                    settingsRepository.update {
                        if (it.hasSeededFavorites) it
                        else it.copy(favoriteKeys = seeded, hasSeededFavorites = true)
                    }
                }
            }
        }
    }

    fun refreshEnvironment() {
        appRepository.refresh()
        transient.value = transient.value.copy(
            isDefaultHome = SystemActions.isDefaultLauncher(getApplication()),
            isLockServiceEnabled = StillLockAccessibilityService.isEnabled(),
            isNotificationAccessGranted = BuildConfig.HAS_NOTIFICATION_LISTENER &&
                StillNotificationListenerService.isAccessGranted(getApplication()),
        )
    }

    fun navigateTo(destination: LauncherDestination) {
        val currentSettings = uiState.value.settings
        if (currentSettings.focusModeEnabled &&
            currentSettings.focusFavoritesOnlyLock &&
            (destination == LauncherDestination.ALL_APPS || destination == LauncherDestination.SEARCH)
        ) {
            return
        }
        transient.value = transient.value.copy(
            destination = destination,
            settingsPage = if (destination == LauncherDestination.SETTINGS) SettingsPage.ROOT else transient.value.settingsPage,
            searchQuery = if (destination == LauncherDestination.SEARCH) transient.value.searchQuery else "",
            activeActionApp = null,
        )
    }

    fun navigateToSettingsPage(page: SettingsPage) {
        transient.value = transient.value.copy(
            destination = LauncherDestination.SETTINGS,
            settingsPage = page,
        )
    }

    fun onBackPressed(): Boolean {
        val current = transient.value
        val onboardingVisible = uiState.value.showOnboarding
        return when {
            onboardingVisible -> {
                when {
                    current.onboardingStep > 0 -> {
                        transient.value = current.copy(onboardingStep = current.onboardingStep - 1)
                        true
                    }
                    current.isOnboardingReplayActive -> {
                        transient.value = current.copy(
                            isOnboardingReplayActive = false,
                            onboardingStep = 0,
                        )
                        true
                    }
                    else -> true
                }
            }
            current.isSleepVeilActive -> {
                transient.value = current.copy(isSleepVeilActive = false)
                true
            }
            current.editingFolderId != null -> {
                transient.value = current.copy(editingFolderId = null)
                true
            }
            current.showHomeCustomizeSheet -> {
                transient.value = current.copy(showHomeCustomizeSheet = false)
                true
            }
            current.showLockPermissionPrompt -> {
                transient.value = current.copy(showLockPermissionPrompt = false)
                true
            }
            current.mindfulPauseApp != null -> {
                transient.value = current.copy(mindfulPauseApp = null)
                true
            }
            current.renamingApp != null -> {
                transient.value = current.copy(renamingApp = null)
                true
            }
            current.activeActionApp != null -> {
                transient.value = current.copy(activeActionApp = null)
                true
            }
            current.destination == LauncherDestination.SETTINGS && current.settingsPage != SettingsPage.ROOT -> {
                transient.value = current.copy(settingsPage = SettingsPage.ROOT)
                true
            }
            current.destination != LauncherDestination.HOME -> {
                transient.value = current.copy(
                    destination = LauncherDestination.HOME,
                    searchQuery = "",
                    settingsPage = SettingsPage.ROOT,
                )
                true
            }
            else -> false
        }
    }

    fun onHomeKeyIntent() {
        transient.value = transient.value.copy(
            destination = LauncherDestination.HOME,
            settingsPage = SettingsPage.ROOT,
            searchQuery = "",
            activeActionApp = null,
            renamingApp = null,
            editingFolderId = null,
            mindfulPauseApp = null,
            showLockPermissionPrompt = false,
            showHomeCustomizeSheet = false,
            isSleepVeilActive = false,
        )
    }

    fun nextOnboardingStep() {
        val step = transient.value.onboardingStep
        if (step >= 3) {
            completeOnboarding()
        } else {
            transient.value = transient.value.copy(onboardingStep = step + 1)
        }
    }

    fun previousOnboardingStep() {
        val step = transient.value.onboardingStep
        if (step > 0) {
            transient.value = transient.value.copy(onboardingStep = step - 1)
        }
    }

    fun skipOnboarding() {
        completeOnboarding()
    }

    fun completeOnboarding() {
        val wasReplay = transient.value.isOnboardingReplayActive
        transient.value = transient.value.copy(
            isOnboardingReplayActive = false,
            onboardingStep = 0,
            destination = LauncherDestination.HOME,
            settingsPage = SettingsPage.ROOT,
        )
        if (!uiState.value.settings.hasCompletedOnboarding) {
            updateSettings { it.copy(hasCompletedOnboarding = true) }
        }
        if (wasReplay) {
            showNotice("Setup guide complete.")
        }
    }

    fun replayOnboarding() {
        transient.value = transient.value.copy(
            isOnboardingReplayActive = true,
            onboardingStep = 0,
        )
    }

    fun updateSearchQuery(query: String) {
        transient.value = transient.value.copy(searchQuery = query)
        val state = uiState.value
        if (state.settings.autoLaunchSingleMatch && query.trim().length >= 2) {
            val utilities = SearchUtilityResolver.resolve(query)
            val hasDirectUtility = utilities.any {
                it is QuickSearchUtility.Calculation || it is QuickSearchUtility.DialNumber
            }
            if (hasDirectUtility) return
            val matches = AppSearchMatcher.filterAndRank(
                apps = state.allApps,
                query = query,
                hiddenKeys = state.settings.effectiveHiddenKeys,
                launchCounts = state.settings.launchCounts,
            )
            if (matches.size == 1) {
                requestAppLaunch(matches.first())
            }
        }
    }

    fun launchTopSearchMatch() {
        val state = uiState.value
        val directUtility = state.searchUtilities.firstOrNull {
            it is QuickSearchUtility.Calculation || it is QuickSearchUtility.DialNumber
        }
        val topApp = state.searchResults.firstOrNull()
        when {
            directUtility != null -> executeSearchUtility(directUtility)
            topApp != null -> requestAppLaunch(topApp)
            state.searchUtilities.isNotEmpty() -> executeSearchUtility(state.searchUtilities.first())
        }
    }

    fun executeSearchUtility(utility: QuickSearchUtility) {
        when (utility) {
            is QuickSearchUtility.Calculation -> {
                val copied = SystemActions.copyToClipboard(
                    context = getApplication(),
                    label = "still. calculation",
                    text = utility.result,
                )
                showNotice(if (copied) "Copied ${utility.result}." else "= ${utility.result}")
            }

            is QuickSearchUtility.DialNumber -> {
                val opened = SystemActions.dialNumber(getApplication(), utility.dialUri)
                if (opened) {
                    transient.value = transient.value.copy(
                        destination = LauncherDestination.HOME,
                        searchQuery = "",
                    )
                } else {
                    showNotice("Could not open dialer.")
                }
            }

            is QuickSearchUtility.SettingsShortcut -> {
                val page = runCatching { SettingsPage.valueOf(utility.targetKey) }
                    .getOrDefault(SettingsPage.ROOT)
                transient.value = transient.value.copy(
                    destination = LauncherDestination.SETTINGS,
                    settingsPage = page,
                    searchQuery = "",
                )
            }
        }
    }

    fun requestAppLaunch(entry: AppEntry, bypassFocusBlock: Boolean = false) {
        val settings = uiState.value.settings
        if (!bypassFocusBlock &&
            settings.focusModeEnabled &&
            entry.componentKey in settings.focusBlockedAppKeys
        ) {
            showNotice("${entry.displayLabel} is muted in Focus mode.")
            return
        }
        val needsPause = settings.mindfulPauseSeconds > 0 &&
            entry.componentKey in settings.pausedAppKeys
        if (needsPause) {
            transient.value = transient.value.copy(
                mindfulPauseApp = entry,
                activeActionApp = null,
            )
        } else {
            launchAppImmediately(entry)
        }
    }

    fun confirmMindfulLaunch() {
        val app = transient.value.mindfulPauseApp ?: return
        transient.value = transient.value.copy(mindfulPauseApp = null)
        launchAppImmediately(app)
    }

    fun dismissMindfulPause() {
        transient.value = transient.value.copy(mindfulPauseApp = null)
    }

    private fun launchAppImmediately(entry: AppEntry) {
        val info = appRepository.resolveActivityInfo(entry.componentKey)
        val launched = SystemActions.launchApp(getApplication(), entry, info)
        if (launched) {
            viewModelScope.launch {
                settingsRepository.update { current ->
                    val nextCount = (current.launchCounts[entry.componentKey] ?: 0) + 1
                    current.copy(launchCounts = current.launchCounts + (entry.componentKey to nextCount))
                }
            }
            transient.value = transient.value.copy(
                destination = LauncherDestination.HOME,
                searchQuery = "",
                activeActionApp = null,
            )
        } else {
            showNotice("Could not launch ${entry.displayLabel}.")
        }
    }

    fun triggerGesture(slot: GestureSlot) {
        val settings = uiState.value.settings
        when (settings.actionFor(slot)) {
            GestureAction.NONE -> Unit
            GestureAction.OPEN_DRAWER -> {
                if (settings.autoOpenKeyboardOnDrawer) {
                    navigateTo(LauncherDestination.SEARCH)
                } else {
                    navigateTo(LauncherDestination.ALL_APPS)
                }
            }
            GestureAction.OPEN_SEARCH -> navigateTo(LauncherDestination.SEARCH)
            GestureAction.EXPAND_NOTIFICATIONS -> SystemActions.expandNotificationShade(getApplication())
            GestureAction.LOCK_SCREEN -> requestLockScreen()
            GestureAction.TOGGLE_FOCUS_MODE -> toggleFocusMode()
            GestureAction.OPEN_SETTINGS -> navigateTo(LauncherDestination.SETTINGS)
            GestureAction.LAUNCH_APP -> {
                val targetKey = settings.gestureAppTargets[slot.name]
                val targetApp = uiState.value.allApps.firstOrNull { it.componentKey == targetKey }
                if (targetApp != null) {
                    requestAppLaunch(targetApp)
                } else {
                    showNotice("No app assigned to ${slot.label.lowercase()}.")
                }
            }
        }
    }

    fun requestLockScreen() {
        if (BuildConfig.HAS_ACCESSIBILITY_LOCK) {
            if (!StillLockAccessibilityService.lockScreenNow()) {
                transient.value = transient.value.copy(showLockPermissionPrompt = true)
            }
        } else {
            transient.value = transient.value.copy(isSleepVeilActive = true)
        }
    }

    fun dismissSleepVeil() {
        if (transient.value.isSleepVeilActive) {
            transient.value = transient.value.copy(isSleepVeilActive = false)
        }
    }

    fun dismissLockPermissionPrompt() {
        transient.value = transient.value.copy(showLockPermissionPrompt = false)
    }

    fun openAccessibilitySettings() {
        transient.value = transient.value.copy(showLockPermissionPrompt = false)
        StillLockAccessibilityService.openAccessibilitySettings(getApplication())
    }

    fun setCustomWallpaperFromUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            val saved = WallpaperStorage.saveFromUri(context, uri)
            saved.fold(
                onSuccess = { path ->
                    settingsRepository.update { it.copy(customWallpaperPath = path) }
                    transient.value = transient.value.copy(
                        wallpaperRevision = transient.value.wallpaperRevision + 1,
                    )
                    showNotice("Wallpaper updated.")
                },
                onFailure = { err ->
                    showNotice(err.message ?: "Could not load image.")
                },
            )
        }
    }

    fun clearCustomWallpaper() {
        viewModelScope.launch {
            WallpaperStorage.clear(getApplication())
            settingsRepository.update { it.copy(customWallpaperPath = null) }
            transient.value = transient.value.copy(
                wallpaperRevision = transient.value.wallpaperRevision + 1,
            )
            showNotice("Wallpaper cleared.")
        }
    }

    fun setWallpaperDimAlpha(alpha: Float) {
        updateSettings { it.copy(wallpaperDimAlpha = alpha.coerceIn(0.25f, 0.85f)) }
    }

    fun openAppActions(entry: AppEntry) {
        transient.value = transient.value.copy(activeActionApp = entry)
    }

    fun dismissAppActions() {
        transient.value = transient.value.copy(activeActionApp = null)
    }

    fun openRenameDialog(entry: AppEntry) {
        transient.value = transient.value.copy(activeActionApp = null, renamingApp = entry)
    }

    fun dismissRenameDialog() {
        transient.value = transient.value.copy(renamingApp = null)
    }

    fun saveCustomLabel(entry: AppEntry, newLabel: String) {
        val trimmed = newLabel.trim()
        transient.value = transient.value.copy(renamingApp = null)
        viewModelScope.launch {
            settingsRepository.update { current ->
                val updated = if (trimmed.isEmpty() || trimmed == entry.rawLabel) {
                    current.customLabels - entry.componentKey
                } else {
                    current.customLabels + (entry.componentKey to trimmed)
                }
                current.copy(customLabels = updated)
            }
        }
        showNotice(if (trimmed.isEmpty()) "Label reset." else "Renamed to $trimmed.")
    }

    fun toggleFavorite(entry: AppEntry) {
        transient.value = transient.value.copy(activeActionApp = null)
        val currentlyFav = entry.componentKey in uiState.value.settings.favoriteKeys
        viewModelScope.launch {
            settingsRepository.update { current ->
                val list = current.favoriteKeys.toMutableList()
                if (entry.componentKey in list) {
                    list.remove(entry.componentKey)
                } else {
                    if (list.size >= MAX_HOME_SLOTS) {
                        return@update current
                    }
                    list.add(entry.componentKey)
                }
                current.copy(favoriteKeys = list, hasSeededFavorites = true)
            }
        }
        if (!currentlyFav && uiState.value.settings.favoriteKeys.size >= MAX_HOME_SLOTS) {
            showNotice("Home holds up to $MAX_HOME_SLOTS items.")
        } else {
            showNotice(if (currentlyFav) "Removed from Home." else "Pinned to Home.")
        }
    }

    fun moveFavorite(componentKey: String, delta: Int) {
        viewModelScope.launch {
            settingsRepository.update { current ->
                val list = current.favoriteKeys.toMutableList()
                val idx = list.indexOf(componentKey)
                val target = (idx + delta).coerceIn(0, (list.size - 1).coerceAtLeast(0))
                if (idx >= 0 && idx != target) {
                    val item = list.removeAt(idx)
                    list.add(target, item)
                }
                current.copy(favoriteKeys = list)
            }
        }
    }

    fun createFolder(name: String, openEditorAfter: Boolean = true) {
        val cleanName = name.trim().ifEmpty { "Folder" }
        if (uiState.value.settings.favoriteKeys.size >= MAX_HOME_SLOTS) {
            showNotice("Home holds up to $MAX_HOME_SLOTS items.")
            return
        }
        val id = "f_${System.currentTimeMillis()}"
        val folder = HomeFolder(id = id, name = cleanName, appKeys = emptyList())
        viewModelScope.launch {
            settingsRepository.update { current ->
                if (current.favoriteKeys.size >= MAX_HOME_SLOTS) return@update current
                current.copy(
                    folders = current.folders + folder,
                    favoriteKeys = current.favoriteKeys + folder.homeSlotKey,
                    hasSeededFavorites = true,
                )
            }
            if (openEditorAfter) {
                transient.value = transient.value.copy(
                    showHomeCustomizeSheet = false,
                    editingFolderId = id,
                )
            }
        }
        showNotice("Folder \"$cleanName\" created.")
    }

    fun openFolderEditor(folderId: String) {
        transient.value = transient.value.copy(
            showHomeCustomizeSheet = false,
            editingFolderId = folderId,
        )
    }

    fun dismissFolderEditor() {
        transient.value = transient.value.copy(editingFolderId = null)
    }

    fun renameFolder(folderId: String, newName: String) {
        val trimmed = newName.trim()
        if (trimmed.isEmpty()) return
        updateSettings { current ->
            current.copy(
                folders = current.folders.map { folder ->
                    if (folder.id == folderId) folder.copy(name = trimmed) else folder
                },
            )
        }
    }

    fun toggleAppInFolder(folderId: String, componentKey: String) {
        updateSettings { current ->
            current.copy(
                folders = current.folders.map { folder ->
                    if (folder.id != folderId) {
                        folder
                    } else {
                        val nextKeys = if (componentKey in folder.appKeys) {
                            folder.appKeys - componentKey
                        } else {
                            folder.appKeys + componentKey
                        }
                        folder.copy(appKeys = nextKeys)
                    }
                },
            )
        }
    }

    fun deleteFolder(folderId: String) {
        val slotKey = "${HomeFolder.FOLDER_KEY_PREFIX}$folderId"
        if (transient.value.editingFolderId == folderId) {
            transient.value = transient.value.copy(editingFolderId = null)
        }
        updateSettings { current ->
            current.copy(
                folders = current.folders.filterNot { it.id == folderId },
                favoriteKeys = current.favoriteKeys - slotKey,
            )
        }
        showNotice("Folder removed.")
    }

    companion object {
        const val MAX_HOME_SLOTS = 10
        const val STATUS_NOTICE_DURATION_MS = 2_200L
    }

    fun toggleHiddenApp(entry: AppEntry) {
        transient.value = transient.value.copy(activeActionApp = null)
        val isHidden = entry.componentKey in uiState.value.settings.hiddenAppKeys
        viewModelScope.launch {
            settingsRepository.update { current ->
                val nextHidden = if (entry.componentKey in current.hiddenAppKeys) {
                    current.hiddenAppKeys - entry.componentKey
                } else {
                    current.hiddenAppKeys + entry.componentKey
                }
                val nextFavs = if (entry.componentKey in nextHidden) {
                    current.favoriteKeys - entry.componentKey
                } else {
                    current.favoriteKeys
                }
                current.copy(hiddenAppKeys = nextHidden, favoriteKeys = nextFavs)
            }
        }
        showNotice(if (isHidden) "${entry.displayLabel} restored." else "${entry.displayLabel} hidden.")
    }

    fun toggleFocusBlockedApp(entry: AppEntry) {
        transient.value = transient.value.copy(activeActionApp = null)
        val isBlocked = entry.componentKey in uiState.value.settings.focusBlockedAppKeys
        viewModelScope.launch {
            settingsRepository.update { current ->
                val next = if (entry.componentKey in current.focusBlockedAppKeys) {
                    current.focusBlockedAppKeys - entry.componentKey
                } else {
                    current.focusBlockedAppKeys + entry.componentKey
                }
                current.copy(focusBlockedAppKeys = next)
            }
        }
        showNotice(
            if (isBlocked) "${entry.displayLabel} allowed in Focus."
            else "${entry.displayLabel} muted during Focus.",
        )
    }

    fun togglePausedApp(entry: AppEntry) {
        transient.value = transient.value.copy(activeActionApp = null)
        val isPaused = entry.componentKey in uiState.value.settings.pausedAppKeys
        viewModelScope.launch {
            settingsRepository.update { current ->
                val next = if (entry.componentKey in current.pausedAppKeys) {
                    current.pausedAppKeys - entry.componentKey
                } else {
                    current.pausedAppKeys + entry.componentKey
                }
                current.copy(pausedAppKeys = next)
            }
        }
        showNotice(
            if (isPaused) "Pause removed for ${entry.displayLabel}."
            else "Mindful pause on ${entry.displayLabel}.",
        )
    }

    fun openAppInfo(entry: AppEntry) {
        transient.value = transient.value.copy(activeActionApp = null)
        SystemActions.openAppInfo(
            getApplication(),
            entry,
            appRepository.resolveActivityInfo(entry.componentKey),
        )
    }

    fun uninstallApp(entry: AppEntry) {
        transient.value = transient.value.copy(activeActionApp = null)
        SystemActions.uninstallApp(getApplication(), entry)
    }

    fun openClock() = SystemActions.openClockApp(getApplication())
    fun openCalendar() = SystemActions.openCalendarApp(getApplication())
    fun openDefaultHomeSettings() = SystemActions.openDefaultHomeSettings(getApplication())

    // Settings mutators
    fun setPolarity(polarity: ThemePolarity) = updateSettings { it.copy(polarity = polarity) }
    fun setAccent(accent: AccentPreset) = updateSettings { it.copy(accent = accent) }
    fun setIconStyle(style: IconStyle) = updateSettings { it.copy(iconStyle = style) }
    fun setFontScale(scale: FontScalePreset) = updateSettings { it.copy(fontScale = scale) }
    fun setGraphicsQuality(quality: GraphicsQuality) {
        updateSettings { it.copy(graphicsQuality = quality) }
        showNotice("Graphics: ${quality.label}.")
    }

    fun openHomeCustomize() {
        transient.value = transient.value.copy(
            showHomeCustomizeSheet = true,
            activeActionApp = null,
        )
    }

    fun dismissHomeCustomize() {
        transient.value = transient.value.copy(showHomeCustomizeSheet = false)
    }

    fun openSettingsFromCustomize() {
        transient.value = transient.value.copy(
            showHomeCustomizeSheet = false,
            destination = LauncherDestination.SETTINGS,
            settingsPage = SettingsPage.ROOT,
        )
    }

    fun setShowGeometryBackdrop(show: Boolean) = updateSettings {
        it.copy(
            showGeometryBackdrop = show,
            wallpaperPreset = if (!show) StillWallpaper.NONE else if (it.wallpaperPreset == StillWallpaper.NONE) StillWallpaper.QUIET_GEOMETRY else it.wallpaperPreset,
        )
    }

    fun setWallpaperPreset(preset: StillWallpaper) {
        viewModelScope.launch {
            val hadCustom = !uiState.value.settings.customWallpaperPath.isNullOrBlank()
            if (hadCustom) {
                WallpaperStorage.clear(getApplication())
            }
            settingsRepository.update {
                it.copy(
                    wallpaperPreset = preset,
                    showGeometryBackdrop = preset != StillWallpaper.NONE,
                    customWallpaperPath = null,
                )
            }
            if (hadCustom) {
                transient.value = transient.value.copy(
                    wallpaperRevision = transient.value.wallpaperRevision + 1,
                )
            }
        }
        showNotice("Wallpaper: ${preset.label}.")
    }
    fun setUse24HourClock(use24h: Boolean) = updateSettings { it.copy(use24HourClock = use24h) }
    fun setClockFormat(format: ClockFormat) {
        updateSettings { it.copy(clockFormat = format) }
        showNotice("Clock: ${format.label}.")
    }
    fun setShowClock(show: Boolean) = updateSettings { it.copy(showClock = show) }
    fun setShowDate(show: Boolean) = updateSettings { it.copy(showDate = show) }
    fun setShowBattery(show: Boolean) = updateSettings { it.copy(showBattery = show) }
    fun setShowHomeIcons(show: Boolean) = updateSettings { it.copy(showHomeIcons = show) }
    fun setShowNotificationDots(show: Boolean) = updateSettings { it.copy(showNotificationDots = show) }
    fun resetCustomLabel(componentKey: String) {
        updateSettings { it.copy(customLabels = it.customLabels - componentKey) }
        showNotice("Label reset.")
    }
    fun setShowDrawerIcons(show: Boolean) = updateSettings { it.copy(showDrawerIcons = show) }
    fun setShowAlphabetIndex(show: Boolean) = updateSettings { it.copy(showAlphabetIndex = show) }
    fun setAutoOpenKeyboardOnDrawer(auto: Boolean) = updateSettings { it.copy(autoOpenKeyboardOnDrawer = auto) }
    fun setAutoLaunchSingleMatch(auto: Boolean) = updateSettings { it.copy(autoLaunchSingleMatch = auto) }
    fun setGestureAction(slot: GestureSlot, action: GestureAction) = updateSettings { it.withAction(slot, action) }
    fun setGestureAppTarget(slot: GestureSlot, componentKey: String) = updateSettings {
        it.copy(gestureAppTargets = it.gestureAppTargets + (slot.name to componentKey))
    }

    fun toggleFocusMode() {
        val next = !uiState.value.settings.focusModeEnabled
        updateSettings { it.copy(focusModeEnabled = next) }
        showNotice(if (next) "Focus mode on." else "Focus mode off.")
    }

    fun setFocusMode(enabled: Boolean) {
        updateSettings { it.copy(focusModeEnabled = enabled) }
        showNotice(if (enabled) "Focus mode on." else "Focus mode off.")
    }

    fun setFocusFavoritesOnlyLock(lock: Boolean) = updateSettings { it.copy(focusFavoritesOnlyLock = lock) }
    fun setMindfulPauseSeconds(seconds: Int) = updateSettings { it.copy(mindfulPauseSeconds = seconds) }

    fun setNotificationRule(packageName: String, rule: NotificationRule) {
        updateSettings { current ->
            val updated = if (rule == NotificationRule.ALLOW) {
                current.notificationRules - packageName
            } else {
                current.notificationRules + (packageName to rule)
            }
            current.copy(notificationRules = updated)
        }
    }

    fun setNotificationSnoozeMinutes(minutes: Int) {
        updateSettings { it.copy(notificationSnoozeMinutes = minutes.coerceIn(5, 480)) }
    }

    fun setSilenceFocusAppsNotifications(enabled: Boolean) {
        updateSettings { it.copy(silenceFocusAppsNotifications = enabled) }
    }

    fun openNotificationAccessSettings() {
        StillNotificationListenerService.openNotificationAccessSettings(getApplication())
    }

    fun openAppNotificationSettings(packageName: String) {
        SystemActions.openAppNotificationSettings(getApplication(), packageName)
    }

    fun openSystemNotificationSettings() {
        SystemActions.openSystemNotificationSettings(getApplication())
    }

    fun openDoNotDisturbSettings() {
        SystemActions.openDoNotDisturbSettings(getApplication())
    }

    fun dismissDigestItem(key: String) {
        NotificationFilterEngine.dismissDigestItem(key)
    }

    fun clearQuietDigest() {
        NotificationFilterEngine.clearDigest()
        showNotice("Quiet digest cleared.")
    }

    fun launchPackage(packageName: String) {
        val entry = uiState.value.allApps.firstOrNull { it.packageName == packageName }
        if (entry != null) {
            requestAppLaunch(entry, bypassFocusBlock = true)
        }
    }

    fun exportBackupToUri(uri: Uri) {
        viewModelScope.launch {
            val payload = BackupManager.exportToJson(uiState.value.settings)
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    getApplication<Application>().contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(payload.toByteArray(Charsets.UTF_8))
                    } ?: error("Cannot write to selected file.")
                }
            }
            showNotice(if (result.isSuccess) "Backup exported." else "Export failed.")
        }
    }

    fun importBackupFromUri(uri: Uri) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val raw = getApplication<Application>().contentResolver.openInputStream(uri)?.use { input ->
                        input.bufferedReader(Charsets.UTF_8).readText()
                    } ?: error("Cannot read selected file.")
                    BackupManager.importFromJson(raw).getOrThrow()
                }
            }
            result.fold(
                onSuccess = { imported ->
                    settingsRepository.replaceAll(imported)
                    showNotice("Backup restored.")
                },
                onFailure = { err ->
                    showNotice(err.message ?: "Invalid backup file.")
                },
            )
        }
    }

    fun resetAllSettings() {
        viewModelScope.launch {
            WallpaperStorage.clear(getApplication())
            val seeded = AppSearchMatcher.seedDefaultFavorites(uiState.value.allApps, maxCount = 5)
            settingsRepository.replaceAll(
                LauncherSettings(
                    favoriteKeys = seeded,
                    hasSeededFavorites = true,
                    hasCompletedOnboarding = true,
                ),
            )
            transient.value = transient.value.copy(
                wallpaperRevision = transient.value.wallpaperRevision + 1,
            )
            showNotice("Settings reset to defaults.")
        }
    }

    suspend fun loadSystemIcon(componentKey: String): ImageBitmap? =
        appRepository.loadSystemIcon(componentKey)

    private fun updateSettings(transform: (LauncherSettings) -> LauncherSettings) {
        viewModelScope.launch {
            settingsRepository.update(transform)
        }
    }

    private fun showNotice(message: String) {
        noticeJob?.cancel()
        val nextId = transient.value.statusNoticeId + 1L
        transient.value = transient.value.copy(
            statusNotice = message,
            statusNoticeId = nextId,
        )
        noticeJob = viewModelScope.launch {
            delay(STATUS_NOTICE_DURATION_MS)
            if (transient.value.statusNoticeId == nextId) {
                transient.value = transient.value.copy(statusNotice = null)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        appRepository.dispose()
    }
}
