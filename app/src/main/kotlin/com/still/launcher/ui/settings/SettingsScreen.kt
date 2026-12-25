package com.still.launcher.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.still.launcher.domain.StillGlyph
import com.still.launcher.ui.SettingsPage
import com.still.launcher.ui.components.SteppedHeaderDivider
import com.still.launcher.ui.components.StillIcon
import com.still.launcher.ui.theme.StillTheme

@Composable
fun SettingsRootScreen(
    onBack: () -> Unit,
    onSelectPage: (SettingsPage) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = StillTheme.colors
    val typography = StillTheme.typography

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        SettingsTopBar(
            title = "still. Settings",
            highlightBrandPeriod = true,
            withSageBevel = true,
            onBack = onBack,
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
        ) {
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = "LAUNCHER",
                style = typography.sectionLabel,
                color = colors.inkMuted,
                modifier = Modifier.semantics { heading() },
            )
            Spacer(modifier = Modifier.height(8.dp))

            SettingsNavRow(
                glyph = StillGlyph.APPEARANCE,
                title = "Appearance",
                subtitle = "Theme, graphics, typography",
                onClick = { onSelectPage(SettingsPage.APPEARANCE) },
            )
            HorizontalDivider(thickness = 1.dp, color = colors.hairline)
            SettingsNavRow(
                glyph = StillGlyph.HOME,
                title = "Home",
                subtitle = "Layout, favorites",
                onClick = { onSelectPage(SettingsPage.HOME) },
            )
            HorizontalDivider(thickness = 1.dp, color = colors.hairline)
            SettingsNavRow(
                glyph = StillGlyph.DRAWER_GRID,
                title = "App Drawer",
                subtitle = "List, index, search",
                onClick = { onSelectPage(SettingsPage.DRAWER) },
            )
            HorizontalDivider(thickness = 1.dp, color = colors.hairline)
            SettingsNavRow(
                glyph = StillGlyph.GESTURES,
                title = "Gestures",
                subtitle = "Swipe actions and shortcuts",
                onClick = { onSelectPage(SettingsPage.GESTURES) },
            )
            HorizontalDivider(thickness = 1.dp, color = colors.hairline)
            SettingsNavRow(
                glyph = StillGlyph.FOCUS,
                title = "Focus",
                subtitle = "Hide apps, focus mode",
                onClick = { onSelectPage(SettingsPage.FOCUS) },
            )

            Spacer(modifier = Modifier.height(28.dp))
            Text(
                text = "SYSTEM",
                style = typography.sectionLabel,
                color = colors.inkMuted,
                modifier = Modifier.semantics { heading() },
            )
            Spacer(modifier = Modifier.height(8.dp))

            SettingsNavRow(
                glyph = StillGlyph.CLOUD_BACKUP,
                title = "Backup & Restore",
                subtitle = null,
                onClick = { onSelectPage(SettingsPage.BACKUP) },
            )
            HorizontalDivider(thickness = 1.dp, color = colors.hairline)
            SettingsNavRow(
                glyph = StillGlyph.INFO,
                title = "About",
                subtitle = "still. v1.0.0",
                onClick = { onSelectPage(SettingsPage.ABOUT) },
            )
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
internal fun SettingsTopBar(
    title: String,
    onBack: () -> Unit,
    highlightBrandPeriod: Boolean = false,
    withSageBevel: Boolean = false,
) {
    val colors = StillTheme.colors
    val typography = StillTheme.typography

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 24.dp, top = 12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clickable(role = Role.Button, onClick = onBack),
                contentAlignment = Alignment.Center,
            ) {
                StillIcon(
                    glyph = StillGlyph.BACK,
                    contentDescription = "Back",
                    size = 20.dp,
                    tint = colors.ink,
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            if (highlightBrandPeriod && title.startsWith("still.")) {
                Text(
                    text = buildAnnotatedString {
                        append("still")
                        withStyle(SpanStyle(color = colors.accent)) {
                            append(".")
                        }
                        append(title.removePrefix("still."))
                    },
                    style = typography.screenTitle,
                    color = colors.ink,
                )
            } else {
                Text(
                    text = title,
                    style = typography.screenTitle,
                    color = colors.ink,
                )
            }
        }
        SteppedHeaderDivider(
            withSageBevel = withSageBevel,
            modifier = Modifier.padding(start = 8.dp),
        )
    }
}

@Composable
private fun SettingsNavRow(
    glyph: StillGlyph,
    title: String,
    subtitle: String?,
    onClick: () -> Unit,
) {
    val colors = StillTheme.colors
    val typography = StillTheme.typography

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StillIcon(
            glyph = glyph,
            contentDescription = null,
            size = 20.dp,
            tint = colors.ink,
        )
        Spacer(modifier = Modifier.width(18.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = typography.settingTitle,
                color = colors.ink,
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = typography.settingSubtitle,
                    color = colors.inkMuted,
                )
            }
        }
        StillIcon(
            glyph = StillGlyph.CHEVRON_RIGHT,
            contentDescription = null,
            size = 16.dp,
            tint = colors.inkMuted,
        )
    }
}
