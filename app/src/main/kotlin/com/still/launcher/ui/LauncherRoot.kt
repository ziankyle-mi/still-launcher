package com.still.launcher.ui

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.still.launcher.BuildConfig
import com.still.launcher.data.NotificationRule
import com.still.launcher.data.ThemePolarity
import com.still.launcher.ui.components.AppActionSheet
import com.still.launcher.ui.components.BatchUninstallConfirmDialog
import com.still.launcher.ui.components.FolderEditorSheet
import com.still.launcher.ui.components.HomeCustomizeSheet
import com.still.launcher.ui.components.LockAccessibilityDialog
import com.still.launcher.ui.components.MindfulPauseDialog
import com.still.launcher.ui.components.RenameAppDialog
import com.still.launcher.ui.drawer.AllAppsScreen
import com.still.launcher.ui.home.HomeScreen
import com.still.launcher.ui.onboarding.OnboardingScreen
import com.still.launcher.ui.search.SearchScreen
import com.still.launcher.ui.settings.SettingsRootScreen
import com.still.launcher.ui.settings.SettingsSubScreenHost
import com.still.launcher.ui.theme.StillEaseOut
import com.still.launcher.ui.theme.StillLauncherTheme
import com.still.launcher.ui.theme.StillTheme
import kotlinx.coroutines.CancellationException

@Composable
fun LauncherRoot(
    viewModel: LauncherViewModel,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val settings = uiState.settings

    // Sync system status & navigation bar icon contrast with current polarity
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val useDarkIcons = settings.polarity == ThemePolarity.PAPER
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = useDarkIcons
            controller.isAppearanceLightNavigationBars = useDarkIcons
        }
    }

    val canNavigateBack = uiState.showOnboarding ||
        uiState.destination != LauncherDestination.HOME ||
        uiState.isDrawerSelectionMode ||
        uiState.pendingBatchUninstallApps.isNotEmpty() ||
        uiState.activeActionApp != null ||
        uiState.renamingApp != null ||
        uiState.editingFolder != null ||
        uiState.mindfulPauseApp != null ||
        uiState.showLockPermissionPrompt ||
        uiState.showHomeCustomizeSheet ||
        uiState.isSleepVeilActive

    var predictiveBackProgress by remember { mutableFloatStateOf(0f) }

    // Home screen intercepts Back cleanly without exiting the launcher
    BackHandler(enabled = !canNavigateBack) {
        // Stay on Home
    }

    // Android 14-16 live Predictive Back gesture tracking for All Apps, Search, and Settings
    PredictiveBackHandler(enabled = canNavigateBack) { progressFlow ->
        try {
            progressFlow.collect { backEvent ->
                predictiveBackProgress = backEvent.progress
            }
            predictiveBackProgress = 0f
            viewModel.onBackPressed()
        } catch (_: CancellationException) {
            predictiveBackProgress = 0f
        }
    }

    StillLauncherTheme(
        polarity = settings.polarity,
        accentPreset = settings.accent,
        fontScale = settings.fontScale,
        graphicsQuality = settings.graphicsQuality,
    ) {
        val colors = StillTheme.colors
        val motion = StillTheme.motion

        val hasBottomNotice = !uiState.statusNotice.isNullOrBlank() || uiState.activeUninstallBatch != null

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.background),
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                AnimatedContent(
                    targetState = Triple(uiState.showOnboarding, uiState.destination, uiState.settingsPage),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .graphicsLayer {
                            if (predictiveBackProgress > 0f && motion.transitionMs > 0) {
                                val p = predictiveBackProgress.coerceIn(0f, 1f)
                                val scale = 1f - (p * 0.055f)
                                scaleX = scale
                                scaleY = scale
                                translationX = p * 36f
                                alpha = 1f - (p * 0.16f)
                            }
                        },
                    transitionSpec = {
                        val dur = motion.transitionMs
                        when {
                            dur <= 70 -> {
                                fadeIn(tween(dur, easing = StillEaseOut)) togetherWith
                                    fadeOut(tween((dur - 20).coerceAtLeast(0), easing = StillEaseOut))
                            }

                            motion.enableDirectionalScale -> {
                                val enteringHome = !targetState.first && targetState.second == LauncherDestination.HOME
                                val slideOffset: (Int) -> Int = { fullHeight ->
                                    if (enteringHome) -fullHeight / 28 else fullHeight / 24
                                }
                                (fadeIn(tween(dur, easing = StillEaseOut)) +
                                    slideInVertically(tween(dur, easing = StillEaseOut), slideOffset) +
                                    scaleIn(tween(dur, easing = StillEaseOut), initialScale = 0.985f))
                                    .togetherWith(
                                        fadeOut(tween((dur - 50).coerceAtLeast(40), easing = StillEaseOut)) +
                                            scaleOut(tween(dur, easing = StillEaseOut), targetScale = 0.99f),
                                    )
                            }

                            else -> {
                                (fadeIn(tween(dur, easing = StillEaseOut)) +
                                    slideInVertically(tween(dur, easing = StillEaseOut)) { it / 28 })
                                    .togetherWith(
                                        fadeOut(tween((dur - 40).coerceAtLeast(40), easing = StillEaseOut)),
                                    )
                            }
                        }
                    },
                    label = "still_screen_transition",
                ) { (showOnboarding, destination, settingsPage) ->
                    if (showOnboarding) {
                        OnboardingScreen(
                            uiState = uiState,
                            onOpenDefaultHome = viewModel::openDefaultHomeSettings,
                            onToggleFavorite = viewModel::toggleFavorite,
                            onSelectPolarity = viewModel::setPolarity,
                            onSelectAccent = viewModel::setAccent,
                            onSelectGraphicsQuality = viewModel::setGraphicsQuality,
                            onBack = viewModel::previousOnboardingStep,
                            onNext = viewModel::nextOnboardingStep,
                            onSkip = viewModel::skipOnboarding,
                        )
                    } else {
                        when (destination) {
                            LauncherDestination.HOME -> HomeScreen(
                                settings = settings,
                                wallpaperRevision = uiState.wallpaperRevision,
                                homeItems = uiState.homeItems,
                                unreadPackages = uiState.unreadPackages,
                                hasBottomNotice = hasBottomNotice,
                                loadSystemIcon = viewModel::loadSystemIcon,
                                onAppClick = viewModel::requestAppLaunch,
                                onAppLongClick = viewModel::openAppActions,
                                onEditFolder = viewModel::openFolderEditor,
                                onGesture = viewModel::triggerGesture,
                                onCustomizeHome = viewModel::openHomeCustomize,
                                onOpenClock = viewModel::openClock,
                                onOpenCalendar = viewModel::openCalendar,
                            )

                            LauncherDestination.ALL_APPS -> AllAppsScreen(
                                settings = settings,
                                sections = uiState.drawerSections,
                                unreadPackages = uiState.unreadPackages,
                                selectionMode = uiState.isDrawerSelectionMode,
                                selectedAppKeys = uiState.selectedDrawerAppKeys,
                                hasBottomNotice = hasBottomNotice,
                                loadSystemIcon = viewModel::loadSystemIcon,
                                onAppClick = viewModel::requestAppLaunch,
                                onAppLongClick = viewModel::openAppActions,
                                onEnterSelectionMode = { viewModel.enterDrawerSelectionMode() },
                                onToggleAppSelection = viewModel::toggleDrawerAppSelection,
                                onClearSelection = viewModel::clearDrawerSelection,
                                onExitSelectionMode = viewModel::exitDrawerSelectionMode,
                                onBatchHideSelected = { viewModel.hideApps(uiState.selectedDrawerAppKeys) },
                                onBatchUninstallSelected = viewModel::requestBatchUninstallFromSelection,
                                onOpenSearch = { viewModel.navigateTo(LauncherDestination.SEARCH) },
                                onOpenSettings = { viewModel.navigateTo(LauncherDestination.SETTINGS) },
                                onClose = { viewModel.onBackPressed() },
                            )

                            LauncherDestination.SEARCH -> SearchScreen(
                                settings = settings,
                                apps = uiState.allApps,
                                unreadPackages = uiState.unreadPackages,
                                hasBottomNotice = hasBottomNotice,
                                loadSystemIcon = viewModel::loadSystemIcon,
                                onUtilityClick = viewModel::executeSearchUtility,
                                onAppClick = viewModel::requestAppLaunch,
                                onAppLongClick = viewModel::openAppActions,
                                onBack = { viewModel.onBackPressed() },
                            )

                            LauncherDestination.SETTINGS -> {
                                if (settingsPage == SettingsPage.ROOT) {
                                    SettingsRootScreen(
                                        onBack = { viewModel.onBackPressed() },
                                        onSelectPage = viewModel::navigateToSettingsPage,
                                        quietDigestCount = uiState.quietDigest.size,
                                        unreadDigestCount = uiState.unreadDigestCount,
                                        hasBottomNotice = hasBottomNotice,
                                    )
                                } else {
                                    SettingsSubScreenHost(
                                        page = settingsPage,
                                        uiState = uiState,
                                        viewModel = viewModel,
                                        onBack = { viewModel.onBackPressed() },
                                        hasBottomNotice = hasBottomNotice,
                                    )
                                }
                            }
                        }
                    }
                }

                // Active batch uninstall queue progress bar with one-tap stop
                UninstallQueueBar(
                    batch = uiState.activeUninstallBatch,
                    onStop = viewModel::cancelBatchUninstall,
                )

                // 01 · Hairline Rule status notice docked cleanly below content (zero overlap / never blocks controls)
                HairlineStatusNotice(
                    message = uiState.statusNotice,
                    noticeId = uiState.statusNoticeId,
                )
            }

            // Long-press Home quick customize sheet (clock format, show/remove elements, add/remove apps & folders)
            if (uiState.showHomeCustomizeSheet) {
                HomeCustomizeSheet(
                    settings = settings,
                    allApps = uiState.allApps,
                    homeItems = uiState.homeItems,
                    onSelectClockFormat = viewModel::setClockFormat,
                    onSelectWallpaperPreset = viewModel::setWallpaperPreset,
                    onSetShowClock = viewModel::setShowClock,
                    onSetShowDate = viewModel::setShowDate,
                    onSetShowBattery = viewModel::setShowBattery,
                    onSetShowHomeIcons = viewModel::setShowHomeIcons,
                    onSetShowNotificationDots = viewModel::setShowNotificationDots,
                    onSetShowGeometry = viewModel::setShowGeometryBackdrop,
                    onToggleFavorite = viewModel::toggleFavorite,
                    onMoveFavorite = viewModel::moveFavorite,
                    onCreateFolder = viewModel::createFolder,
                    onEditFolder = viewModel::openFolderEditor,
                    onDeleteFolder = viewModel::deleteFolder,
                    onOpenSettings = viewModel::openSettingsFromCustomize,
                    onDismiss = viewModel::dismissHomeCustomize,
                )
            }

            // Folder editor sheet (rename, pick apps, delete)
            uiState.editingFolder?.let { folder ->
                FolderEditorSheet(
                    folder = folder,
                    allApps = uiState.allApps,
                    hiddenKeys = settings.hiddenAppKeys,
                    onRename = { newName -> viewModel.renameFolder(folder.id, newName) },
                    onToggleApp = { appKey -> viewModel.toggleAppInFolder(folder.id, appKey) },
                    onDelete = { viewModel.deleteFolder(folder.id) },
                    onDismiss = viewModel::dismissFolderEditor,
                )
            }

            // Long-press app action sheet
            uiState.activeActionApp?.let { targetApp ->
                AppActionSheet(
                    entry = targetApp,
                    isFavorite = targetApp.componentKey in settings.favoriteKeys,
                    isHidden = targetApp.componentKey in settings.hiddenAppKeys,
                    isFocusBlocked = targetApp.componentKey in settings.focusBlockedAppKeys,
                    isMindfulPaused = targetApp.componentKey in settings.pausedAppKeys,
                    showNotificationMute = BuildConfig.HAS_NOTIFICATION_LISTENER,
                    isNotificationsMuted = settings.notificationRules[targetApp.packageName] == NotificationRule.HIDE,
                    onToggleFavorite = { viewModel.toggleFavorite(targetApp) },
                    onRename = { viewModel.openRenameDialog(targetApp) },
                    onToggleMuteNotifications = { viewModel.toggleMuteNotifications(targetApp) },
                    onToggleFocusBlock = { viewModel.toggleFocusBlockedApp(targetApp) },
                    onToggleMindfulPause = { viewModel.togglePausedApp(targetApp) },
                    onToggleHide = { viewModel.toggleHiddenApp(targetApp) },
                    onSelectMultiple = { viewModel.enterDrawerSelectionMode(targetApp) },
                    onAppInfo = { viewModel.openAppInfo(targetApp) },
                    onUninstall = { viewModel.uninstallApp(targetApp) },
                    onDismiss = viewModel::dismissAppActions,
                )
            }

            // Batch uninstall confirmation dialog
            if (uiState.pendingBatchUninstallApps.isNotEmpty()) {
                BatchUninstallConfirmDialog(
                    apps = uiState.pendingBatchUninstallApps,
                    onConfirm = viewModel::confirmBatchUninstall,
                    onDismiss = viewModel::dismissBatchUninstallDialog,
                )
            }

            // Rename dialog
            uiState.renamingApp?.let { targetApp ->
                RenameAppDialog(
                    entry = targetApp,
                    onSave = { newName -> viewModel.saveCustomLabel(targetApp, newName) },
                    onDismiss = viewModel::dismissRenameDialog,
                )
            }

            // Mindful pause breath dialog
            uiState.mindfulPauseApp?.let { targetApp ->
                MindfulPauseDialog(
                    entry = targetApp,
                    pauseSeconds = settings.mindfulPauseSeconds,
                    onProceed = viewModel::confirmMindfulLaunch,
                    onCancel = viewModel::dismissMindfulPause,
                )
            }

            // Double-tap lock screen accessibility disclosure dialog
            if (uiState.showLockPermissionPrompt) {
                LockAccessibilityDialog(
                    onOpenSettings = viewModel::openAccessibilitySettings,
                    onDismiss = viewModel::dismissLockPermissionPrompt,
                )
            }

            // Quiet Standby OLED blackout overlay (zero-permission double-tap sleep)
            AnimatedVisibility(
                visible = uiState.isSleepVeilActive,
                enter = fadeIn(tween(motion.transitionMs.coerceAtMost(180), easing = StillEaseOut)),
                exit = fadeOut(tween(motion.microMs.coerceAtMost(120), easing = StillEaseOut)),
            ) {
                QuietStandbyVeil(onWake = viewModel::dismissSleepVeil)
            }
        }
    }
}

@Composable
private fun UninstallQueueBar(
    batch: UninstallBatchState?,
    onStop: () -> Unit,
) {
    val colors = StillTheme.colors
    val typography = StillTheme.typography
    val motion = StillTheme.motion

    AnimatedVisibility(
        visible = batch != null,
        enter = expandVertically(
            animationSpec = tween(motion.microMs, easing = StillEaseOut),
            expandFrom = Alignment.Bottom,
        ) + fadeIn(tween(motion.microMs, easing = StillEaseOut)),
        exit = shrinkVertically(
            animationSpec = tween(motion.microMs, easing = StillEaseOut),
            shrinkTowards = Alignment.Bottom,
        ) + fadeOut(tween(motion.microMs, easing = StillEaseOut)),
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.background)
            .navigationBarsPadding(),
    ) {
        val current = batch ?: return@AnimatedVisibility
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 6.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(colors.hairline),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Uninstalling ${current.stepNumber} of ${current.totalCount} · ${current.currentApp.displayLabel}",
                    style = typography.caption,
                    color = colors.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable(onClick = onStop)
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "STOP",
                        style = typography.sectionLabel,
                        color = colors.accent,
                    )
                }
            }
        }
    }
}

@Composable
private fun HairlineStatusNotice(
    message: String?,
    noticeId: Long,
    modifier: Modifier = Modifier,
) {
    val colors = StillTheme.colors
    val typography = StillTheme.typography
    val motion = StillTheme.motion
    var displayedMessage by remember { mutableStateOf("") }
    if (!message.isNullOrBlank()) {
        displayedMessage = message
    }

    val drainProgress = remember(noticeId) { Animatable(1f) }
    LaunchedEffect(noticeId, message, motion.transitionMs) {
        if (!message.isNullOrBlank()) {
            drainProgress.snapTo(1f)
            if (motion.transitionMs > 0) {
                drainProgress.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(
                        durationMillis = LauncherViewModel.STATUS_NOTICE_DURATION_MS.toInt(),
                        easing = LinearEasing,
                    ),
                )
            }
        }
    }

    AnimatedVisibility(
        visible = !message.isNullOrBlank(),
        enter = expandVertically(
            animationSpec = tween(motion.transitionMs, easing = StillEaseOut),
            expandFrom = Alignment.Bottom,
        ) + fadeIn(tween(motion.microMs, easing = StillEaseOut)),
        exit = shrinkVertically(
            animationSpec = tween(motion.microMs, easing = StillEaseOut),
            shrinkTowards = Alignment.Bottom,
        ) + fadeOut(tween(motion.microMs, easing = StillEaseOut)),
        modifier = modifier
            .fillMaxWidth()
            .background(colors.background)
            .navigationBarsPadding()
            .imePadding()
            .semantics { liveRegion = LiveRegionMode.Polite },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 24.dp, end = 24.dp, top = 6.dp, bottom = 10.dp),
        ) {
            // Full-width 1dp hairline rule with draining 1.5dp Sage accent stroke
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.5.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(colors.hairline),
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(drainProgress.value.coerceIn(0f, 1f))
                        .height(1.5.dp)
                        .background(colors.accent),
                )
            }

            Text(
                text = displayedMessage,
                style = typography.caption,
                color = colors.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 7.dp),
            )
        }
    }
}

@Composable
private fun QuietStandbyVeil(onWake: () -> Unit) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        DisposableEffect(view) {
            val window = (view.context as? Activity)?.window
            val previousBrightness = window?.attributes?.screenBrightness ?: -1f
            val controller = window?.let { WindowCompat.getInsetsController(it, view) }
            if (window != null) {
                window.attributes = window.attributes.apply { screenBrightness = 0.01f }
                controller?.systemBarsBehavior =
                    WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                controller?.hide(WindowInsetsCompat.Type.systemBars())
            }
            onDispose {
                if (window != null) {
                    window.attributes = window.attributes.apply {
                        screenBrightness = previousBrightness
                    }
                    controller?.show(WindowInsetsCompat.Type.systemBars())
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .semantics { contentDescription = "Quiet standby active. Tap to wake." }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onWake,
            ),
    )
}
