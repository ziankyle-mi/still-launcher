package com.still.launcher.ui.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.still.launcher.data.AccentPreset
import com.still.launcher.data.AppEntry
import com.still.launcher.data.GraphicsQuality
import com.still.launcher.data.LauncherSettings
import com.still.launcher.data.ThemePolarity
import com.still.launcher.domain.StillGlyph
import com.still.launcher.ui.LauncherUiState
import com.still.launcher.ui.components.HomeQuietGeometryBackdrop
import com.still.launcher.ui.components.StillIcon
import com.still.launcher.ui.theme.StillEaseOut
import com.still.launcher.ui.theme.StillTheme

private const val TOTAL_STEPS = 4

@Composable
fun OnboardingScreen(
    uiState: LauncherUiState,
    onOpenDefaultHome: () -> Unit,
    onToggleFavorite: (AppEntry) -> Unit,
    onSelectPolarity: (ThemePolarity) -> Unit,
    onSelectAccent: (AccentPreset) -> Unit,
    onSelectGraphicsQuality: (GraphicsQuality) -> Unit,
    onBack: () -> Unit,
    onNext: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = StillTheme.colors
    val typography = StillTheme.typography
    val motion = StillTheme.motion
    val settings = uiState.settings
    val step = uiState.onboardingStep.coerceIn(0, TOTAL_STEPS - 1)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background),
    ) {
        if (settings.showGeometryBackdrop) {
            HomeQuietGeometryBackdrop(
                intensity = 0.45f,
                modifier = Modifier.fillMaxSize(),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            // Top bar: tabular step index + quiet Skip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, end = 16.dp, top = 12.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "0${step + 1} / 0$TOTAL_STEPS",
                    style = typography.sectionLabel,
                    color = colors.inkMuted,
                )
                Spacer(modifier = Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable(role = Role.Button, onClick = onSkip)
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Skip",
                        style = typography.settingSubtitle,
                        color = colors.inkMuted,
                    )
                }
            }

            // Crisp 4-segment hairline progress rule
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                repeat(TOTAL_STEPS) { index ->
                    val segColor by animateColorAsState(
                        targetValue = if (index <= step) colors.accent else colors.hairline,
                        animationSpec = tween(motion.microMs, easing = StillEaseOut),
                        label = "onboarding_progress_$index",
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(1.5.dp)
                            .background(segColor),
                    )
                }
            }

            // Step content with damped StillEaseOut directional transitions
            AnimatedContent(
                targetState = step,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                transitionSpec = {
                    val dur = motion.transitionMs
                    val forward = targetState >= initialState
                    if (dur <= 70) {
                        fadeIn(tween(dur, easing = StillEaseOut)) togetherWith
                            fadeOut(tween((dur - 20).coerceAtLeast(0), easing = StillEaseOut))
                    } else {
                        (fadeIn(tween(dur, easing = StillEaseOut)) +
                            slideInHorizontally(tween(dur, easing = StillEaseOut)) { full ->
                                if (forward) full / 18 else -full / 18
                            })
                            .togetherWith(
                                fadeOut(tween((dur - 40).coerceAtLeast(40), easing = StillEaseOut)) +
                                    slideOutHorizontally(tween(dur, easing = StillEaseOut)) { full ->
                                        if (forward) -full / 24 else full / 24
                                    },
                            )
                    }
                },
                label = "onboarding_step_transition",
            ) { activeStep ->
                when (activeStep) {
                    0 -> WelcomeDefaultHomeStep(
                        isDefaultHome = uiState.isDefaultHome,
                        onOpenDefaultHome = onOpenDefaultHome,
                    )

                    1 -> FavoritesStep(
                        allApps = uiState.allApps,
                        favoriteKeys = settings.favoriteKeys,
                        hiddenKeys = settings.hiddenAppKeys,
                        onToggleFavorite = onToggleFavorite,
                    )

                    2 -> AppearanceGraphicsStep(
                        settings = settings,
                        onSelectPolarity = onSelectPolarity,
                        onSelectAccent = onSelectAccent,
                        onSelectGraphicsQuality = onSelectGraphicsQuality,
                    )

                    else -> GesturesFocusStep(settings = settings)
                }
            }

            // Bottom navigation bar
            HorizontalDivider(thickness = 1.dp, color = colors.hairline)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (step > 0) {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable(role = Role.Button, onClick = onBack)
                            .padding(end = 12.dp, top = 8.dp, bottom = 8.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        Text(
                            text = "Back",
                            style = typography.settingSubtitle,
                            color = colors.inkMuted,
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }

                Spacer(modifier = Modifier.weight(1f))

                val isLast = step == TOTAL_STEPS - 1
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable(role = Role.Button, onClick = onNext)
                        .padding(start = 12.dp, top = 8.dp, bottom = 8.dp),
                    contentAlignment = Alignment.CenterEnd,
                ) {
                    Text(
                        text = if (isLast) "Enter still." else "Next  →",
                        style = typography.settingTitle.copy(fontWeight = FontWeight.Medium),
                        color = colors.accent,
                    )
                }
            }
        }
    }
}

@Composable
private fun WelcomeDefaultHomeStep(
    isDefaultHome: Boolean,
    onOpenDefaultHome: () -> Unit,
) {
    val colors = StillTheme.colors
    val typography = StillTheme.typography

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 28.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = buildAnnotatedString {
                append("still")
                withStyle(SpanStyle(color = colors.accent)) { append(".") }
            },
            style = typography.clockDigit.copy(fontSize = 56.sp, lineHeight = 60.sp),
            color = colors.ink,
            modifier = Modifier.semantics { heading() },
        )
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = "A quiet Android home screen. Pinned essentials, thin lines, zero ads, and no internet permission.",
            style = typography.settingTitle,
            color = colors.ink,
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "Everything stays on your device. No account, no analytics, no background feeds.",
            style = typography.settingSubtitle,
            color = colors.inkMuted,
        )

        Spacer(modifier = Modifier.height(34.dp))
        HorizontalDivider(thickness = 1.dp, color = colors.hairline)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 68.dp)
                .clickable(role = Role.Button, onClick = onOpenDefaultHome)
                .padding(vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Default home app",
                    style = typography.settingTitle,
                    color = colors.ink,
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = if (isDefaultHome) {
                        "still. is active as your default launcher."
                    } else {
                        "Set still. as Home so the Home gesture returns here."
                    },
                    style = typography.settingSubtitle,
                    color = colors.inkMuted,
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = if (isDefaultHome) "ACTIVE" else "SET DEFAULT",
                style = typography.sectionLabel.copy(fontWeight = FontWeight.Medium),
                color = colors.accent,
            )
        }
        HorizontalDivider(thickness = 1.dp, color = colors.hairline)
    }
}

@Composable
private fun FavoritesStep(
    allApps: List<AppEntry>,
    favoriteKeys: List<String>,
    hiddenKeys: Set<String>,
    onToggleFavorite: (AppEntry) -> Unit,
) {
    val colors = StillTheme.colors
    val typography = StillTheme.typography

    val visibleApps = remember(allApps, hiddenKeys, favoriteKeys) {
        val favSet = favoriteKeys.toSet()
        allApps
            .filterNot { it.componentKey in hiddenKeys }
            .sortedWith(
                compareByDescending<AppEntry> { it.componentKey in favSet }
                    .thenBy { it.displayLabel.lowercase() },
            )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 22.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom,
        ) {
            Text(
                text = "Pin your essentials",
                style = typography.screenTitle,
                color = colors.ink,
                modifier = Modifier
                    .weight(1f)
                    .semantics { heading() },
            )
            Text(
                text = "${favoriteKeys.size} / 8",
                style = typography.sectionLabel,
                color = colors.accent,
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Pick up to 8 apps for Home. Everything else stays one swipe up.",
            style = typography.settingSubtitle,
            color = colors.inkMuted,
        )
        Spacer(modifier = Modifier.height(16.dp))
        HorizontalDivider(thickness = 1.dp, color = colors.hairline)

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
            items(
                items = visibleApps,
                key = { it.componentKey },
            ) { app ->
                val isPinned = app.componentKey in favoriteKeys
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .clickable { onToggleFavorite(app) }
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = app.displayLabel,
                        style = typography.settingTitle,
                        color = if (isPinned) colors.ink else colors.inkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    if (isPinned) {
                        StillIcon(
                            glyph = StillGlyph.CHECK,
                            contentDescription = "Pinned",
                            size = 16.dp,
                            tint = colors.accent,
                        )
                    } else {
                        Text(
                            text = "pin",
                            style = typography.sectionLabel,
                            color = colors.inkMuted,
                        )
                    }
                }
                HorizontalDivider(thickness = 1.dp, color = colors.hairline)
            }
        }
    }
}

@Composable
private fun AppearanceGraphicsStep(
    settings: LauncherSettings,
    onSelectPolarity: (ThemePolarity) -> Unit,
    onSelectAccent: (AccentPreset) -> Unit,
    onSelectGraphicsQuality: (GraphicsQuality) -> Unit,
) {
    val colors = StillTheme.colors
    val typography = StillTheme.typography

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 22.dp),
    ) {
        Text(
            text = "Tune the surface",
            style = typography.screenTitle,
            color = colors.ink,
            modifier = Modifier.semantics { heading() },
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Changes preview live right here.",
            style = typography.settingSubtitle,
            color = colors.inkMuted,
        )

        Spacer(modifier = Modifier.height(18.dp))
        // Compact architectural live preview band (hairlines only, zero bordered card box)
        HorizontalDivider(thickness = 1.dp, color = colors.hairline)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "12:48",
                style = typography.clockDigit.copy(fontSize = 36.sp, lineHeight = 38.sp),
                color = colors.ink,
            )
            Spacer(modifier = Modifier.width(16.dp))
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(28.dp)
                    .background(colors.hairline),
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = "${settings.polarity.label.uppercase()}  ·  ${settings.accent.label.uppercase()}",
                    style = typography.sectionLabel,
                    color = colors.ink,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .width(18.dp)
                            .height(1.5.dp)
                            .background(colors.accent),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = settings.graphicsQuality.label,
                        style = typography.caption,
                        color = colors.inkMuted,
                    )
                }
            }
        }
        HorizontalDivider(thickness = 1.dp, color = colors.hairline)

        Spacer(modifier = Modifier.height(22.dp))
        OnboardingSectionLabel("SURFACE")
        OnboardingChoiceRow(
            options = ThemePolarity.entries,
            selected = settings.polarity,
            label = { it.label },
            onSelect = onSelectPolarity,
        )

        Spacer(modifier = Modifier.height(20.dp))
        OnboardingSectionLabel("ACCENT")
        OnboardingChoiceRow(
            options = AccentPreset.entries,
            selected = settings.accent,
            label = { it.label },
            onSelect = onSelectAccent,
        )

        Spacer(modifier = Modifier.height(20.dp))
        OnboardingSectionLabel("GRAPHICS & MOTION")
        OnboardingChoiceRow(
            options = GraphicsQuality.entries,
            selected = settings.graphicsQuality,
            label = { it.label },
            onSelect = onSelectGraphicsQuality,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = settings.graphicsQuality.summary,
            style = typography.caption,
            color = colors.inkMuted,
        )
    }
}

@Composable
private fun GesturesFocusStep(
    settings: LauncherSettings,
) {
    val colors = StillTheme.colors
    val typography = StillTheme.typography

    val rows = remember(settings.doubleTapAction) {
        listOf(
            "Swipe up" to "All Apps",
            "Swipe left" to "Search",
            "Swipe down" to "Notifications",
            "Hold Home" to "Customize Home & Settings",
            "Double tap" to "${settings.doubleTapAction.label} (or Focus mode)",
            "Hold any app" to "Hide · Mute in Focus · Mindful pause",
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 22.dp),
    ) {
        Text(
            text = "How it moves",
            style = typography.screenTitle,
            color = colors.ink,
            modifier = Modifier.semantics { heading() },
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Rebind any gesture, hide apps, or set Focus rules anytime in Settings.",
            style = typography.settingSubtitle,
            color = colors.inkMuted,
        )

        Spacer(modifier = Modifier.height(22.dp))
        HorizontalDivider(thickness = 1.dp, color = colors.hairline)
        rows.forEach { (gesture, result) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = gesture,
                    style = typography.settingTitle,
                    color = colors.ink,
                    modifier = Modifier.width(120.dp),
                )
                Text(
                    text = result,
                    style = typography.settingSubtitle,
                    color = colors.inkMuted,
                    modifier = Modifier.weight(1f),
                )
            }
            HorizontalDivider(thickness = 1.dp, color = colors.hairline)
        }
    }
}

@Composable
private fun OnboardingSectionLabel(text: String) {
    Text(
        text = text,
        style = StillTheme.typography.sectionLabel,
        color = StillTheme.colors.inkMuted,
        modifier = Modifier.semantics { heading() },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun <T> OnboardingChoiceRow(
    options: List<T>,
    selected: T,
    label: (T) -> String,
    onSelect: (T) -> Unit,
) {
    val colors = StillTheme.colors
    val typography = StillTheme.typography
    val accent = colors.accent

    Spacer(modifier = Modifier.height(4.dp))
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
