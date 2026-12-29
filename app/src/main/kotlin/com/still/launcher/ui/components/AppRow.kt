package com.still.launcher.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.still.launcher.data.AppEntry
import com.still.launcher.data.IconStyle
import com.still.launcher.domain.MinimalGlyphMapper
import com.still.launcher.domain.StillGlyph
import com.still.launcher.ui.theme.StillEaseOut
import com.still.launcher.ui.theme.StillTheme

private val MonochromeColorFilter = ColorFilter.colorMatrix(
    ColorMatrix().apply { setToSaturation(0f) },
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun StillAppRow(
    entry: AppEntry,
    iconStyle: IconStyle,
    showIcon: Boolean,
    loadSystemIcon: suspend (String) -> ImageBitmap?,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailingArrow: Boolean = false,
    horizontalPadding: Dp = 0.dp,
    badgeLabel: String? = null,
    hasNotificationDot: Boolean = false,
    selectionMode: Boolean = false,
    isSelected: Boolean = false,
) {
    val colors = StillTheme.colors
    val typography = StillTheme.typography
    val motion = StillTheme.motion
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && motion.enablePressScale) 0.985f else 1f,
        animationSpec = tween(durationMillis = motion.microMs, easing = StillEaseOut),
        label = "app_row_press_scale",
    )

    val pressShiftX by animateFloatAsState(
        targetValue = if (isPressed && motion.enableDirectionalScale) 4f else 0f,
        animationSpec = tween(durationMillis = motion.microMs, easing = StillEaseOut),
        label = "app_row_press_shift",
    )

    val rowBg = when {
        isSelected -> colors.surface.copy(alpha = 0.65f)
        isPressed -> colors.surface.copy(alpha = 0.72f)
        else -> Color.Transparent
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
                translationX = pressShiftX
            }
            .clip(RoundedCornerShape(8.dp))
            .background(rowBg)
            .semantics {
                contentDescription = when {
                    selectionMode && isSelected -> "${entry.displayLabel}, selected"
                    selectionMode -> "${entry.displayLabel}, not selected"
                    hasNotificationDot -> "${entry.displayLabel}, unread notification"
                    else -> entry.displayLabel
                }
            }
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onLongClick()
                },
            )
            .padding(horizontal = horizontalPadding, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (selectionMode) {
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .border(
                        width = 1.dp,
                        color = if (isSelected) colors.accent else colors.hairline,
                        shape = RoundedCornerShape(3.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (isSelected) {
                    StillIcon(
                        glyph = StillGlyph.CHECK,
                        contentDescription = null,
                        size = 13.dp,
                        tint = colors.accent,
                    )
                }
            }
            Spacer(modifier = Modifier.width(14.dp))
        }

        if (showIcon && iconStyle != IconStyle.TEXT_ONLY) {
            AppIconSlot(
                entry = entry,
                iconStyle = iconStyle,
                loadSystemIcon = loadSystemIcon,
            )
            Spacer(modifier = Modifier.width(18.dp))
        }

        Text(
            text = entry.displayLabel,
            style = typography.appLabel,
            color = if (isSelected) colors.accent else colors.ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )

        if (hasNotificationDot) {
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(colors.accent),
            )
        }

        if (!badgeLabel.isNullOrBlank()) {
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = badgeLabel,
                style = typography.indexLetter,
                color = colors.accent.copy(alpha = 0.85f),
            )
        } else if (entry.isWorkProfile) {
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "WORK",
                style = typography.indexLetter,
                color = colors.inkMuted,
            )
        }

        if (trailingArrow) {
            Spacer(modifier = Modifier.width(12.dp))
            StillIcon(
                glyph = StillGlyph.ARROW_UP_RIGHT,
                contentDescription = null,
                size = 17.dp,
                tint = if (isPressed) colors.accent else colors.inkMuted,
            )
        }
    }
}

@Composable
private fun AppIconSlot(
    entry: AppEntry,
    iconStyle: IconStyle,
    loadSystemIcon: suspend (String) -> ImageBitmap?,
) {
    val colors = StillTheme.colors
    Box(
        modifier = Modifier.size(22.dp),
        contentAlignment = Alignment.Center,
    ) {
        when (iconStyle) {
            IconStyle.MONOCHROME_OUTLINE -> {
                val glyph = remember(entry.packageName, entry.displayLabel) {
                    MinimalGlyphMapper.glyphForApp(entry)
                }
                StillIcon(
                    glyph = glyph,
                    contentDescription = null,
                    size = 20.dp,
                    tint = colors.ink,
                )
            }

            IconStyle.MONOCHROME_SYSTEM -> {
                var bitmap by remember(entry.componentKey) { mutableStateOf<ImageBitmap?>(null) }
                LaunchedEffect(entry.componentKey) {
                    bitmap = loadSystemIcon(entry.componentKey)
                }
                val loaded = bitmap
                if (loaded != null) {
                    Image(
                        bitmap = loaded,
                        contentDescription = null,
                        colorFilter = MonochromeColorFilter,
                        modifier = Modifier.size(20.dp),
                    )
                } else {
                    StillIcon(
                        glyph = MinimalGlyphMapper.glyphForApp(entry),
                        contentDescription = null,
                        size = 18.dp,
                        tint = colors.inkMuted,
                    )
                }
            }

            IconStyle.TEXT_ONLY -> Unit
        }
    }
}
