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
import com.still.launcher.data.LauncherSettings
import com.still.launcher.ui.theme.StillTheme

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HomeCustomizeSheet(
    settings: LauncherSettings,
    allApps: List<AppEntry>,
    favoriteApps: List<AppEntry>,
    onSelectClockFormat: (ClockFormat) -> Unit,
    onSetShowClock: (Boolean) -> Unit,
    onSetShowDate: (Boolean) -> Unit,
    onSetShowBattery: (Boolean) -> Unit,
    onSetShowHomeIcons: (Boolean) -> Unit,
    onSetShowGeometry: (Boolean) -> Unit,
    onToggleFavorite: (AppEntry) -> Unit,
    onMoveFavorite: (String, Int) -> Unit,
    onOpenSettings: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = StillTheme.colors
    val typography = StillTheme.typography
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var activeTab by remember { mutableIntStateOf(0) } // 0 = Layout, 1 = Apps
    var filterQuery by remember { mutableStateOf("") }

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
                    label = "Apps (${favoriteApps.size}/8)",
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
                    HomeElementToggleRow("Quiet geometry", settings.showGeometryBackdrop, onSetShowGeometry)
                } else {
                    if (favoriteApps.isNotEmpty()) {
                        Text(
                            text = "ON HOME (${favoriteApps.size}/8)",
                            style = typography.sectionLabel,
                            color = colors.inkMuted,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        favoriteApps.forEachIndexed { idx, app ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .padding(vertical = 4.dp),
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
                                if (idx > 0) {
                                    SheetTextAction("up", accent = true) {
                                        onMoveFavorite(app.componentKey, -1)
                                    }
                                }
                                if (idx < favoriteApps.lastIndex) {
                                    SheetTextAction("down", accent = true) {
                                        onMoveFavorite(app.componentKey, 1)
                                    }
                                }
                                SheetTextAction("remove", accent = false) {
                                    onToggleFavorite(app)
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
