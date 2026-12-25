package com.still.launcher.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.still.launcher.data.AppEntry
import com.still.launcher.data.ClockFormat
import com.still.launcher.data.HomeItem
import com.still.launcher.data.LauncherSettings
import com.still.launcher.data.StillWallpaper
import com.still.launcher.domain.StillGlyph
import com.still.launcher.ui.LauncherViewModel
import com.still.launcher.ui.theme.StillTheme

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HomeCustomizeSheet(
    settings: LauncherSettings,
    allApps: List<AppEntry>,
    homeItems: List<HomeItem>,
    onSelectClockFormat: (ClockFormat) -> Unit,
    onSelectWallpaperPreset: (StillWallpaper) -> Unit,
    onSetShowClock: (Boolean) -> Unit,
    onSetShowDate: (Boolean) -> Unit,
    onSetShowBattery: (Boolean) -> Unit,
    onSetShowHomeIcons: (Boolean) -> Unit,
    onSetShowNotificationDots: (Boolean) -> Unit,
    onSetShowGeometry: (Boolean) -> Unit,
    onToggleFavorite: (AppEntry) -> Unit,
    onMoveFavorite: (String, Int) -> Unit,
    onCreateFolder: (String) -> Unit,
    onEditFolder: (String) -> Unit,
    onDeleteFolder: (String) -> Unit,
    onOpenSettings: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = StillTheme.colors
    val typography = StillTheme.typography
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var activeTab by remember { mutableIntStateOf(0) } // 0 = Layout, 1 = Apps & Folders
    var filterQuery by remember { mutableStateOf("") }
    var newFolderName by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.background,
        contentColor = colors.ink,
        dragHandle = null,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 18.dp),
        ) {
            // Header row: HOME + Settings + Done
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "HOME",
                    style = typography.sectionLabel,
                    color = colors.accent,
                )
                Spacer(modifier = Modifier.weight(1f))
                SheetTextAction(label = "Settings", accent = false, onClick = onOpenSettings)
                Spacer(modifier = Modifier.width(8.dp))
                SheetTextAction(label = "Done", accent = true, onClick = onDismiss)
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Pure-text tab strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                SheetTextTab(
                    label = "Elements & Clock",
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                )
                SheetTextTab(
                    label = "Apps & Folders (${homeItems.size}/${LauncherViewModel.MAX_HOME_SLOTS})",
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                )
            }

            HorizontalDivider(thickness = 1.dp, color = colors.hairline)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(top = 14.dp, bottom = 12.dp),
            ) {
                if (activeTab == 0) {
                    Text(
                        text = "CLOCK FORMAT",
                        style = typography.sectionLabel,
                        color = colors.inkMuted,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        val accent = colors.accent
                        ClockFormat.entries.forEach { format ->
                            val selected = settings.clockFormat == format
                            Box(
                                modifier = Modifier
                                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                    .clickable { onSelectClockFormat(format) }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.CenterStart,
                            ) {
                                Text(
                                    text = format.label,
                                    style = typography.settingSubtitle.copy(
                                        fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
                                    ),
                                    color = if (selected) colors.accent else colors.inkMuted,
                                    modifier = Modifier.drawBehind {
                                        if (selected) {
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

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "WALLPAPER",
                        style = typography.sectionLabel,
                        color = colors.inkMuted,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        val accent = colors.accent
                        val activeWallpaper = if (!settings.customWallpaperPath.isNullOrBlank()) {
                            null
                        } else if (settings.showGeometryBackdrop) {
                            settings.wallpaperPreset
                        } else {
                            StillWallpaper.NONE
                        }
                        StillWallpaper.entries.forEach { preset ->
                            val selected = activeWallpaper == preset
                            Box(
                                modifier = Modifier
                                    .defaultMinSize(minWidth = 48.dp, minHeight = 44.dp)
                                    .clickable { onSelectWallpaperPreset(preset) }
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.CenterStart,
                            ) {
                                Text(
                                    text = preset.label,
                                    style = typography.settingSubtitle.copy(
                                        fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
                                    ),
                                    color = if (selected) colors.accent else colors.inkMuted,
                                    modifier = Modifier.drawBehind {
                                        if (selected) {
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

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "SHOW ON HOME",
                        style = typography.sectionLabel,
                        color = colors.inkMuted,
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    HomeElementToggleRow("Clock", settings.showClock, onSetShowClock)
                    HorizontalDivider(thickness = 1.dp, color = colors.hairline)
                    HomeElementToggleRow("Date", settings.showDate, onSetShowDate)
                    HorizontalDivider(thickness = 1.dp, color = colors.hairline)
                    HomeElementToggleRow("Battery", settings.showBattery, onSetShowBattery)
                    HorizontalDivider(thickness = 1.dp, color = colors.hairline)
                    HomeElementToggleRow("App icons", settings.showHomeIcons, onSetShowHomeIcons)
                    HorizontalDivider(thickness = 1.dp, color = colors.hairline)
                    HomeElementToggleRow("Notification dots", settings.showNotificationDots, onSetShowNotificationDots)
                    HorizontalDivider(thickness = 1.dp, color = colors.hairline)
                    HomeElementToggleRow("Quiet geometry", settings.showGeometryBackdrop, onSetShowGeometry)
                } else {
                    // Quick inline folder creator
                    Text(
                        text = "NEW FOLDER",
                        style = typography.sectionLabel,
                        color = colors.inkMuted,
                    )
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
                        SheetTextAction("create", accent = true) {
                            val name = newFolderName.trim().ifEmpty { "Social Media" }
                            newFolderName = ""
                            onCreateFolder(name)
                        }
                    }
                    HorizontalDivider(thickness = 1.dp, color = colors.hairline)
                    Spacer(modifier = Modifier.height(16.dp))

                    if (homeItems.isNotEmpty()) {
                        Text(
                            text = "ON HOME (${homeItems.size}/${LauncherViewModel.MAX_HOME_SLOTS})",
                            style = typography.sectionLabel,
                            color = colors.inkMuted,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        homeItems.forEachIndexed { idx, item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                when (item) {
                                    is HomeItem.PinnedApp -> {
                                        Text(
                                            text = item.entry.displayLabel,
                                            style = typography.settingTitle,
                                            color = colors.ink,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f),
                                        )
                                        if (idx > 0) {
                                            SheetTextAction("up", accent = true) {
                                                onMoveFavorite(item.slotKey, -1)
                                            }
                                        }
                                        if (idx < homeItems.lastIndex) {
                                            SheetTextAction("down", accent = true) {
                                                onMoveFavorite(item.slotKey, 1)
                                            }
                                        }
                                        SheetTextAction("remove", accent = false) {
                                            onToggleFavorite(item.entry)
                                        }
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
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier
                                                .weight(1f)
                                                .clickable { onEditFolder(item.folder.id) },
                                        )
                                        if (idx > 0) {
                                            SheetTextAction("up", accent = true) {
                                                onMoveFavorite(item.slotKey, -1)
                                            }
                                        }
                                        if (idx < homeItems.lastIndex) {
                                            SheetTextAction("down", accent = true) {
                                                onMoveFavorite(item.slotKey, 1)
                                            }
                                        }
                                        SheetTextAction("edit", accent = true) {
                                            onEditFolder(item.folder.id)
                                        }
                                        SheetTextAction("remove", accent = false) {
                                            onDeleteFolder(item.folder.id)
                                        }
                                    }
                                }
                            }
                            HorizontalDivider(thickness = 1.dp, color = colors.hairline)
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    Text(
                        text = "ADD TO HOME",
                        style = typography.sectionLabel,
                        color = colors.inkMuted,
                    )
                    Spacer(modifier = Modifier.height(4.dp))

                    BasicTextField(
                        value = filterQuery,
                        onValueChange = { filterQuery = it },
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
                                    if (filterQuery.isEmpty()) {
                                        Text(
                                            text = "/ Filter apps...",
                                            style = typography.settingSubtitle,
                                            color = colors.inkMuted,
                                        )
                                    }
                                    inner()
                                }
                                HorizontalDivider(thickness = 1.dp, color = colors.hairline)
                            }
                        },
                    )

                    val unpinned = remember(allApps, settings.favoriteKeys, settings.hiddenAppKeys, filterQuery) {
                        val q = filterQuery.trim().lowercase()
                        allApps.filter { app ->
                            app.componentKey !in settings.favoriteKeys &&
                                app.componentKey !in settings.hiddenAppKeys &&
                                (q.isEmpty() ||
                                    app.displayLabel.lowercase().contains(q) ||
                                    app.rawLabel.lowercase().contains(q))
                        }
                    }

                    unpinned.forEach { app ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clickable { onToggleFavorite(app) }
                                .padding(vertical = 8.dp),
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
                                text = "ADD",
                                style = typography.sectionLabel,
                                color = colors.accent,
                            )
                        }
                        HorizontalDivider(thickness = 1.dp, color = colors.hairline)
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeElementToggleRow(
    label: String,
    visible: Boolean,
    onToggle: (Boolean) -> Unit,
) {
    val colors = StillTheme.colors
    val typography = StillTheme.typography
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp)
            .clickable(role = Role.Switch) { onToggle(!visible) }
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = typography.settingTitle,
            color = if (visible) colors.ink else colors.inkMuted,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = if (visible) "SHOWING" else "REMOVED",
            style = typography.sectionLabel.copy(
                fontWeight = if (visible) FontWeight.Medium else FontWeight.Normal,
            ),
            color = if (visible) colors.accent else colors.inkMuted,
        )
    }
}

@Composable
private fun SheetTextTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = StillTheme.colors
    val typography = StillTheme.typography
    val accent = colors.accent
    Box(
        modifier = Modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text = label,
            style = typography.settingSubtitle.copy(
                fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
            ),
            color = if (selected) colors.accent else colors.inkMuted,
            modifier = Modifier.drawBehind {
                if (selected) {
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

@Composable
private fun SheetTextAction(
    label: String,
    accent: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label.uppercase(),
            style = StillTheme.typography.sectionLabel,
            color = if (accent) StillTheme.colors.accent else StillTheme.colors.inkMuted,
        )
    }
}
