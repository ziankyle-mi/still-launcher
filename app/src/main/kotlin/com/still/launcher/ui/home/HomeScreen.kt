package com.still.launcher.ui.home

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.still.launcher.data.AppEntry
import com.still.launcher.data.ClockFormat
import com.still.launcher.data.GestureSlot
import com.still.launcher.data.HomeItem
import com.still.launcher.data.IconStyle
import com.still.launcher.data.LauncherSettings
import com.still.launcher.data.StillWallpaper
import com.still.launcher.data.WallpaperStorage
import com.still.launcher.domain.StillGlyph
import com.still.launcher.ui.components.StillAppRow
import com.still.launcher.ui.components.StillIcon
import com.still.launcher.ui.components.StillWallpaperBackdrop
import com.still.launcher.ui.theme.StillEaseOut
import com.still.launcher.ui.theme.StillTheme
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.delay

private data class BatterySnapshot(
    val percent: Int = -1,
    val isCharging: Boolean = false,
)

@Composable
private fun rememberBatterySnapshot(): BatterySnapshot {
    val context = LocalContext.current
    var snapshot by remember { mutableStateOf(readBatterySnapshot(context, null)) }

    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                snapshot = readBatterySnapshot(context, intent)
            }
        }
        val sticky = runCatching {
            context.registerReceiver(receiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        }.getOrNull()
        snapshot = readBatterySnapshot(context, sticky)

        onDispose {
            runCatching { context.unregisterReceiver(receiver) }
        }
    }

    return snapshot
}

private fun readBatterySnapshot(context: Context, intent: Intent?): BatterySnapshot {
    if (intent != null) {
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        if (level >= 0) {
            return BatterySnapshot(percent = (level * 100 / scale).coerceIn(0, 100), isCharging = charging)
        }
    }
    val bm = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
    val pct = bm?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY) ?: -1
    return BatterySnapshot(percent = pct.takeIf { it in 0..100 } ?: -1, isCharging = false)
}

@Composable
fun HomeScreen(
    settings: LauncherSettings,
    wallpaperRevision: Int,
    homeItems: List<HomeItem>,
    unreadPackages: Set<String>,
    hasBottomNotice: Boolean = false,
    loadSystemIcon: suspend (String) -> ImageBitmap?,
    onAppClick: (AppEntry) -> Unit,
    onAppLongClick: (AppEntry) -> Unit,
    onEditFolder: (String) -> Unit,
    onGesture: (GestureSlot) -> Unit,
    onCustomizeHome: () -> Unit,
    onOpenClock: () -> Unit,
    onOpenCalendar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = StillTheme.colors
    val typography = StillTheme.typography
    val motion = StillTheme.motion
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val battery = rememberBatterySnapshot()
    var expandedFolderId by remember { mutableStateOf<String?>(null) }

    var now by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = LocalDateTime.now()
            val delayMs = (60 - now.second).coerceAtLeast(1) * 1000L
            delay(delayMs.coerceAtMost(5_000L))
        }
    }

    var customWallpaper by remember(settings.customWallpaperPath, wallpaperRevision) {
        mutableStateOf<ImageBitmap?>(null)
    }
    LaunchedEffect(settings.customWallpaperPath, wallpaperRevision) {
        customWallpaper = WallpaperStorage.loadBitmap(settings.customWallpaperPath)
    }

    var rawDragY by remember { mutableFloatStateOf(0f) }
    val smoothDragY by animateFloatAsState(
        targetValue = if (motion.enableParallax) rawDragY else 0f,
        animationSpec = tween(
            durationMillis = if (rawDragY == 0f) motion.transitionMs else 16,
            easing = StillEaseOut,
        ),
        label = "home_drag_settle",
    )

    val verticalThresholdPx = with(density) { 62.dp.toPx() }
    val horizontalThresholdPx = with(density) { 72.dp.toPx() }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .pointerInput(settings) {
                detectTapGestures(
                    onDoubleTap = { onGesture(GestureSlot.DOUBLE_TAP) },
                    onLongPress = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onCustomizeHome()
                    },
                )
            }
            .pointerInput(settings) {
                var totalX = 0f
                var totalY = 0f
                detectDragGestures(
                    onDragStart = {
                        totalX = 0f
                        totalY = 0f
                    },
                    onDrag = { _, dragAmount ->
                        totalX += dragAmount.x
                        totalY += dragAmount.y
                        rawDragY = (totalY * 0.22f).coerceIn(-48f, 32f)
                    },
                    onDragEnd = {
                        rawDragY = 0f
                        if (abs(totalY) > abs(totalX)) {
                            when {
                                totalY < -verticalThresholdPx -> onGesture(GestureSlot.SWIPE_UP)
                                totalY > verticalThresholdPx -> onGesture(GestureSlot.SWIPE_DOWN)
                            }
                        } else {
                            when {
                                totalX < -horizontalThresholdPx -> onGesture(GestureSlot.SWIPE_LEFT)
                                totalX > horizontalThresholdPx -> onGesture(GestureSlot.SWIPE_RIGHT)
                            }
                        }
                    },
                    onDragCancel = {
                        rawDragY = 0f
                    },
                )
            },
    ) {
        val isWideLayout = maxWidth >= 600.dp

        // Optional user-chosen wallpaper with calibrated dark/light scrim for >= 4.5:1 ink contrast
        val wallpaper = customWallpaper
        if (wallpaper != null) {
            Image(
                bitmap = wallpaper,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        if (motion.enableParallax) {
                            scaleX = 1.04f
                            scaleY = 1.04f
                            translationY = smoothDragY * 0.35f
                        }
                    },
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.background.copy(alpha = settings.wallpaperDimAlpha)),
            )
        }

        val activePreset = if (settings.showGeometryBackdrop) settings.wallpaperPreset else StillWallpaper.NONE
        if (activePreset != StillWallpaper.NONE) {
            StillWallpaperBackdrop(
                preset = activePreset,
                intensity = if (wallpaper != null) 0.72f else 1f,
                parallaxY = smoothDragY * 0.72f,
            )
        }

        val contentModifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .then(if (hasBottomNotice) Modifier else Modifier.navigationBarsPadding())
            .graphicsLayer {
                if (motion.enableParallax) {
                    translationY = smoothDragY * 0.45f
                    val liftProgress = (abs(smoothDragY) / 48f).coerceIn(0f, 1f)
                    alpha = 1f - (liftProgress * 0.14f)
                }
            }
            .padding(horizontal = 28.dp)

        if (isWideLayout) {
            // Adaptive two-column layout for landscape phones, foldables, and tablets
            Row(
                modifier = contentModifier.padding(vertical = 28.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(40.dp),
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    if (settings.showClock || settings.showDate || settings.showBattery) {
                        ClockDateHeader(
                            now = now,
                            battery = battery,
                            clockFormat = settings.clockFormat,
                            use24Hour = settings.use24HourClock,
                            showClock = settings.showClock,
                            showDate = settings.showDate,
                            showBattery = settings.showBattery,
                            onOpenClock = onOpenClock,
                            onOpenCalendar = onOpenCalendar,
                        )
                    }
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    HomeItemsList(
                        settings = settings,
                        homeItems = homeItems,
                        unreadPackages = unreadPackages,
                        expandedFolderId = expandedFolderId,
                        onToggleFolder = { id ->
                            expandedFolderId = if (expandedFolderId == id) null else id
                        },
                        onEditFolder = onEditFolder,
                        loadSystemIcon = loadSystemIcon,
                        onAppClick = { entry ->
                            expandedFolderId = null
                            onAppClick(entry)
                        },
                        onAppLongClick = onAppLongClick,
                    )
                }
            }
        } else {
            Column(modifier = contentModifier) {
                Spacer(modifier = Modifier.height(34.dp))

                if (settings.showClock || settings.showDate || settings.showBattery) {
                    ClockDateHeader(
                        now = now,
                        battery = battery,
                        clockFormat = settings.clockFormat,
                        use24Hour = settings.use24HourClock,
                        showClock = settings.showClock,
                        showDate = settings.showDate,
                        showBattery = settings.showBattery,
                        onOpenClock = onOpenClock,
                        onOpenCalendar = onOpenCalendar,
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                if (homeItems.isNotEmpty()) {
                    Column(
                        modifier = Modifier.fillMaxWidth(0.78f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        HomeItemsList(
                            settings = settings,
                            homeItems = homeItems,
                            unreadPackages = unreadPackages,
                            expandedFolderId = expandedFolderId,
                            onToggleFolder = { id ->
                                expandedFolderId = if (expandedFolderId == id) null else id
                            },
                            onEditFolder = onEditFolder,
                            loadSystemIcon = loadSystemIcon,
                            onAppClick = { entry ->
                                expandedFolderId = null
                                onAppClick(entry)
                            },
                            onAppLongClick = onAppLongClick,
                        )
                    }
                } else {
                    Text(
                        text = "Swipe up for apps, or hold Home to customize.",
                        style = typography.caption,
                        color = colors.inkMuted,
                        modifier = Modifier.padding(vertical = 12.dp),
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HomeItemsList(
    settings: LauncherSettings,
    homeItems: List<HomeItem>,
    unreadPackages: Set<String>,
    expandedFolderId: String?,
    onToggleFolder: (String) -> Unit,
    onEditFolder: (String) -> Unit,
    loadSystemIcon: suspend (String) -> ImageBitmap?,
    onAppClick: (AppEntry) -> Unit,
    onAppLongClick: (AppEntry) -> Unit,
) {
    val colors = StillTheme.colors
    val typography = StillTheme.typography
    val motion = StillTheme.motion
    val haptic = LocalHapticFeedback.current

    homeItems.forEachIndexed { index, item ->
        val settleProgress = remember(item.slotKey, motion.enableStagger) {
            Animatable(if (motion.enableStagger) 0f else 1f)
        }
        if (motion.enableStagger) {
            LaunchedEffect(item.slotKey) {
                delay(index * 24L)
                settleProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(
                        durationMillis = motion.transitionMs,
                        easing = StillEaseOut,
                    ),
                )
            }
        }

        val settleModifier = Modifier.graphicsLayer {
            val p = settleProgress.value
            alpha = p
            translationY = (1f - p) * 14f
        }

        when (item) {
            is HomeItem.PinnedApp -> {
                val app = item.entry
                val pausedBadge = if (settings.mindfulPauseSeconds > 0 &&
                    app.componentKey in settings.pausedAppKeys
                ) {
                    "${settings.mindfulPauseSeconds}S"
                } else {
                    null
                }

                StillAppRow(
                    entry = app,
                    iconStyle = settings.iconStyle,
                    showIcon = settings.showHomeIcons,
                    loadSystemIcon = loadSystemIcon,
                    onClick = { onAppClick(app) },
                    onLongClick = { onAppLongClick(app) },
                    badgeLabel = pausedBadge,
                    hasNotificationDot = settings.showNotificationDots && app.packageName in unreadPackages,
                    modifier = settleModifier,
                )
            }

            is HomeItem.Folder -> {
                val isExpanded = expandedFolderId == item.folder.id
                val showGlyph = settings.showHomeIcons && settings.iconStyle != IconStyle.TEXT_ONLY
                val folderHasUnread = settings.showNotificationDots &&
                    item.apps.any { it.packageName in unreadPackages }

                Column(modifier = settleModifier) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .combinedClickable(
                                onClick = { onToggleFolder(item.folder.id) },
                                onLongClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onEditFolder(item.folder.id)
                                },
                            )
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (showGlyph) {
                            StillIcon(
                                glyph = StillGlyph.FOLDER,
                                contentDescription = null,
                                size = 20.dp,
                                tint = if (isExpanded) colors.accent else colors.ink,
                            )
                            Spacer(modifier = Modifier.width(18.dp))
                        }
                        Text(
                            text = item.folder.name,
                            style = typography.appLabel,
                            color = if (isExpanded) colors.accent else colors.ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        if (folderHasUnread && !isExpanded) {
                            Box(
                                modifier = Modifier
                                    .size(5.dp)
                                    .clip(CircleShape)
                                    .background(colors.accent),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Text(
                            text = "${item.apps.size}",
                            style = typography.indexLetter,
                            color = if (isExpanded) colors.accent else colors.inkMuted,
                        )
                    }

                    AnimatedVisibility(
                        visible = isExpanded,
                        enter = expandVertically(
                            animationSpec = tween(motion.transitionMs, easing = StillEaseOut),
                        ) + fadeIn(tween(motion.microMs, easing = StillEaseOut)),
                        exit = shrinkVertically(
                            animationSpec = tween(motion.microMs, easing = StillEaseOut),
                        ) + fadeOut(tween(motion.microMs, easing = StillEaseOut)),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    start = if (showGlyph) 9.dp else 4.dp,
                                    top = 2.dp,
                                    bottom = 8.dp,
                                )
                                .height(IntrinsicSize.Min),
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .fillMaxHeight()
                                    .background(colors.accent.copy(alpha = 0.55f)),
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(max = 260.dp)
                                    .verticalScroll(rememberScrollState()),
                            ) {
                                if (item.apps.isEmpty()) {
                                    Text(
                                        text = "Empty · hold folder to add apps",
                                        style = typography.caption,
                                        color = colors.inkMuted,
                                        modifier = Modifier
                                            .clickable { onEditFolder(item.folder.id) }
                                            .padding(vertical = 10.dp),
                                    )
                                } else {
                                    item.apps.forEach { folderApp ->
                                        val pausedBadge = if (settings.mindfulPauseSeconds > 0 &&
                                            folderApp.componentKey in settings.pausedAppKeys
                                        ) {
                                            "${settings.mindfulPauseSeconds}S"
                                        } else {
                                            null
                                        }
                                        StillAppRow(
                                            entry = folderApp,
                                            iconStyle = settings.iconStyle,
                                            showIcon = settings.showHomeIcons,
                                            loadSystemIcon = loadSystemIcon,
                                            onClick = { onAppClick(folderApp) },
                                            onLongClick = { onAppLongClick(folderApp) },
                                            badgeLabel = pausedBadge,
                                            hasNotificationDot = settings.showNotificationDots &&
                                                folderApp.packageName in unreadPackages,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ClockDateHeader(
    now: LocalDateTime,
    battery: BatterySnapshot,
    clockFormat: ClockFormat,
    use24Hour: Boolean,
    showClock: Boolean,
    showDate: Boolean,
    showBattery: Boolean,
    onOpenClock: () -> Unit,
    onOpenCalendar: () -> Unit,
) {
    val colors = StillTheme.colors
    val typography = StillTheme.typography
    val density = LocalDensity.current

    // Cap extreme system font scaling on the display clock so 200% accessibility text never wraps digits
    val cappedClockStyle = remember(typography.clockDigit, density.fontScale) {
        if (density.fontScale > 1.3f) {
            val scaleAdjust = 1.3f / density.fontScale
            typography.clockDigit.copy(
                fontSize = (typography.clockDigit.fontSize.value * scaleAdjust).sp,
                lineHeight = (typography.clockDigit.lineHeight.value * scaleAdjust).sp,
            )
        } else {
            typography.clockDigit
        }
    }

    val hourText = remember(now.hour, use24Hour) {
        if (use24Hour) {
            String.format(Locale.US, "%02d", now.hour)
        } else {
            val h12 = now.hour % 12
            String.format(Locale.US, "%02d", if (h12 == 0) 12 else h12)
        }
    }
    val minuteText = remember(now.minute) {
        String.format(Locale.US, "%02d", now.minute)
    }
    val dayOfWeek = remember(now.dayOfWeek) {
        now.format(DateTimeFormatter.ofPattern("EEE", Locale.US)).uppercase(Locale.US)
    }
    val monthDay = remember(now.month, now.dayOfMonth) {
        now.format(DateTimeFormatter.ofPattern("MMM  dd", Locale.US)).uppercase(Locale.US)
    }
    val compactMonthDay = remember(now.month, now.dayOfMonth) {
        now.format(DateTimeFormatter.ofPattern("MMM dd", Locale.US)).uppercase(Locale.US)
    }
    val showRightColumn = showDate || (showBattery && battery.percent >= 0)
    val batteryText = if (battery.isCharging) "${battery.percent}% +" else "${battery.percent}%"

    when (clockFormat) {
        ClockFormat.INLINE -> {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (showClock) {
                    val inlineClockStyle = remember(cappedClockStyle) {
                        cappedClockStyle.copy(
                            fontSize = (cappedClockStyle.fontSize.value * 0.72f).sp,
                            lineHeight = (cappedClockStyle.fontSize.value * 0.78f).sp,
                        )
                    }
                    Text(
                        text = "$hourText:$minuteText",
                        style = inlineClockStyle,
                        color = colors.ink,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier
                            .semantics { contentDescription = "Clock $hourText:$minuteText" }
                            .clickable(role = Role.Button, onClick = onOpenClock),
                    )
                }

                if (showRightColumn) {
                    Row(
                        modifier = Modifier
                            .semantics {
                                val batteryDesc = if (showBattery && battery.percent >= 0) ", battery ${battery.percent} percent" else ""
                                contentDescription = "$dayOfWeek $compactMonthDay$batteryDesc"
                            }
                            .clickable(role = Role.Button, onClick = onOpenCalendar)
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (showDate) {
                            Text(
                                text = "$dayOfWeek, $compactMonthDay",
                                style = typography.dateLabel,
                                color = colors.ink.copy(alpha = 0.85f),
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                        if (showDate && showBattery && battery.percent >= 0) {
                            Spacer(modifier = Modifier.width(10.dp))
                            Box(
                                modifier = Modifier
                                    .size(4.dp)
                                    .clip(RoundedCornerShape(1.dp))
                                    .background(colors.accent),
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                        }
                        if (showBattery && battery.percent >= 0) {
                            Text(
                                text = batteryText,
                                style = typography.sectionLabel,
                                color = if (battery.isCharging) colors.accent else colors.inkMuted,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                }
            }
        }

        ClockFormat.ANALOG -> {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (showClock) {
                    MinimalAnalogClock(
                        hour = now.hour,
                        minute = now.minute,
                        modifier = Modifier
                            .semantics { contentDescription = "Analog clock $hourText:$minuteText" }
                            .clickable(role = Role.Button, onClick = onOpenClock)
                            .padding(end = 20.dp),
                    )
                }

                if (showRightColumn) {
                    DateBatteryColumn(
                        dayOfWeek = dayOfWeek,
                        monthDay = monthDay,
                        battery = battery,
                        batteryText = batteryText,
                        showDate = showDate,
                        showBattery = showBattery,
                        onOpenCalendar = onOpenCalendar,
                    )
                }
            }
        }

        ClockFormat.STACKED -> {
            Row(
                modifier = Modifier.height(IntrinsicSize.Min),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (showClock) {
                    Column(
                        modifier = Modifier
                            .semantics { contentDescription = "Clock $hourText:$minuteText" }
                            .clickable(role = Role.Button, onClick = onOpenClock)
                            .padding(end = 18.dp),
                        verticalArrangement = Arrangement.spacedBy((-8).dp),
                    ) {
                        Text(
                            text = hourText,
                            style = cappedClockStyle,
                            color = colors.ink,
                            maxLines = 1,
                            softWrap = false,
                        )
                        Text(
                            text = minuteText,
                            style = cappedClockStyle,
                            color = colors.ink,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }

                if (showClock && showRightColumn) {
                    Box(
                        modifier = Modifier
                            .padding(vertical = 14.dp)
                            .width(1.dp)
                            .fillMaxHeight()
                            .background(colors.hairline),
                    )
                    Spacer(modifier = Modifier.width(18.dp))
                }

                if (showRightColumn) {
                    DateBatteryColumn(
                        dayOfWeek = dayOfWeek,
                        monthDay = monthDay,
                        battery = battery,
                        batteryText = batteryText,
                        showDate = showDate,
                        showBattery = showBattery,
                        onOpenCalendar = onOpenCalendar,
                    )
                }
            }
        }
    }
}

@Composable
private fun DateBatteryColumn(
    dayOfWeek: String,
    monthDay: String,
    battery: BatterySnapshot,
    batteryText: String,
    showDate: Boolean,
    showBattery: Boolean,
    onOpenCalendar: () -> Unit,
) {
    val colors = StillTheme.colors
    val typography = StillTheme.typography

    Column(
        modifier = Modifier
            .semantics {
                val batteryDesc = if (showBattery && battery.percent >= 0) ", battery ${battery.percent} percent" else ""
                contentDescription = "$dayOfWeek $monthDay$batteryDesc"
            }
            .clickable(role = Role.Button, onClick = onOpenCalendar)
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        if (showDate) {
            Text(
                text = dayOfWeek,
                style = typography.dateLabel,
                color = colors.ink.copy(alpha = 0.85f),
                maxLines = 1,
                softWrap = false,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = monthDay,
                style = typography.dateLabel,
                color = colors.ink.copy(alpha = 0.85f),
                maxLines = 1,
                softWrap = false,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .width(22.dp)
                    .height(2.5.dp)
                    .clip(RoundedCornerShape(1.dp))
                    .background(colors.accent),
            )
        }

        if (showBattery && battery.percent >= 0) {
            if (showDate) Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = batteryText,
                style = typography.sectionLabel,
                color = if (battery.isCharging) colors.accent else colors.inkMuted,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

@Composable
private fun MinimalAnalogClock(
    hour: Int,
    minute: Int,
    modifier: Modifier = Modifier,
) {
    val colors = StillTheme.colors
    Canvas(modifier = modifier.size(92.dp)) {
        val radius = size.minDimension / 2f
        val center = Offset(size.width / 2f, size.height / 2f)

        // Outer 1dp hairline ring
        drawCircle(
            color = colors.hairline,
            radius = radius - 1.dp.toPx(),
            center = center,
            style = Stroke(width = 1.dp.toPx()),
        )

        // 12 precision radial tick marks (4 cardinal, 8 subtle minor)
        val outerTick = radius - 4.dp.toPx()
        for (i in 0 until 12) {
            val angleRad = (i * 30.0 - 90.0) * PI / 180.0
            val isCardinal = i % 3 == 0
            val innerTick = radius - (if (isCardinal) 11.dp.toPx() else 7.5.dp.toPx())
            val start = Offset(
                center.x + (cos(angleRad) * innerTick).toFloat(),
                center.y + (sin(angleRad) * innerTick).toFloat(),
            )
            val end = Offset(
                center.x + (cos(angleRad) * outerTick).toFloat(),
                center.y + (sin(angleRad) * outerTick).toFloat(),
            )
            drawLine(
                color = if (isCardinal) colors.inkMuted else colors.hairline,
                start = start,
                end = end,
                strokeWidth = if (isCardinal) 1.25.dp.toPx() else 1.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }

        // Hour hand
        val hourAngle = (((hour % 12) + minute / 60.0) * 30.0 - 90.0) * PI / 180.0
        val hourLen = radius * 0.50f
        drawLine(
            color = colors.ink,
            start = center,
            end = Offset(
                center.x + (cos(hourAngle) * hourLen).toFloat(),
                center.y + (sin(hourAngle) * hourLen).toFloat(),
            ),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round,
        )

        // Minute hand
        val minuteAngle = (minute * 6.0 - 90.0) * PI / 180.0
        val minuteLen = radius * 0.72f
        drawLine(
            color = colors.ink,
            start = center,
            end = Offset(
                center.x + (cos(minuteAngle) * minuteLen).toFloat(),
                center.y + (sin(minuteAngle) * minuteLen).toFloat(),
            ),
            strokeWidth = 1.4.dp.toPx(),
            cap = StrokeCap.Round,
        )

        // Single Sage center pivot dot
        drawCircle(
            color = colors.accent,
            radius = 2.6.dp.toPx(),
            center = center,
        )
    }
}
