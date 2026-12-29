package com.still.launcher.ui.search

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.still.launcher.data.AppEntry
import com.still.launcher.data.LauncherSettings
import com.still.launcher.domain.AppSearchMatcher
import com.still.launcher.domain.QuickSearchUtility
import com.still.launcher.domain.SearchUtilityResolver
import com.still.launcher.domain.StillGlyph
import com.still.launcher.ui.components.SearchQuietGeometryAccent
import com.still.launcher.ui.components.StillAppRow
import com.still.launcher.ui.components.StillIcon
import com.still.launcher.ui.theme.StillTheme
import kotlinx.coroutines.delay

@Composable
fun SearchScreen(
    settings: LauncherSettings,
    apps: List<AppEntry>,
    unreadPackages: Set<String>,
    hasBottomNotice: Boolean = false,
    loadSystemIcon: suspend (String) -> ImageBitmap?,
    onUtilityClick: (QuickSearchUtility) -> Unit,
    onAppClick: (AppEntry) -> Unit,
    onAppLongClick: (AppEntry) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = StillTheme.colors
    val typography = StillTheme.typography
    val focusRequester = remember { FocusRequester() }

    // Feed edits straight back to the IME. A round trip through the launcher
    // state flow can drop characters and submit the previous calculation.
    var query by rememberSaveable { mutableStateOf("") }
    var lastAutoLaunchedQuery by remember { mutableStateOf<String?>(null) }
    val utilities by remember { derivedStateOf { SearchUtilityResolver.resolve(query) } }
    val results by remember(apps, settings) {
        derivedStateOf {
            AppSearchMatcher.filterAndRank(
                apps = apps,
                query = query,
                hiddenKeys = settings.effectiveHiddenKeys,
                launchCounts = settings.launchCounts,
            )
        }
    }

    fun onQueryChange(text: String) {
        query = text
        if (text.trim().isEmpty()) {
            lastAutoLaunchedQuery = null
        }
    }

    LaunchedEffect(query, results, utilities, settings.autoLaunchSingleMatch) {
        if (!settings.autoLaunchSingleMatch) return@LaunchedEffect
        val trimmed = query.trim()
        if (trimmed.isEmpty() || trimmed == lastAutoLaunchedQuery) return@LaunchedEffect
        val target = AppSearchMatcher.resolveAutoLaunchTarget(
            query = trimmed,
            results = results,
            utilities = utilities,
        ) ?: return@LaunchedEffect
        // Brief settle prevents premature launches on 2-letter prefixes or while typing math (e.g. "sqrt(").
        val settleMs = if (trimmed.length <= 2) 220L else 120L
        delay(settleMs)
        lastAutoLaunchedQuery = trimmed
        onAppClick(target)
    }

    fun onSubmitSearch() {
        val direct = utilities.firstOrNull { it !is QuickSearchUtility.SettingsShortcut }
        val app = results.firstOrNull()
        when {
            direct != null -> onUtilityClick(direct)
            app != null -> onAppClick(app)
            utilities.isNotEmpty() -> onUtilityClick(utilities.first())
        }
    }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .then(
                if (hasBottomNotice) Modifier
                else Modifier.navigationBarsPadding().imePadding(),
            ),
    ) {
        if (settings.showGeometryBackdrop) {
            SearchQuietGeometryAccent()
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 22.dp, vertical = 16.dp),
        ) {
            // Rounded Graphite Search Bar with "/" prefix
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.surface)
                    .border(1.dp, colors.hairline, RoundedCornerShape(12.dp))
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "/",
                    style = typography.screenTitle,
                    color = colors.inkMuted,
                )
                Spacer(modifier = Modifier.width(12.dp))

                BasicTextField(
                    value = query,
                    onValueChange = ::onQueryChange,
                    singleLine = true,
                    textStyle = typography.appLabel.copy(color = colors.ink),
                    cursorBrush = SolidColor(colors.accent),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onSubmitSearch() }),
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(focusRequester),
                )

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clickable(
                            role = Role.Button,
                            onClick = {
                                if (query.isNotEmpty()) {
                                    onQueryChange("")
                                } else {
                                    onBack()
                                }
                            },
                        ),
                    contentAlignment = Alignment.CenterEnd,
                ) {
                    StillIcon(
                        glyph = StillGlyph.CLOSE,
                        contentDescription = if (query.isNotEmpty()) "Clear search" else "Close search",
                        size = 18.dp,
                        tint = colors.inkMuted,
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (results.isEmpty() && utilities.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 28.dp),
                ) {
                    Text(
                        text = if (query.isBlank()) {
                            "Type an app name, math expression, or number."
                        } else {
                            "No matches for \"$query\"."
                        },
                        style = typography.settingSubtitle,
                        color = colors.inkMuted,
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 4.dp),
                ) {
                    if (utilities.isNotEmpty()) {
                        items(
                            items = utilities,
                            key = { "util_${it.hashCode()}" },
                        ) { utility ->
                            QuickUtilityRow(
                                utility = utility,
                                onClick = { onUtilityClick(utility) },
                            )
                            HorizontalDivider(
                                thickness = 1.dp,
                                color = colors.hairline,
                                modifier = Modifier.padding(horizontal = 4.dp),
                            )
                        }
                        if (results.isNotEmpty()) {
                            item(key = "util_spacer") {
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                        }
                    }

                    items(
                        items = results,
                        key = { it.componentKey },
                    ) { app ->
                        StillAppRow(
                            entry = app,
                            iconStyle = settings.iconStyle,
                            showIcon = settings.showDrawerIcons,
                            loadSystemIcon = loadSystemIcon,
                            onClick = { onAppClick(app) },
                            onLongClick = { onAppLongClick(app) },
                            trailingArrow = true,
                            horizontalPadding = 4.dp,
                            hasNotificationDot = settings.showNotificationDots &&
                                app.packageName in unreadPackages,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickUtilityRow(
    utility: QuickSearchUtility,
    onClick: () -> Unit,
) {
    val colors = StillTheme.colors
    val typography = StillTheme.typography

    val (glyph, primaryText, secondaryText, actionLabel) = when (utility) {
        is QuickSearchUtility.Calculation -> Quadruple(
            StillGlyph.CALCULATOR,
            "= ${utility.result}",
            utility.expression,
            "COPY",
        )
        is QuickSearchUtility.DialNumber -> Quadruple(
            StillGlyph.PHONE,
            utility.displayNumber,
            "Open dialer",
            "DIAL",
        )
        is QuickSearchUtility.SettingsShortcut -> Quadruple(
            StillGlyph.SETTINGS,
            utility.title,
            utility.subtitle,
            "OPEN",
        )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StillIcon(
            glyph = glyph,
            contentDescription = null,
            size = 19.dp,
            tint = colors.accent,
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = primaryText,
                style = typography.appLabel,
                color = colors.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = secondaryText,
                style = typography.caption,
                color = colors.inkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = actionLabel,
            style = typography.sectionLabel,
            color = colors.accent,
        )
    }
}

private data class Quadruple<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D,
)
