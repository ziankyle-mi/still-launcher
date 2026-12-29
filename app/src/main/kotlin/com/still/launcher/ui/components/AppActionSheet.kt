package com.still.launcher.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.still.launcher.data.AppEntry
import com.still.launcher.domain.StillGlyph
import com.still.launcher.ui.theme.StillTheme
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppActionSheet(
    entry: AppEntry,
    isFavorite: Boolean,
    isHidden: Boolean,
    isFocusBlocked: Boolean,
    isMindfulPaused: Boolean,
    showNotificationMute: Boolean = false,
    isNotificationsMuted: Boolean = false,
    onToggleFavorite: () -> Unit,
    onRename: () -> Unit,
    onToggleMuteNotifications: () -> Unit = {},
    onToggleFocusBlock: () -> Unit,
    onToggleMindfulPause: () -> Unit,
    onToggleHide: () -> Unit,
    onSelectMultiple: () -> Unit = {},
    onAppInfo: () -> Unit,
    onUninstall: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = StillTheme.colors
    val typography = StillTheme.typography
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surface,
        contentColor = colors.ink,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 8.dp)
                    .width(34.dp)
                    .height(2.5.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(colors.inkMuted.copy(alpha = 0.5f)),
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 8.dp),
        ) {
            Text(
                text = entry.displayLabel,
                style = typography.screenTitle,
                color = colors.ink,
            )
            Text(
                text = if (entry.customLabel != null) {
                    "Original: ${entry.rawLabel}  ·  ${entry.packageName}"
                } else {
                    entry.packageName
                },
                style = typography.caption,
                color = colors.inkMuted,
            )
            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(thickness = 1.dp, color = colors.hairline)

            SheetActionRow(
                glyph = StillGlyph.PIN,
                label = if (isFavorite) "Remove from Home" else "Pin to Home",
                accent = isFavorite,
                onClick = onToggleFavorite,
            )
            SheetActionRow(
                glyph = StillGlyph.EDIT,
                label = "Rename label",
                onClick = onRename,
            )
            HorizontalDivider(thickness = 1.dp, color = colors.hairline)
            if (showNotificationMute) {
                SheetActionRow(
                    glyph = StillGlyph.BELL_OFF,
                    label = if (isNotificationsMuted) "Unmute notifications" else "Mute notifications",
                    accent = isNotificationsMuted,
                    onClick = onToggleMuteNotifications,
                )
            }
            SheetActionRow(
                glyph = StillGlyph.SHIELD,
                label = if (isFocusBlocked) "Allow during Focus mode" else "Mute during Focus mode",
                accent = isFocusBlocked,
                onClick = onToggleFocusBlock,
            )
            SheetActionRow(
                glyph = StillGlyph.FOCUS,
                label = if (isMindfulPaused) "Remove mindful pause" else "Add mindful pause",
                accent = isMindfulPaused,
                onClick = onToggleMindfulPause,
            )
            SheetActionRow(
                glyph = StillGlyph.EYE_OFF,
                label = if (isHidden) "Restore in drawer" else "Hide app",
                accent = isHidden,
                onClick = onToggleHide,
            )
            SheetActionRow(
                glyph = StillGlyph.CHECK,
                label = "Select multiple",
                onClick = onSelectMultiple,
            )
            HorizontalDivider(thickness = 1.dp, color = colors.hairline)
            SheetActionRow(
                glyph = StillGlyph.INFO,
                label = "App info",
                onClick = onAppInfo,
            )
            SheetActionRow(
                glyph = StillGlyph.TRASH,
                label = "Uninstall",
                onClick = onUninstall,
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun SheetActionRow(
    glyph: StillGlyph,
    label: String,
    accent: Boolean = false,
    onClick: () -> Unit,
) {
    val colors = StillTheme.colors
    val typography = StillTheme.typography

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp)
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StillIcon(
            glyph = glyph,
            contentDescription = null,
            size = 19.dp,
            tint = if (accent) colors.accent else colors.inkMuted,
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = label,
            style = typography.settingTitle,
            color = if (accent) colors.accent else colors.ink,
        )
    }
}

@Composable
fun RenameAppDialog(
    entry: AppEntry,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = StillTheme.colors
    val typography = StillTheme.typography
    val focusRequester = remember { FocusRequester() }
    var fieldValue by remember(entry.componentKey) {
        val initial = entry.displayLabel
        mutableStateOf(TextFieldValue(text = initial, selection = TextRange(initial.length)))
    }

    LaunchedEffect(entry.componentKey) {
        focusRequester.requestFocus()
    }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(colors.surface)
                .border(1.dp, colors.hairline, RoundedCornerShape(12.dp))
                .padding(22.dp),
        ) {
            Text(
                text = "RENAME APP",
                style = typography.sectionLabel,
                color = colors.accent,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Original: ${entry.rawLabel}",
                style = typography.caption,
                color = colors.inkMuted,
            )
            Spacer(modifier = Modifier.height(14.dp))

            BasicTextField(
                value = fieldValue,
                onValueChange = { fieldValue = it },
                singleLine = true,
                textStyle = typography.appLabel.copy(color = colors.ink),
                cursorBrush = SolidColor(colors.accent),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { onSave(fieldValue.text) }),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester)
                    .padding(vertical = 8.dp),
                decorationBox = { inner ->
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Box(modifier = Modifier.padding(bottom = 8.dp)) {
                            if (fieldValue.text.isEmpty()) {
                                Text(
                                    text = entry.rawLabel,
                                    style = typography.appLabel,
                                    color = colors.inkMuted,
                                )
                            }
                            inner()
                        }
                        HorizontalDivider(thickness = 1.dp, color = colors.accent.copy(alpha = 0.7f))
                    }
                },
            )

            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (entry.customLabel != null) {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable { onSave("") }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "RESET",
                            style = typography.sectionLabel,
                            color = colors.inkMuted,
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable(onClick = onDismiss)
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "CANCEL",
                        style = typography.sectionLabel,
                        color = colors.inkMuted,
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable { onSave(fieldValue.text) }
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "SAVE",
                        style = typography.sectionLabel,
                        color = colors.accent,
                    )
                }
            }
        }
    }
}

@Composable
fun MindfulPauseDialog(
    entry: AppEntry,
    pauseSeconds: Int,
    onProceed: () -> Unit,
    onCancel: () -> Unit,
) {
    val colors = StillTheme.colors
    val typography = StillTheme.typography
    val totalSeconds = pauseSeconds.coerceAtLeast(1)
    var remaining by remember(entry.componentKey, totalSeconds) {
        mutableIntStateOf(totalSeconds)
    }
    var started by remember(entry.componentKey, totalSeconds) { mutableStateOf(false) }

    val progress by animateFloatAsState(
        targetValue = if (started) 1f else 0f,
        animationSpec = tween(durationMillis = totalSeconds * 1_000, easing = LinearEasing),
        label = "mindful_pause_progress",
    )

    LaunchedEffect(entry.componentKey, totalSeconds) {
        started = true
        while (remaining > 0) {
            delay(1_000)
            remaining -= 1
        }
    }

    Dialog(onDismissRequest = onCancel) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(colors.surface)
                .border(1.dp, colors.hairline, RoundedCornerShape(12.dp))
                .padding(24.dp),
        ) {
            Text(
                text = "PAUSE",
                style = typography.sectionLabel,
                color = colors.accent,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Do you really need ${entry.displayLabel} right now?",
                style = typography.screenTitle,
                color = colors.ink,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = if (remaining > 0) "Take a breath. ${remaining}s left." else "Ready when you are.",
                style = typography.settingSubtitle,
                color = colors.inkMuted,
            )
            Spacer(modifier = Modifier.height(14.dp))

            // Smooth architectural hairline countdown rail
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(colors.hairline),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress)
                        .height(2.dp)
                        .background(colors.accent),
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 46.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(colors.accent)
                        .clickable(onClick = onCancel),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Stay still",
                        style = typography.settingSubtitle,
                        color = colors.onAccent,
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 46.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .border(1.dp, colors.hairline, RoundedCornerShape(8.dp))
                        .clickable(enabled = remaining == 0, onClick = onProceed),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (remaining > 0) "${remaining}s" else "Open app",
                        style = typography.settingSubtitle,
                        color = if (remaining == 0) colors.ink else colors.inkMuted,
                    )
                }
            }
        }
    }
}

@Composable
fun LockAccessibilityDialog(
    onOpenSettings: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = StillTheme.colors
    val typography = StillTheme.typography

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(colors.surface)
                .border(1.dp, colors.hairline, RoundedCornerShape(12.dp))
                .padding(24.dp),
        ) {
            Text(
                text = "DOUBLE-TAP TO LOCK",
                style = typography.sectionLabel,
                color = colors.accent,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Enable screen-lock service",
                style = typography.screenTitle,
                color = colors.ink,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Android requires a minimal accessibility toggle to lock the screen while keeping fingerprint unlock working. still. requests zero events and cannot read your screen.",
                style = typography.settingSubtitle,
                color = colors.inkMuted,
            )
            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 46.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .border(1.dp, colors.hairline, RoundedCornerShape(8.dp))
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Not now",
                        style = typography.settingSubtitle,
                        color = colors.inkMuted,
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 46.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(colors.accent)
                        .clickable(onClick = onOpenSettings),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Open settings",
                        style = typography.settingSubtitle,
                        color = colors.onAccent,
                    )
                }
            }
        }
    }
}

@Composable
fun BatchUninstallConfirmDialog(
    apps: List<AppEntry>,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = StillTheme.colors
    val typography = StillTheme.typography
    val count = apps.size
    val previewNames = remember(apps) {
        val names = apps.take(4).map { it.displayLabel }
        if (apps.size > 4) "${names.joinToString(", ")} +${apps.size - 4} more"
        else names.joinToString(", ")
    }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(colors.surface)
                .border(1.dp, colors.hairline, RoundedCornerShape(12.dp))
                .padding(24.dp),
        ) {
            Text(
                text = "UNINSTALL APPS",
                style = typography.sectionLabel,
                color = colors.accent,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = if (count == 1) "Uninstall ${apps.first().displayLabel}?" else "Uninstall $count apps?",
                style = typography.screenTitle,
                color = colors.ink,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = if (count == 1) {
                    "Android will show its confirmation dialog."
                } else {
                    "$previewNames\n\nAndroid requires confirming each app one by one. still. will open them in sequence."
                },
                style = typography.settingSubtitle,
                color = colors.inkMuted,
            )
            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 46.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .border(1.dp, colors.hairline, RoundedCornerShape(8.dp))
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Cancel",
                        style = typography.settingSubtitle,
                        color = colors.inkMuted,
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 46.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(colors.accent)
                        .clickable(onClick = onConfirm),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Uninstall",
                        style = typography.settingSubtitle,
                        color = colors.onAccent,
                    )
                }
            }
        }
    }
}
