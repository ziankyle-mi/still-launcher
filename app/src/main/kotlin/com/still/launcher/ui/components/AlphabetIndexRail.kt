package com.still.launcher.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.still.launcher.ui.theme.StillEaseOut
import com.still.launcher.ui.theme.StillTheme

/**
 * Right-edge scrubbable A-Z index rail matching the All Apps mockup,
 * paired with a quiet floating architectural letter loupe while actively scrubbing.
 */
@Composable
fun AlphabetIndexRail(
    letters: List<Char>,
    activeIndex: Int,
    onSelectIndex: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (letters.isEmpty()) return

    val colors = StillTheme.colors
    val typography = StillTheme.typography
    val motion = StillTheme.motion
    val haptic = LocalHapticFeedback.current

    var railHeightPx by remember { mutableIntStateOf(1) }
    var lastHapticIndex by remember { mutableIntStateOf(-1) }
    var isScrubbing by remember { mutableStateOf(false) }
    var scrubbedLetter by remember { mutableStateOf(letters.first()) }

    fun indexForOffset(yPx: Float): Int {
        if (railHeightPx <= 0 || letters.isEmpty()) return 0
        val fraction = (yPx / railHeightPx.toFloat()).coerceIn(0f, 0.999f)
        return (fraction * letters.size).toInt().coerceIn(0, letters.lastIndex)
    }

    fun emitSelection(idx: Int) {
        scrubbedLetter = letters.getOrElse(idx) { letters.first() }
        if (idx != lastHapticIndex) {
            lastHapticIndex = idx
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
        onSelectIndex(idx)
    }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Architectural floating scrub loupe (only visible while dragging)
        AnimatedVisibility(
            visible = isScrubbing && motion.enableScrubLoupe,
            enter = fadeIn(tween(motion.microMs, easing = StillEaseOut)) +
                scaleIn(tween(motion.microMs, easing = StillEaseOut), initialScale = 0.92f),
            exit = fadeOut(tween(motion.microMs, easing = StillEaseOut)) +
                scaleOut(tween(motion.microMs, easing = StillEaseOut), targetScale = 0.94f),
        ) {
            Box(
                modifier = Modifier
                    .padding(end = 12.dp)
                    .size(46.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(colors.surface)
                    .border(1.dp, colors.hairline, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(4.dp)
                        .clip(RoundedCornerShape(1.dp))
                        .background(colors.accent),
                )
                Text(
                    text = scrubbedLetter.toString(),
                    style = typography.screenTitle,
                    color = colors.ink,
                )
            }
        }

        Column(
            modifier = Modifier
                .width(34.dp)
                .semantics { contentDescription = "Alphabetical app index" }
                .onSizeChanged { railHeightPx = it.height.coerceAtLeast(1) }
                .pointerInput(letters) {
                    detectTapGestures { offset ->
                        emitSelection(indexForOffset(offset.y))
                    }
                }
                .pointerInput(letters) {
                    detectVerticalDragGestures(
                        onDragStart = { offset ->
                            isScrubbing = true
                            emitSelection(indexForOffset(offset.y))
                        },
                        onVerticalDrag = { change, _ ->
                            change.consume()
                            emitSelection(indexForOffset(change.position.y))
                        },
                        onDragEnd = { isScrubbing = false },
                        onDragCancel = { isScrubbing = false },
                    )
                }
                .padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
        ) {
            // Signature vertical Sage bar indicator at top of index rail
            Box(
                modifier = Modifier
                    .width(if (isScrubbing) 3.dp else 2.5.dp)
                    .height(18.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(colors.accent),
            )
            Spacer(modifier = Modifier.height(4.dp))

            letters.forEachIndexed { index, letter ->
                val isActive = index == activeIndex
                Text(
                    text = letter.toString(),
                    style = typography.indexLetter,
                    color = if (isActive) colors.accent else colors.inkMuted,
                    modifier = Modifier.semantics {
                        contentDescription = "Jump to $letter"
                        role = Role.Button
                        onClick {
                            emitSelection(index)
                            true
                        }
                    },
                )
            }
        }
    }
}
