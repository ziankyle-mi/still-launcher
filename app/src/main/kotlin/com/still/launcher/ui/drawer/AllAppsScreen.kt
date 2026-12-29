package com.still.launcher.ui.drawer

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import com.still.launcher.data.AppEntry
import com.still.launcher.data.AppSection
import com.still.launcher.data.LauncherSettings
import com.still.launcher.domain.StillGlyph
import com.still.launcher.ui.components.AlphabetIndexRail
import com.still.launcher.ui.components.StillAppRow
import com.still.launcher.ui.components.StillIcon
import com.still.launcher.ui.theme.StillEaseOut
import com.still.launcher.ui.theme.StillTheme
import kotlinx.coroutines.launch

@Composable
fun AllAppsScreen(
    settings: LauncherSettings,
    sections: List<AppSection>,
    unreadPackages: Set<String>,
    selectionMode: Boolean = false,
    selectedAppKeys: Set<String> = emptySet(),
    hasBottomNotice: Boolean = false,
    loadSystemIcon: suspend (String) -> ImageBitmap?,
    onAppClick: (AppEntry) -> Unit,
    onAppLongClick: (AppEntry) -> Unit,
    onEnterSelectionMode: () -> Unit = {},
    onToggleAppSelection: (String) -> Unit = {},
    onClearSelection: () -> Unit = {},
    onExitSelectionMode: () -> Unit = {},
    onBatchHideSelected: () -> Unit = {},
    onBatchUninstallSelected: () -> Unit = {},
    onOpenSearch: () -> Unit,
    onOpenSettings: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = StillTheme.colors
    val typography = StillTheme.typography
    val motion = StillTheme.motion
    val density = LocalDensity.current
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    val letters = remember(sections) { sections.map { it.letter } }

    // Precompute flat item offsets for instant 1:1 A-Z rail jumping
    val sectionOffsets = remember(sections) {
        val offsets = IntArray(sections.size)
        var cursor = 0
        sections.forEachIndexed { idx, section ->
            offsets[idx] = cursor
            cursor += 1 + section.apps.size
        }
        offsets
    }

    val activeSectionIndex by remember(sectionOffsets) {
        derivedStateOf {
            val firstVisible = listState.firstVisibleItemIndex
            var current = 0
            for (i in sectionOffsets.indices) {
                if (sectionOffsets[i] <= firstVisible) current = i else break
            }
            current
        }
    }

    val dismissThresholdPx = with(density) { 64.dp.toPx() }
    var pullDownPx by remember { mutableFloatStateOf(0f) }

    val smoothPullY by animateFloatAsState(
        targetValue = if (motion.enableParallax) pullDownPx else 0f,
        animationSpec = tween(
            durationMillis = if (pullDownPx == 0f) motion.transitionMs else 16,
            easing = StillEaseOut,
        ),
        label = "drawer_pull_dismiss",
    )

    // Swipe down at the top of the list closes All Apps smoothly without interfering with scrolling
    val swipeDownToClose = remember(listState, dismissThresholdPx) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (pullDownPx > 0f && available.y < 0f) {
                    val consumedY = available.y.coerceAtLeast(-pullDownPx)
                    pullDownPx = (pullDownPx + consumedY).coerceAtLeast(0f)
                    return Offset(0f, consumedY)
                }
                return Offset.Zero
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                val atTop = listState.firstVisibleItemIndex == 0 &&
                    listState.firstVisibleItemScrollOffset == 0
                if (atTop && source == NestedScrollSource.UserInput && available.y > 0f) {
                    pullDownPx = (pullDownPx + available.y * 0.55f).coerceAtMost(dismissThresholdPx * 2.2f)
                    return Offset(0f, available.y)
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (pullDownPx >= dismissThresholdPx || (pullDownPx > 12f && available.y > 700f)) {
                    pullDownPx = 0f
                    onClose()
                    return available
                }
                pullDownPx = 0f
                return Velocity.Zero
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .nestedScroll(swipeDownToClose)
            .graphicsLayer {
                if (motion.enableParallax && smoothPullY > 0f) {
                    translationY = smoothPullY * 0.65f
                    val progress = (smoothPullY / (dismissThresholdPx * 1.6f)).coerceIn(0f, 1f)
                    alpha = 1f - (progress * 0.28f)
                }
            }
            .statusBarsPadding()
            .then(if (hasBottomNotice) Modifier else Modifier.navigationBarsPadding()),
    ) {
        // Header: "/ Apps" + Search action + Stepped architectural hairline (also accepts swipe-down to close)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .pointerInput(dismissThresholdPx) {
                    var dragY = 0f
                    detectVerticalDragGestures(
                        onDragStart = { dragY = 0f },
                        onVerticalDrag = { _, amount ->
                            dragY += amount
                            if (dragY > 0f) {
                                pullDownPx = (dragY * 0.55f).coerceAtMost(dismissThresholdPx * 2f)
                            }
                        },
                        onDragEnd = {
                            if (dragY >= dismissThresholdPx) {
                                pullDownPx = 0f
                                onClose()
                            } else {
                                pullDownPx = 0f
                            }
                        },
                        onDragCancel = { pullDownPx = 0f },
                    )
                }
                .padding(start = 24.dp, end = 24.dp, top = 16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (selectionMode) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clickable(
                                role = Role.Button,
                                onClick = onExitSelectionMode,
                            ),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        StillIcon(
                            glyph = StillGlyph.CLOSE,
                            contentDescription = "Exit selection",
                            size = 19.dp,
                            tint = colors.ink,
                        )
                    }
                    Text(
                        text = if (selectedAppKeys.isEmpty()) "Select apps" else "${selectedAppKeys.size} selected",
                        style = typography.screenTitle,
                        color = colors.ink,
                        modifier = Modifier.weight(1f),
                    )
                    if (selectedAppKeys.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable(
                                    role = Role.Button,
                                    onClick = onClearSelection,
                                )
                                .padding(horizontal = 4.dp, vertical = 8.dp),
                            contentAlignment = Alignment.CenterEnd,
                        ) {
                            Text(
                                text = "CLEAR",
                                style = typography.sectionLabel,
                                color = colors.inkMuted,
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "/",
                            style = typography.screenTitle,
                            color = colors.inkMuted,
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Apps",
                            style = typography.screenTitle,
                            color = colors.ink,
                        )
                    }

                    if (sections.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable(
                                    role = Role.Button,
                                    onClick = onEnterSelectionMode,
                                )
                                .padding(horizontal = 6.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "SELECT",
                                style = typography.sectionLabel,
                                color = colors.inkMuted,
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clickable(
                                role = Role.Button,
                                onClick = onOpenSearch,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        StillIcon(
                            glyph = StillGlyph.SEARCH,
                            contentDescription = "Search apps",
                            size = 20.dp,
                            tint = colors.ink,
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clickable(
                                role = Role.Button,
                                onClick = onOpenSettings,
                            ),
                        contentAlignment = Alignment.CenterEnd,
                    ) {
                        StillIcon(
                            glyph = StillGlyph.SETTINGS,
                            contentDescription = "still. settings",
                            size = 20.dp,
                            tint = colors.inkMuted,
                        )
                    }
                }
            }

            HorizontalDivider(
                thickness = 1.dp,
                color = colors.ink.copy(alpha = if (colors.isDark) 0.36f else 0.24f),
                modifier = Modifier.padding(top = 6.dp),
            )
        }

        // Grouped Minimal List + Right-edge A-Z scrub index & loupe
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (sections.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (settings.focusModeEnabled) "All other apps muted in Focus." else "No visible apps.",
                        style = typography.settingSubtitle,
                        color = colors.inkMuted,
                    )
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 24.dp,
                        end = if (settings.showAlphabetIndex) 48.dp else 24.dp,
                        top = 12.dp,
                        bottom = 32.dp,
                    ),
                ) {
                    sections.forEach { section ->
                        item(
                            key = "header_${section.letter}",
                            contentType = "section_header",
                        ) {
                            Text(
                                text = section.letter.toString(),
                                style = typography.sectionLabel,
                                color = colors.inkMuted,
                                modifier = Modifier
                                    .semantics { heading() }
                                    .padding(top = 14.dp, bottom = 4.dp),
                            )
                        }
                        items(
                            items = section.apps,
                            key = { it.componentKey },
                            contentType = { "app_row" },
                        ) { app ->
                            val badge = when {
                                app.componentKey in settings.focusBlockedAppKeys -> "FOCUS"
                                settings.mindfulPauseSeconds > 0 && app.componentKey in settings.pausedAppKeys -> "${settings.mindfulPauseSeconds}S"
                                else -> null
                            }
                            val isSelected = selectionMode && app.componentKey in selectedAppKeys
                            StillAppRow(
                                entry = app,
                                iconStyle = settings.iconStyle,
                                showIcon = settings.showDrawerIcons,
                                loadSystemIcon = loadSystemIcon,
                                onClick = {
                                    if (selectionMode) {
                                        onToggleAppSelection(app.componentKey)
                                    } else {
                                        onAppClick(app)
                                    }
                                },
                                onLongClick = {
                                    if (selectionMode) {
                                        onToggleAppSelection(app.componentKey)
                                    } else {
                                        onAppLongClick(app)
                                    }
                                },
                                badgeLabel = if (selectionMode) null else badge,
                                hasNotificationDot = !selectionMode &&
                                    settings.showNotificationDots &&
                                    app.packageName in unreadPackages,
                                selectionMode = selectionMode,
                                isSelected = isSelected,
                            )
                        }
                    }
                }

                if (settings.showAlphabetIndex && letters.isNotEmpty()) {
                    AlphabetIndexRail(
                        letters = letters,
                        activeIndex = activeSectionIndex,
                        onSelectIndex = { targetIdx ->
                            val scrollTarget = sectionOffsets.getOrNull(targetIdx) ?: 0
                            coroutineScope.launch {
                                listState.scrollToItem(scrollTarget)
                            }
                        },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 42.dp, end = 8.dp),
                    )
                }
            }
        }

        // Docked hairline batch action bar for multi-select Hide / Delete
        AnimatedVisibility(
            visible = selectionMode,
            enter = expandVertically(
                animationSpec = tween(motion.microMs, easing = StillEaseOut),
                expandFrom = Alignment.Bottom,
            ) + fadeIn(tween(motion.microMs, easing = StillEaseOut)),
            exit = shrinkVertically(
                animationSpec = tween(motion.microMs, easing = StillEaseOut),
                shrinkTowards = Alignment.Bottom,
            ) + fadeOut(tween(motion.microMs, easing = StillEaseOut)),
        ) {
            val count = selectedAppKeys.size
            val hasSelection = count > 0
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.background),
            ) {
                HorizontalDivider(thickness = 1.dp, color = colors.hairline)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .padding(horizontal = 24.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable(
                                enabled = hasSelection,
                                role = Role.Button,
                                onClick = onBatchHideSelected,
                            )
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        StillIcon(
                            glyph = StillGlyph.EYE_OFF,
                            contentDescription = null,
                            size = 17.dp,
                            tint = if (hasSelection) colors.accent else colors.inkMuted.copy(alpha = 0.45f),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (hasSelection) "HIDE ($count)" else "HIDE",
                            style = typography.sectionLabel,
                            color = if (hasSelection) colors.accent else colors.inkMuted.copy(alpha = 0.45f),
                        )
                    }

                    Row(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable(
                                enabled = hasSelection,
                                role = Role.Button,
                                onClick = onBatchUninstallSelected,
                            )
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        StillIcon(
                            glyph = StillGlyph.TRASH,
                            contentDescription = null,
                            size = 17.dp,
                            tint = if (hasSelection) colors.ink else colors.inkMuted.copy(alpha = 0.45f),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (hasSelection) "DELETE ($count)" else "DELETE",
                            style = typography.sectionLabel,
                            color = if (hasSelection) colors.ink else colors.inkMuted.copy(alpha = 0.45f),
                        )
                    }
                }
            }
        }
    }
}
