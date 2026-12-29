package com.still.launcher.ui.settings

import android.content.ActivityNotFoundException
import android.net.Uri
import android.text.format.DateUtils
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.still.launcher.BuildConfig
import com.still.launcher.data.AccentPreset
import com.still.launcher.data.AppEntry
import com.still.launcher.data.CaughtNotification
import com.still.launcher.data.ClockFormat
import com.still.launcher.data.FontScalePreset
import com.still.launcher.data.GestureAction
import com.still.launcher.data.GestureSlot
import com.still.launcher.data.GraphicsQuality
import com.still.launcher.data.HomeItem
import com.still.launcher.data.IconStyle
import com.still.launcher.data.LauncherSettings
import com.still.launcher.data.NotificationRule
import com.still.launcher.data.QuietDigestAppGroup
import com.still.launcher.data.StillWallpaper
import com.still.launcher.data.ThemePolarity
import com.still.launcher.domain.StillGlyph
import com.still.launcher.ui.LauncherUiState
import com.still.launcher.ui.LauncherViewModel
import com.still.launcher.ui.SettingsPage
import com.still.launcher.ui.components.StillIcon
import com.still.launcher.ui.components.StillWallpaperBackdrop
import com.still.launcher.ui.theme.StillEaseOut
import com.still.launcher.ui.theme.StillTheme

@Composable
fun SettingsSubScreenHost(
    page: SettingsPage,
    uiState: LauncherUiState,
    viewModel: LauncherViewModel,
    onBack: () -> Unit,
    hasBottomNotice: Boolean = false,
) {
    val colors = StillTheme.colors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .then(if (hasBottomNotice) Modifier else Modifier.navigationBarsPadding()),
    ) {
        SettingsTopBar(
            title = page.title,
            onBack = onBack,
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
        ) {
            when (page) {
                SettingsPage.APPEARANCE -> AppearancePage(uiState.settings, viewModel)
                SettingsPage.HOME -> HomeSettingsPage(uiState, viewModel)
                SettingsPage.DRAWER -> DrawerSettingsPage(uiState, viewModel)
                SettingsPage.GESTURES -> GesturesSettingsPage(uiState, viewModel)
                SettingsPage.FOCUS -> FocusSettingsPage(uiState, viewModel)
                SettingsPage.NOTIFICATIONS -> NotificationsSettingsPage(uiState, viewModel)
                SettingsPage.BACKUP -> BackupSettingsPage(viewModel)
                SettingsPage.ABOUT -> AboutSettingsPage(uiState.isDefaultHome, viewModel)
                SettingsPage.ROOT -> Unit
            }
            Spacer(modifier = Modifier.height(36.dp))
        }
    }
}

@Composable
private fun AppearancePage(
    settings: LauncherSettings,
    viewModel: LauncherViewModel,
) {
    val colors = StillTheme.colors
    val typography = StillTheme.typography
    val context = LocalContext.current
    val hasWallpaper = !settings.customWallpaperPath.isNullOrBlank()

    val documentPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri: Uri? ->
        if (uri != null) viewModel.setCustomWallpaperFromUri(context, uri)
    }

    val wallpaperPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri: Uri? ->
        if (uri != null) viewModel.setCustomWallpaperFromUri(context, uri)
    }

    fun launchWallpaperPicker() {
        try {
            if (ActivityResultContracts.PickVisualMedia.isPhotoPickerAvailable(context)) {
                wallpaperPicker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                )
            } else {
                documentPicker.launch(arrayOf("image/*"))
            }
        } catch (_: ActivityNotFoundException) {
            documentPicker.launch(arrayOf("image/*"))
        }
    }

    SectionHeader("GRAPHICS & MOTION")
    ChoiceRow(
        options = GraphicsQuality.entries,
        selected = settings.graphicsQuality,
        label = { it.label },
        onSelect = viewModel::setGraphicsQuality,
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(
        text = settings.graphicsQuality.summary,
        style = typography.caption,
        color = colors.inkMuted,
    )

    Spacer(modifier = Modifier.height(22.dp))
    SectionHeader("CURATED WALLPAPERS")
    Spacer(modifier = Modifier.height(10.dp))
    val activePreset = if (hasWallpaper) {
        null
    } else if (settings.showGeometryBackdrop) {
        settings.wallpaperPreset
    } else {
        StillWallpaper.NONE
    }
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        items(StillWallpaper.entries) { preset ->
            val selected = activePreset == preset
            Column(
                modifier = Modifier
                    .width(104.dp)
                    .clickable { viewModel.setWallpaperPreset(preset) },
                horizontalAlignment = Alignment.Start,
            ) {
                Box(
                    modifier = Modifier
                        .width(104.dp)
                        .height(162.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(colors.background)
                        .border(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) colors.accent else colors.hairline,
                            shape = RoundedCornerShape(4.dp),
                        ),
                ) {
                    StillWallpaperBackdrop(
                        preset = preset,
                        isPreview = true,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                Spacer(modifier = Modifier.height(7.dp))
                Text(
                    text = preset.label,
                    style = typography.caption.copy(
                        fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
                    ),
                    color = if (selected) colors.accent else colors.inkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
    if (activePreset != null) {
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = activePreset.caption,
            style = typography.caption,
            color = colors.inkMuted,
        )
    }

    Spacer(modifier = Modifier.height(20.dp))
    SectionHeader("CUSTOM PHOTO")
    Spacer(modifier = Modifier.height(4.dp))
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (hasWallpaper) "Custom photo active" else "Use your own image",
                style = typography.settingTitle,
                color = colors.ink,
            )
            Text(
                text = "Stored locally via Android Photo Picker",
                style = typography.settingSubtitle,
                color = colors.inkMuted,
            )
        }
        InlineControl(if (hasWallpaper) "change" else "choose") {
            launchWallpaperPicker()
        }
        if (hasWallpaper) {
            InlineControl("remove", accent = false) { viewModel.clearCustomWallpaper() }
        }
    }

    if (hasWallpaper) {
        Spacer(modifier = Modifier.height(8.dp))
        SectionHeader("WALLPAPER DIMMING")
        ChoiceRow(
            options = listOf(0.40f, 0.60f, 0.75f),
            selected = settings.wallpaperDimAlpha,
            label = {
                when (it) {
                    0.40f -> "Light (40%)"
                    0.60f -> "Balanced (60%)"
                    else -> "Deep (75%)"
                }
            },
            onSelect = viewModel::setWallpaperDimAlpha,
        )
    }

    Spacer(modifier = Modifier.height(22.dp))
    SectionHeader("SURFACE")
    ChoiceRow(
        options = ThemePolarity.entries,
        selected = settings.polarity,
        label = { it.label },
        onSelect = viewModel::setPolarity,
    )

    Spacer(modifier = Modifier.height(22.dp))
    SectionHeader("ACCENT")
    ChoiceRow(
        options = AccentPreset.entries,
        selected = settings.accent,
        label = { it.label },
        onSelect = viewModel::setAccent,
    )

    Spacer(modifier = Modifier.height(22.dp))
    SectionHeader("APP ICONS")
    ChoiceRow(
        options = IconStyle.entries,
        selected = settings.iconStyle,
        label = { it.label },
        onSelect = viewModel::setIconStyle,
    )

    Spacer(modifier = Modifier.height(22.dp))
    SectionHeader("TYPOGRAPHY SCALE")
    ChoiceRow(
        options = FontScalePreset.entries,
        selected = settings.fontScale,
        label = { it.label },
        onSelect = viewModel::setFontScale,
    )

    Spacer(modifier = Modifier.height(22.dp))
    HairlineDivider()
    ToggleSettingRow(
        title = "Quiet geometry backdrop",
        subtitle = "Architectural hairline arc and soft accent plane",
        checked = settings.showGeometryBackdrop,
        onCheckedChange = viewModel::setShowGeometryBackdrop,
    )
    HairlineDivider()
    ToggleSettingRow(
        title = "24-hour clock",
        subtitle = "Display hours from 00 to 23",
        checked = settings.use24HourClock,
        onCheckedChange = viewModel::setUse24HourClock,
    )
}

@Composable
private fun HomeSettingsPage(
    uiState: LauncherUiState,
    viewModel: LauncherViewModel,
) {
    val settings = uiState.settings
    val colors = StillTheme.colors
    val typography = StillTheme.typography

    SectionHeader("CLOCK FORMAT")
    ChoiceRow(
        options = ClockFormat.entries,
        selected = settings.clockFormat,
        label = { it.label },
        onSelect = viewModel::setClockFormat,
    )

    Spacer(modifier = Modifier.height(22.dp))
    SectionHeader("ELEMENTS")
    ToggleSettingRow(
        title = "Show clock",
        subtitle = "Stacked numerals at top-left",
        checked = settings.showClock,
        onCheckedChange = viewModel::setShowClock,
    )
    HairlineDivider()
    ToggleSettingRow(
        title = "Show date",
        subtitle = "Weekday, date, and accent rule",
        checked = settings.showDate,
        onCheckedChange = viewModel::setShowDate,
    )
    HairlineDivider()
    ToggleSettingRow(
        title = "Show battery",
        subtitle = "Monochrome battery level under date",
        checked = settings.showBattery,
        onCheckedChange = viewModel::setShowBattery,
    )
    HairlineDivider()
    ToggleSettingRow(
        title = "Show app icons",
        subtitle = "Show logo beside each Home app, or off for text-only",
        checked = settings.showHomeIcons,
        onCheckedChange = viewModel::setShowHomeIcons,
    )
    HairlineDivider()
    ToggleSettingRow(
        title = "Notification dots",
        subtitle = if (BuildConfig.HAS_NOTIFICATION_LISTENER) {
            "Quiet Sage dot beside apps and folders with unread alerts"
        } else {
            "Quiet Sage dot (requires notification access in the full APK)"
        },
        checked = settings.showNotificationDots,
        onCheckedChange = viewModel::setShowNotificationDots,
    )

    var newFolderName by remember { mutableStateOf("") }
    Spacer(modifier = Modifier.height(24.dp))
    SectionHeader("NEW FOLDER")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicTextField(
            value = newFolderName,
            onValueChange = { newFolderName = it },
            singleLine = true,
            textStyle = typography.settingSubtitle.copy(color = colors.ink),
            cursorBrush = SolidColor(colors.accent),
            modifier = Modifier.weight(1f),
            decorationBox = { inner ->
                Box(modifier = Modifier.padding(vertical = 10.dp)) {
                    if (newFolderName.isEmpty()) {
                        Text(
                            text = "e.g. Social Media, Work...",
                            style = typography.settingSubtitle,
                            color = colors.inkMuted,
                        )
                    }
                    inner()
                }
            },
        )
        InlineControl("create") {
            val name = newFolderName.trim().ifEmpty { "Social Media" }
            newFolderName = ""
            viewModel.createFolder(name)
        }
    }
    HairlineDivider()

    Spacer(modifier = Modifier.height(22.dp))
    SectionHeader("ON HOME (${uiState.homeItems.size}/${LauncherViewModel.MAX_HOME_SLOTS})")
    Spacer(modifier = Modifier.height(8.dp))
    if (uiState.homeItems.isEmpty()) {
        Text(
            text = "No pinned apps or folders yet. Add up to ${LauncherViewModel.MAX_HOME_SLOTS} below.",
            style = typography.settingSubtitle,
            color = colors.inkMuted,
        )
    } else {
        uiState.homeItems.forEachIndexed { idx, item ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                when (item) {
                    is HomeItem.PinnedApp -> {
                        Text(
                            text = item.entry.displayLabel,
                            style = typography.settingTitle,
                            color = colors.ink,
                            modifier = Modifier.weight(1f),
                        )
                        if (idx > 0) {
                            InlineControl("up") { viewModel.moveFavorite(item.slotKey, -1) }
                        }
                        if (idx < uiState.homeItems.lastIndex) {
                            InlineControl("down") { viewModel.moveFavorite(item.slotKey, 1) }
                        }
                        InlineControl("remove", accent = false) { viewModel.toggleFavorite(item.entry) }
                    }

                    is HomeItem.Folder -> {
                        StillIcon(
                            glyph = StillGlyph.FOLDER,
                            contentDescription = null,
                            size = 16.dp,
                            tint = colors.accent,
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${item.folder.name} (${item.apps.size})",
                            style = typography.settingTitle,
                            color = colors.ink,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { viewModel.openFolderEditor(item.folder.id) },
                        )
                        if (idx > 0) {
                            InlineControl("up") { viewModel.moveFavorite(item.slotKey, -1) }
                        }
                        if (idx < uiState.homeItems.lastIndex) {
                            InlineControl("down") { viewModel.moveFavorite(item.slotKey, 1) }
                        }
                        InlineControl("edit") { viewModel.openFolderEditor(item.folder.id) }
                        InlineControl("remove", accent = false) { viewModel.deleteFolder(item.folder.id) }
                    }
                }
            }
            HairlineDivider()
        }
    }

    Spacer(modifier = Modifier.height(18.dp))
    SectionHeader("ADD TO HOME")
    Spacer(modifier = Modifier.height(6.dp))
    val unpinned = remember(uiState.allApps, settings.favoriteKeys, settings.hiddenAppKeys) {
        uiState.allApps.filter {
            it.componentKey !in settings.favoriteKeys && it.componentKey !in settings.hiddenAppKeys
        }
    }
    unpinned.forEach { app ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 46.dp)
                .clickable { viewModel.toggleFavorite(app) }
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = app.displayLabel,
                style = typography.settingTitle,
                color = colors.ink,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = "pin",
                style = typography.sectionLabel,
                color = colors.accent,
            )
        }
    }
}

@Composable
private fun DrawerSettingsPage(
    uiState: LauncherUiState,
    viewModel: LauncherViewModel,
) {
    val settings = uiState.settings
    val colors = StillTheme.colors
    val typography = StillTheme.typography

    ToggleSettingRow(
        title = "Show app icons",
        subtitle = "Show logo beside each drawer app, or off for text-only",
        checked = settings.showDrawerIcons,
        onCheckedChange = viewModel::setShowDrawerIcons,
    )
    HairlineDivider()
    ToggleSettingRow(
        title = "A–Z scrub index",
        subtitle = "Vertical quick-jump rail on the right edge",
        checked = settings.showAlphabetIndex,
        onCheckedChange = viewModel::setShowAlphabetIndex,
    )
    HairlineDivider()
    ToggleSettingRow(
        title = "Open search on swipe up",
        subtitle = "Jump straight to keyboard search instead of list",
        checked = settings.autoOpenKeyboardOnDrawer,
        onCheckedChange = viewModel::setAutoOpenKeyboardOnDrawer,
    )
    HairlineDivider()
    ToggleSettingRow(
        title = "Auto-launch single match",
        subtitle = "Open automatically when search narrows to one app (typo-tolerant)",
        checked = settings.autoLaunchSingleMatch,
        onCheckedChange = viewModel::setAutoLaunchSingleMatch,
    )

    Spacer(modifier = Modifier.height(24.dp))
    val renamedApps = remember(uiState.allApps, settings.customLabels) {
        uiState.allApps.filter { it.customLabel != null }
    }
    SectionHeader("RENAMED APPS (${renamedApps.size})")
    Spacer(modifier = Modifier.height(6.dp))
    if (renamedApps.isEmpty()) {
        Text(
            text = "Hold any app on Home, Drawer, or Search and pick Rename label to set a custom name.",
            style = typography.caption,
            color = colors.inkMuted,
        )
    } else {
        renamedApps.forEach { app ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = app.displayLabel,
                        style = typography.settingTitle,
                        color = colors.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "Original: ${app.rawLabel}",
                        style = typography.caption,
                        color = colors.inkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                InlineControl("rename") { viewModel.openRenameDialog(app) }
                InlineControl("reset", accent = false) {
                    viewModel.resetCustomLabel(app.componentKey)
                }
            }
            HairlineDivider()
        }
    }
}

@Composable
private fun GesturesSettingsPage(
    uiState: LauncherUiState,
    viewModel: LauncherViewModel,
) {
    val settings = uiState.settings
    val colors = StillTheme.colors
    val typography = StillTheme.typography
    var expandedSlot by remember { mutableStateOf<GestureSlot?>(null) }

    val usesLockScreen = GestureSlot.entries.any { settings.actionFor(it) == GestureAction.LOCK_SCREEN }
    if (usesLockScreen) {
        if (BuildConfig.HAS_ACCESSIBILITY_LOCK) {
            ActionButtonRow(
                title = "Screen-lock service",
                subtitle = if (uiState.isLockServiceEnabled) {
                    "Enabled. Double-tap locks screen with biometric unlock intact."
                } else {
                    "Enable still. in Accessibility settings for double-tap lock."
                },
                actionLabel = if (uiState.isLockServiceEnabled) "active" else "enable",
                onClick = viewModel::openAccessibilitySettings,
            )
            HairlineDivider()
            Spacer(modifier = Modifier.height(6.dp))
        } else {
            Text(
                text = "Double-tap enters Quiet Standby (OLED black until Android auto-locks), requiring zero special permissions.",
                style = typography.caption,
                color = colors.inkMuted,
                modifier = Modifier.padding(bottom = 12.dp),
            )
            HairlineDivider()
        }
    }

    GestureSlot.entries.forEach { slot ->
        val action = settings.actionFor(slot)
        val appTargetName = if (action == GestureAction.LAUNCH_APP) {
            val targetKey = settings.gestureAppTargets[slot.name]
            uiState.allApps.firstOrNull { it.componentKey == targetKey }?.displayLabel ?: "Choose app"
        } else {
            null
        }
        val subtitle = if (appTargetName != null) "${action.label} · $appTargetName" else action.label

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 58.dp)
                .clickable { expandedSlot = if (expandedSlot == slot) null else slot }
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = slot.label, style = typography.settingTitle, color = colors.ink)
                Text(text = subtitle, style = typography.settingSubtitle, color = colors.inkMuted)
            }
            Text(
                text = if (expandedSlot == slot) "close" else "edit",
                style = typography.sectionLabel,
                color = colors.accent,
            )
        }

        if (expandedSlot == slot) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp),
            ) {
                ChoiceRow(
                    options = GestureAction.entries,
                    selected = action,
                    label = { it.label },
                    onSelect = { viewModel.setGestureAction(slot, it) },
                )
                if (action == GestureAction.LAUNCH_APP) {
                    Spacer(modifier = Modifier.height(12.dp))
                    SectionHeader("TARGET APP")
                    Spacer(modifier = Modifier.height(6.dp))
                    uiState.allApps.take(24).forEach { app ->
                        val isSelected = settings.gestureAppTargets[slot.name] == app.componentKey
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.setGestureAppTarget(slot, app.componentKey) }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = app.displayLabel,
                                style = typography.settingSubtitle,
                                color = if (isSelected) colors.accent else colors.ink,
                                modifier = Modifier.weight(1f),
                            )
                            if (isSelected) {
                                StillIcon(
                                    glyph = StillGlyph.CHECK,
                                    contentDescription = "Selected",
                                    size = 16.dp,
                                    tint = colors.accent,
                                )
                            }
                        }
                    }
                }
            }
        }
        HairlineDivider()
    }
}

@Composable
private fun FocusSettingsPage(
    uiState: LauncherUiState,
    viewModel: LauncherViewModel,
) {
    val settings = uiState.settings
    val colors = StillTheme.colors
    val typography = StillTheme.typography
    var activeTab by remember { mutableIntStateOf(0) } // 0 = Focus Shield, 1 = Hidden Apps
    var filterQuery by remember { mutableStateOf("") }

    ToggleSettingRow(
        title = "Focus mode",
        subtitle = "Mute distraction apps and quiet the launcher",
        checked = settings.focusModeEnabled,
        onCheckedChange = viewModel::setFocusMode,
    )
    HairlineDivider()
    ToggleSettingRow(
        title = "Favorites-only lock",
        subtitle = "Block drawer and search completely while Focus is active",
        checked = settings.focusFavoritesOnlyLock,
        onCheckedChange = viewModel::setFocusFavoritesOnlyLock,
    )

    Spacer(modifier = Modifier.height(20.dp))
    SectionHeader("MINDFUL PAUSE DURATION")
    ChoiceRow(
        options = listOf(0, 3, 5),
        selected = settings.mindfulPauseSeconds,
        label = { if (it == 0) "Off" else "${it}s breath" },
        onSelect = viewModel::setMindfulPauseSeconds,
    )

    Spacer(modifier = Modifier.height(24.dp))

    // Pure-text two-tab switch: Focus Shield vs. Hidden Apps
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        val shieldCount = settings.focusBlockedAppKeys.size + settings.pausedAppKeys.size
        val hiddenCount = settings.hiddenAppKeys.size
        TextTab(
            label = "Focus apps ($shieldCount)",
            selected = activeTab == 0,
            onClick = { activeTab = 0 },
        )
        TextTab(
            label = "Hidden apps ($hiddenCount)",
            selected = activeTab == 1,
            onClick = { activeTab = 1 },
        )
    }

    Spacer(modifier = Modifier.height(12.dp))

    // Inline quick filter (hairline underline, zero bordered pill box)
    InlineFilterField(
        value = filterQuery,
        onValueChange = { filterQuery = it },
        placeholder = "/ Filter apps...",
    )

    Spacer(modifier = Modifier.height(12.dp))

    val filteredApps = remember(uiState.allApps, filterQuery) {
        val q = filterQuery.trim().lowercase()
        if (q.isEmpty()) uiState.allApps
        else uiState.allApps.filter {
            it.displayLabel.lowercase().contains(q) || it.rawLabel.lowercase().contains(q)
        }
    }

    if (activeTab == 0) {
        Text(
            text = "MUTE hides an app while Focus mode is on. PAUSE adds a calm countdown before opening.",
            style = typography.caption,
            color = colors.inkMuted,
        )
        Spacer(modifier = Modifier.height(10.dp))
        filteredApps
            .filterNot { it.componentKey in settings.hiddenAppKeys }
            .forEach { app ->
                val isBlocked = app.componentKey in settings.focusBlockedAppKeys
                val isPaused = app.componentKey in settings.pausedAppKeys
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = app.displayLabel,
                        style = typography.settingTitle,
                        color = colors.ink,
                        modifier = Modifier.weight(1f),
                    )
                    MicroTagToggle(
                        label = "MUTE",
                        active = isBlocked,
                        onClick = { viewModel.toggleFocusBlockedApp(app) },
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    MicroTagToggle(
                        label = "PAUSE",
                        active = isPaused,
                        onClick = { viewModel.togglePausedApp(app) },
                    )
                }
                HairlineDivider()
            }
    } else {
        val hiddenList = filteredApps.filter { it.componentKey in settings.hiddenAppKeys }
        val visibleList = filteredApps.filterNot { it.componentKey in settings.hiddenAppKeys }
        var batchSelectVisible by remember { mutableStateOf(false) }
        var selectedVisibleKeys by remember { mutableStateOf<Set<String>>(emptySet()) }

        Text(
            text = "Hidden apps stay out of Home, Drawer, and Search. Open them privately here anytime.",
            style = typography.caption,
            color = colors.inkMuted,
        )
        Spacer(modifier = Modifier.height(12.dp))

        if (hiddenList.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "CURRENTLY HIDDEN (${hiddenList.size})",
                    style = typography.sectionLabel,
                    color = colors.inkMuted,
                    modifier = Modifier
                        .weight(1f)
                        .semantics { heading() },
                )
                if (hiddenList.size > 1) {
                    InlineControl("restore all", accent = false) {
                        viewModel.restoreHiddenApps(hiddenList.map { it.componentKey }.toSet())
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            hiddenList.forEach { app ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = app.displayLabel,
                        style = typography.settingTitle,
                        color = colors.ink,
                        modifier = Modifier.weight(1f),
                    )
                    InlineControl("open") { viewModel.requestAppLaunch(app, bypassFocusBlock = true) }
                    InlineControl("restore", accent = false) { viewModel.toggleHiddenApp(app) }
                }
                HairlineDivider()
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (batchSelectVisible) "SELECT APPS (${selectedVisibleKeys.size})" else "HIDE APPS",
                style = typography.sectionLabel,
                color = colors.inkMuted,
                modifier = Modifier
                    .weight(1f)
                    .semantics { heading() },
            )
            if (visibleList.size > 1) {
                InlineControl(
                    label = if (batchSelectVisible) "done" else "select many",
                    accent = !batchSelectVisible,
                ) {
                    batchSelectVisible = !batchSelectVisible
                    selectedVisibleKeys = emptySet()
                }
            }
        }
        if (batchSelectVisible && selectedVisibleKeys.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                InlineControl("hide (${selectedVisibleKeys.size})", accent = true) {
                    viewModel.hideApps(selectedVisibleKeys)
                    selectedVisibleKeys = emptySet()
                    batchSelectVisible = false
                }
                InlineControl("delete (${selectedVisibleKeys.size})", accent = false) {
                    val targets = visibleList.filter { it.componentKey in selectedVisibleKeys }
                    viewModel.requestBatchUninstall(targets)
                    selectedVisibleKeys = emptySet()
                    batchSelectVisible = false
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        visibleList.forEach { app ->
            if (batchSelectVisible) {
                val isSelected = app.componentKey in selectedVisibleKeys
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clickable {
                            selectedVisibleKeys = if (isSelected) {
                                selectedVisibleKeys - app.componentKey
                            } else {
                                selectedVisibleKeys + app.componentKey
                            }
                        }
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = app.displayLabel,
                        style = typography.settingTitle,
                        color = if (isSelected) colors.accent else colors.ink,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = if (isSelected) "SELECTED" else "PICK",
                        style = typography.sectionLabel,
                        color = if (isSelected) colors.accent else colors.inkMuted,
                    )
                }
            } else {
                AppToggleItem(
                    app = app,
                    actionLabel = "hide",
                    onClick = { viewModel.toggleHiddenApp(app) },
                )
            }
            HairlineDivider()
        }
    }
}

@Composable
private fun NotificationsSettingsPage(
    uiState: LauncherUiState,
    viewModel: LauncherViewModel,
) {
    val settings = uiState.settings
    val colors = StillTheme.colors
    val typography = StillTheme.typography
    var activeTab by remember {
        mutableIntStateOf(if (uiState.quietDigest.isNotEmpty()) 1 else 0)
    }
    var filterQuery by remember { mutableStateOf("") }
    var showOnlyActiveRules by remember { mutableStateOf(false) }
    var selectedDigestPackage by remember { mutableStateOf<String?>(null) }
    var expandedDigestIds by remember { mutableStateOf<Set<String>>(emptySet()) }

    if (BuildConfig.HAS_NOTIFICATION_LISTENER) {
        ActionButtonRow(
            title = "Notification access",
            subtitle = if (uiState.isNotificationAccessGranted) {
                "Enabled. Sage dots and block, hide, or snooze rules run locally."
            } else {
                "Grant notification access for quiet Sage dots and live alert rules."
            },
            actionLabel = if (uiState.isNotificationAccessGranted) "active" else "enable",
            onClick = viewModel::openNotificationAccessSettings,
        )
        HairlineDivider()
        ToggleSettingRow(
            title = "Notification dots",
            subtitle = "Show a minimal Sage dot beside apps and folders with unread alerts",
            checked = settings.showNotificationDots,
            onCheckedChange = viewModel::setShowNotificationDots,
        )
        HairlineDivider()
        ToggleSettingRow(
            title = "Silence muted apps in Focus",
            subtitle = "Move alerts from Focus-muted apps into Quiet digest while Focus is on",
            checked = settings.silenceFocusAppsNotifications,
            onCheckedChange = viewModel::setSilenceFocusAppsNotifications,
        )
        HairlineDivider()

        Spacer(modifier = Modifier.height(20.dp))
        SectionHeader("SNOOZE DURATION")
        ChoiceRow(
            options = listOf(15, 60, 120),
            selected = settings.notificationSnoozeMinutes,
            label = {
                when (it) {
                    15 -> "15m"
                    60 -> "1h"
                    else -> "2h"
                }
            },
            onSelect = viewModel::setNotificationSnoozeMinutes,
        )

        Spacer(modifier = Modifier.height(22.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            TextTab(
                label = "App rules (${settings.notificationRules.size})",
                selected = activeTab == 0,
                onClick = { activeTab = 0 },
            )
            TextTab(
                label = "Quiet digest (${uiState.quietDigest.size})",
                selected = activeTab == 1,
                onClick = { activeTab = 1 },
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (activeTab == 0) {
            InlineFilterField(
                value = filterQuery,
                onValueChange = { filterQuery = it },
                placeholder = "/ Filter apps...",
            )
            if (settings.notificationRules.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    MicroTagToggle(
                        label = "ALL",
                        active = !showOnlyActiveRules,
                        onClick = { showOnlyActiveRules = false },
                    )
                    MicroTagToggle(
                        label = "ACTIVE (${settings.notificationRules.size})",
                        active = showOnlyActiveRules,
                        onClick = { showOnlyActiveRules = true },
                    )
                }
            } else if (showOnlyActiveRules) {
                showOnlyActiveRules = false
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "HIDE moves alerts to Quiet digest. Tap system on an app to set it silent in Android. Calls and alarms are never touched.",
                style = typography.caption,
                color = colors.inkMuted,
            )
            Spacer(modifier = Modifier.height(10.dp))

            val uniqueApps = remember(uiState.allApps, filterQuery, showOnlyActiveRules, settings.notificationRules) {
                val q = filterQuery.trim().lowercase()
                uiState.allApps
                    .distinctBy { it.packageName }
                    .filter { app ->
                        val matchesQuery = q.isEmpty() ||
                            app.displayLabel.lowercase().contains(q) ||
                            app.rawLabel.lowercase().contains(q)
                        val matchesScope = !showOnlyActiveRules ||
                            app.packageName in settings.notificationRules
                        matchesQuery && matchesScope
                    }
            }

            uniqueApps.forEach { app ->
                val activeRule = settings.notificationRules[app.packageName] ?: NotificationRule.ALLOW
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.openAppNotificationSettings(app.packageName) },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = app.displayLabel,
                            style = typography.settingTitle,
                            color = colors.ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = "system",
                            style = typography.indexLetter,
                            color = colors.inkMuted,
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        NotificationRule.entries.forEach { rule ->
                            MicroTagToggle(
                                label = rule.label.uppercase(),
                                active = activeRule == rule,
                                onClick = { viewModel.setNotificationRule(app.packageName, rule) },
                            )
                        }
                    }
                }
                HairlineDivider()
            }
        } else {
            QuietDigestReaderSection(
                groups = uiState.quietDigestGroups,
                unreadCount = uiState.unreadDigestCount,
                selectedPackage = selectedDigestPackage,
                expandedIds = expandedDigestIds,
                onSelectPackage = { pkg -> selectedDigestPackage = pkg },
                onToggleExpand = { item ->
                    expandedDigestIds = if (item.id in expandedDigestIds) {
                        expandedDigestIds - item.id
                    } else {
                        expandedDigestIds + item.id
                    }
                    if (!item.isRead) {
                        viewModel.markDigestItemRead(item.id)
                    }
                },
                onMarkAllRead = viewModel::markAllDigestRead,
                onMarkPackageRead = viewModel::markPackageDigestRead,
                onOpenApp = viewModel::launchPackage,
                onOpenSoundSettings = viewModel::openAppNotificationSettings,
                onDismissItem = { id ->
                    expandedDigestIds = expandedDigestIds - id
                    viewModel.dismissDigestItem(id)
                },
                onClearPackage = { pkg, label ->
                    selectedDigestPackage = null
                    viewModel.dismissPackageDigest(pkg, label)
                },
                onClearAll = {
                    selectedDigestPackage = null
                    expandedDigestIds = emptySet()
                    viewModel.clearQuietDigest()
                },
            )
        }
    } else {
        Text(
            text = "This Play-Protect-clean build controls app alerts through Android's native settings. For quiet Sage notification dots and automatic block, hide, and snooze inside still., install the full APK from Releases.",
            style = typography.caption,
            color = colors.inkMuted,
        )
        Spacer(modifier = Modifier.height(14.dp))
        HairlineDivider()
        ActionButtonRow(
            title = "Do Not Disturb",
            subtitle = "Silence alerts and set Focus schedules",
            actionLabel = "open",
            onClick = viewModel::openDoNotDisturbSettings,
        )
        HairlineDivider()
        ActionButtonRow(
            title = "System notification settings",
            subtitle = "Enable snoozing, notification history, and priority rules",
            actionLabel = "open",
            onClick = viewModel::openSystemNotificationSettings,
        )
        HairlineDivider()

        Spacer(modifier = Modifier.height(20.dp))
        SectionHeader("PER-APP NOTIFICATIONS")
        Spacer(modifier = Modifier.height(8.dp))
        InlineFilterField(
            value = filterQuery,
            onValueChange = { filterQuery = it },
            placeholder = "/ Filter apps...",
        )
        Spacer(modifier = Modifier.height(8.dp))

        val uniqueApps = remember(uiState.allApps, filterQuery) {
            val q = filterQuery.trim().lowercase()
            uiState.allApps
                .distinctBy { it.packageName }
                .filter {
                    q.isEmpty() ||
                        it.displayLabel.lowercase().contains(q) ||
                        it.rawLabel.lowercase().contains(q)
                }
        }
        uniqueApps.forEach { app ->
            AppToggleItem(
                app = app,
                actionLabel = "manage",
                highlighted = true,
                onClick = { viewModel.openAppNotificationSettings(app.packageName) },
            )
            HairlineDivider()
        }
    }
}

@Composable
private fun QuietDigestReaderSection(
    groups: List<QuietDigestAppGroup>,
    unreadCount: Int,
    selectedPackage: String?,
    expandedIds: Set<String>,
    onSelectPackage: (String?) -> Unit,
    onToggleExpand: (CaughtNotification) -> Unit,
    onMarkAllRead: () -> Unit,
    onMarkPackageRead: (String) -> Unit,
    onOpenApp: (String) -> Unit,
    onOpenSoundSettings: (String) -> Unit,
    onDismissItem: (String) -> Unit,
    onClearPackage: (String, String) -> Unit,
    onClearAll: () -> Unit,
) {
    val colors = StillTheme.colors
    val typography = StillTheme.typography
    val motion = StillTheme.motion

    if (groups.isEmpty()) {
        Text(
            text = "No hidden notifications caught yet.",
            style = typography.settingSubtitle,
            color = colors.inkMuted,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Set an app to HIDE in App rules, or long-press any app and tap Mute notifications.",
            style = typography.caption,
            color = colors.inkMuted,
        )
        return
    }

    val activeGroup = selectedPackage?.let { pkg -> groups.firstOrNull { it.packageName == pkg } }

    if (activeGroup == null) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 44.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "${groups.size} ${if (groups.size == 1) "APP" else "APPS"}",
                style = typography.sectionLabel,
                color = colors.inkMuted,
                modifier = Modifier.weight(1f),
            )
            if (unreadCount > 0) {
                InlineControl("mark read", accent = false, onClick = onMarkAllRead)
            }
            InlineControl("clear all", accent = false, onClick = onClearAll)
        }
        HairlineDivider()

        groups.forEach { group ->
            val latest = group.latest
            val relativeTime = DateUtils.getRelativeTimeSpanString(
                latest.postedAtMillis,
                System.currentTimeMillis(),
                DateUtils.MINUTE_IN_MILLIS,
            ).toString()
            val preview = latest.title.ifBlank { latest.fullBody }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 68.dp)
                    .clickable { onSelectPackage(group.packageName) }
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (group.unreadCount > 0) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(colors.accent),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Text(
                            text = group.appLabel,
                            style = typography.settingTitle,
                            color = colors.ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = if (preview.isNotBlank()) "$preview  ·  $relativeTime" else relativeTime,
                        style = typography.settingSubtitle,
                        color = colors.inkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "${group.count}",
                    style = typography.indexLetter,
                    color = if (group.unreadCount > 0) colors.accent else colors.inkMuted,
                )
                Spacer(modifier = Modifier.width(8.dp))
                StillIcon(
                    glyph = StillGlyph.CHEVRON_RIGHT,
                    contentDescription = null,
                    size = 16.dp,
                    tint = colors.inkMuted,
                )
            }
            HairlineDivider()
        }
    } else {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clickable { onSelectPackage(null) }
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StillIcon(
                    glyph = StillGlyph.BACK,
                    contentDescription = "All apps",
                    size = 16.dp,
                    tint = colors.inkMuted,
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "ALL APPS",
                    style = typography.sectionLabel,
                    color = colors.inkMuted,
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            InlineControl("open", accent = true) { onOpenApp(activeGroup.packageName) }
            InlineControl("sound", accent = false) { onOpenSoundSettings(activeGroup.packageName) }
            InlineControl("clear", accent = false) {
                onClearPackage(activeGroup.packageName, activeGroup.appLabel)
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 36.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "${activeGroup.appLabel.uppercase()}  ·  ${activeGroup.count}",
                style = typography.sectionLabel,
                color = colors.ink,
                modifier = Modifier.weight(1f),
            )
            if (activeGroup.unreadCount > 0) {
                InlineControl("mark read", accent = false) {
                    onMarkPackageRead(activeGroup.packageName)
                }
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        HairlineDivider()

        activeGroup.items.forEach { item ->
            val isExpanded = item.id in expandedIds
            val relativeTime = DateUtils.getRelativeTimeSpanString(
                item.postedAtMillis,
                System.currentTimeMillis(),
                DateUtils.MINUTE_IN_MILLIS,
            ).toString()
            val metaText = if (item.subText.isNotBlank()) {
                "$relativeTime  ·  ${item.subText}"
            } else {
                relativeTime
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleExpand(item) }
                    .padding(vertical = 12.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (!item.isRead) {
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(colors.accent),
                        )
                        Spacer(modifier = Modifier.width(7.dp))
                    }
                    Text(
                        text = metaText,
                        style = typography.sectionLabel,
                        color = colors.inkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (item.title.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = item.title,
                        style = typography.settingTitle,
                        color = colors.ink,
                        maxLines = if (isExpanded) Int.MAX_VALUE else 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (item.fullBody.isNotBlank()) {
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = item.fullBody,
                        style = typography.settingSubtitle,
                        color = if (isExpanded) colors.ink else colors.inkMuted,
                        maxLines = if (isExpanded) Int.MAX_VALUE else 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (!isExpanded && item.hasExpandableBody) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "read more",
                        style = typography.indexLetter,
                        color = colors.accent,
                    )
                }
                AnimatedVisibility(
                    visible = isExpanded,
                    enter = expandVertically(
                        animationSpec = tween(motion.microMs, easing = StillEaseOut),
                    ) + fadeIn(tween(motion.microMs, easing = StillEaseOut)),
                    exit = shrinkVertically(
                        animationSpec = tween(motion.microMs, easing = StillEaseOut),
                    ) + fadeOut(tween(motion.microMs, easing = StillEaseOut)),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        InlineControl("open app", accent = true) { onOpenApp(item.packageName) }
                        InlineControl("dismiss", accent = false) { onDismissItem(item.id) }
                    }
                }
            }
            HairlineDivider()
        }
    }
}

@Composable
private fun InlineFilterField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
) {
    val colors = StillTheme.colors
    val typography = StillTheme.typography
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = typography.settingSubtitle.copy(color = colors.ink),
        cursorBrush = SolidColor(colors.accent),
        decorationBox = { inner ->
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                ) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = typography.settingSubtitle,
                            color = colors.inkMuted,
                        )
                    }
                    inner()
                }
                HairlineDivider()
            }
        },
    )
}

@Composable
private fun TextTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = StillTheme.colors
    val typography = StillTheme.typography
    val accent = colors.accent
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .drawBehind {
                if (selected) {
                    val stroke = 1.5.dp.toPx()
                    drawLine(
                        color = accent,
                        start = Offset(0f, size.height - stroke),
                        end = Offset(size.width, size.height - stroke),
                        strokeWidth = stroke,
                    )
                }
            }
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text = label,
            style = typography.settingSubtitle.copy(
                fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
            ),
            color = if (selected) colors.accent else colors.inkMuted,
        )
    }
}

@Composable
private fun MicroTagToggle(
    label: String,
    active: Boolean,
    onClick: () -> Unit,
) {
    val colors = StillTheme.colors
    val typography = StillTheme.typography
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = typography.indexLetter.copy(
                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
            ),
            color = if (active) colors.accent else colors.inkMuted,
        )
    }
}

@Composable
private fun BackupSettingsPage(
    viewModel: LauncherViewModel,
) {
    val colors = StillTheme.colors
    val typography = StillTheme.typography

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri: Uri? ->
        if (uri != null) viewModel.exportBackupToUri(uri)
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri: Uri? ->
        if (uri != null) viewModel.importBackupFromUri(uri)
    }

    Text(
        text = "Your configuration stays local. Export a clean JSON file to transfer favorites, custom names, gestures, and focus rules.",
        style = typography.settingSubtitle,
        color = colors.inkMuted,
    )
    Spacer(modifier = Modifier.height(22.dp))

    ActionButtonRow(
        title = "Export backup (.json)",
        subtitle = "Save local launcher preferences to storage",
        actionLabel = "export",
        onClick = { exportLauncher.launch("still-launcher-backup.json") },
    )
    HairlineDivider()
    ActionButtonRow(
        title = "Import backup (.json)",
        subtitle = "Restore saved layout, focus rules, and theme",
        actionLabel = "import",
        onClick = { importLauncher.launch(arrayOf("application/json", "text/plain")) },
    )
    HairlineDivider()
    ActionButtonRow(
        title = "Reset to defaults",
        subtitle = "Restore Obsidian + Sage theme and default gestures",
        actionLabel = "reset",
        onClick = viewModel::resetAllSettings,
    )
}

@Composable
private fun AboutSettingsPage(
    isDefaultHome: Boolean,
    viewModel: LauncherViewModel,
) {
    val colors = StillTheme.colors
    val typography = StillTheme.typography

    Text(
        text = buildAnnotatedString {
            append("still")
            withStyle(SpanStyle(color = colors.accent)) { append(".") }
        },
        style = typography.clockDigit.copy(fontSize = typography.screenTitle.fontSize * 1.6f),
        color = colors.ink,
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
        text = "Version ${BuildConfig.VERSION_NAME}  ·  Quiet Geometry",
        style = typography.sectionLabel,
        color = colors.inkMuted,
    )
    Spacer(modifier = Modifier.height(16.dp))
    Text(
        text = "A minimalist, focus-driven Android launcher with zero ads, zero tracking, and zero internet permission.",
        style = typography.settingSubtitle,
        color = colors.ink,
    )

    Spacer(modifier = Modifier.height(24.dp))
    HairlineDivider()
    ActionButtonRow(
        title = "Default home app",
        subtitle = if (isDefaultHome) "still. is your active home launcher." else "Not set as default yet.",
        actionLabel = if (isDefaultHome) "active" else "set",
        onClick = viewModel::openDefaultHomeSettings,
    )
    HairlineDivider()
    ActionButtonRow(
        title = "Run setup guide",
        subtitle = "Revisit defaults, favorites, appearance, and gestures",
        actionLabel = "open",
        onClick = viewModel::replayOnboarding,
    )
    HairlineDivider()

    Spacer(modifier = Modifier.height(20.dp))
    SectionHeader("PRIVACY & PERMISSIONS")
    Spacer(modifier = Modifier.height(8.dp))
    val permissionsSummary = buildString {
        append("• QUERY_ALL_PACKAGES — used strictly on-device to list and launch installed apps.\n")
        append("• EXPAND_STATUS_BAR — used only when swipe-down is bound to notifications.\n")
        if (BuildConfig.HAS_NOTIFICATION_LISTENER) {
            append("• Notification listener (optional) — filters, hides, and snoozes alerts locally on-device.\n")
        }
        if (BuildConfig.HAS_ACCESSIBILITY_LOCK) {
            append("• Accessibility (optional) — used solely for double-tap screen lock with zero content reading.\n")
        }
        append("• INTERNET — intentionally omitted. No data ever leaves your phone.")
    }
    Text(
        text = permissionsSummary,
        style = typography.caption,
        color = colors.inkMuted,
    )
}

@Composable
private fun SectionHeader(label: String) {
    Text(
        text = label,
        style = StillTheme.typography.sectionLabel,
        color = StillTheme.colors.inkMuted,
        modifier = Modifier.semantics { heading() },
    )
}

@Composable
private fun HairlineDivider() {
    HorizontalDivider(thickness = 1.dp, color = StillTheme.colors.hairline)
}

@Composable
private fun ToggleSettingRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val colors = StillTheme.colors
    val typography = StillTheme.typography

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = typography.settingTitle, color = colors.ink)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = subtitle, style = typography.settingSubtitle, color = colors.inkMuted)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = colors.onAccent,
                checkedTrackColor = colors.accent,
                uncheckedThumbColor = colors.inkMuted,
                uncheckedTrackColor = colors.surface,
                uncheckedBorderColor = colors.hairline,
            ),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun <T> ChoiceRow(
    options: List<T>,
    selected: T,
    label: (T) -> String,
    onSelect: (T) -> Unit,
) {
    val colors = StillTheme.colors
    val typography = StillTheme.typography
    val accent = colors.accent

    Spacer(modifier = Modifier.height(6.dp))
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(20.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        options.forEach { option ->
            val isSelected = option == selected
            Box(
                modifier = Modifier
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .clickable { onSelect(option) }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(
                    text = label(option),
                    style = typography.settingSubtitle.copy(
                        fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal,
                    ),
                    color = if (isSelected) colors.accent else colors.inkMuted,
                    modifier = Modifier.drawBehind {
                        if (isSelected) {
                            val stroke = 1.5.dp.toPx()
                            val y = size.height + 4.dp.toPx()
                            drawLine(
                                color = accent,
                                start = Offset(0f, y),
                                end = Offset(size.width, y),
                                strokeWidth = stroke,
                            )
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun ActionButtonRow(
    title: String,
    subtitle: String,
    actionLabel: String,
    onClick: () -> Unit,
) {
    val colors = StillTheme.colors
    val typography = StillTheme.typography
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = typography.settingTitle, color = colors.ink)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = subtitle, style = typography.settingSubtitle, color = colors.inkMuted)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = actionLabel.uppercase(),
            style = typography.sectionLabel,
            color = colors.accent,
        )
    }
}

@Composable
private fun InlineControl(
    label: String,
    accent: Boolean = true,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = StillTheme.typography.sectionLabel,
            color = if (accent) StillTheme.colors.accent else StillTheme.colors.inkMuted,
        )
    }
}

@Composable
private fun AppToggleItem(
    app: AppEntry,
    actionLabel: String,
    highlighted: Boolean = false,
    onClick: () -> Unit,
) {
    val colors = StillTheme.colors
    val typography = StillTheme.typography
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 46.dp)
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = app.displayLabel,
            style = typography.settingTitle,
            color = colors.ink,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = actionLabel.uppercase(),
            style = typography.sectionLabel,
            color = if (highlighted) colors.accent else colors.inkMuted,
        )
    }
}
