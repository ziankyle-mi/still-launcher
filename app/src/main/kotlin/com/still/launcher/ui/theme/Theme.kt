package com.still.launcher.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import com.still.launcher.data.AccentPreset
import com.still.launcher.data.FontScalePreset
import com.still.launcher.data.GraphicsQuality
import com.still.launcher.data.ThemePolarity

val LocalStillColors = staticCompositionLocalOf {
    resolveStillColors(ThemePolarity.OBSIDIAN, AccentPreset.SAGE)
}

val LocalStillTypography = staticCompositionLocalOf {
    resolveStillTypography(FontScalePreset.DEFAULT)
}

val LocalStillMotion = staticCompositionLocalOf {
    resolveStillMotion(GraphicsQuality.DEFAULT)
}

object StillTheme {
    val colors: StillColors
        @Composable
        @ReadOnlyComposable
        get() = LocalStillColors.current

    val typography: StillTypography
        @Composable
        @ReadOnlyComposable
        get() = LocalStillTypography.current

    val motion: StillMotion
        @Composable
        @ReadOnlyComposable
        get() = LocalStillMotion.current
}

@Composable
fun StillLauncherTheme(
    polarity: ThemePolarity = ThemePolarity.OBSIDIAN,
    accentPreset: AccentPreset = AccentPreset.SAGE,
    fontScale: FontScalePreset = FontScalePreset.DEFAULT,
    graphicsQuality: GraphicsQuality = GraphicsQuality.DEFAULT,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val reducedMotion = remember(context) { isSystemReducedMotion(context) }
    val colors = remember(polarity, accentPreset) { resolveStillColors(polarity, accentPreset) }
    val typography = remember(fontScale) { resolveStillTypography(fontScale) }
    val motion = remember(graphicsQuality, reducedMotion) {
        resolveStillMotion(graphicsQuality, reducedMotion)
    }

    val materialColors = remember(colors) {
        if (colors.isDark) {
            darkColorScheme(
                primary = colors.accent,
                onPrimary = colors.onAccent,
                background = colors.background,
                onBackground = colors.ink,
                surface = colors.surface,
                onSurface = colors.ink,
                surfaceVariant = colors.surfacePressed,
                onSurfaceVariant = colors.inkMuted,
                outline = colors.hairline,
                outlineVariant = colors.hairline,
            )
        } else {
            lightColorScheme(
                primary = colors.accent,
                onPrimary = colors.onAccent,
                background = colors.background,
                onBackground = colors.ink,
                surface = colors.surface,
                onSurface = colors.ink,
                surfaceVariant = colors.surfacePressed,
                onSurfaceVariant = colors.inkMuted,
                outline = colors.hairline,
                outlineVariant = colors.hairline,
            )
        }
    }

    val materialTypography = remember(typography) {
        Typography(
            bodyLarge = typography.appLabel,
            bodyMedium = typography.settingSubtitle,
            titleLarge = typography.screenTitle,
            titleMedium = typography.settingTitle,
            labelMedium = typography.sectionLabel,
            labelSmall = typography.caption,
        )
    }

    CompositionLocalProvider(
        LocalStillColors provides colors,
        LocalStillTypography provides typography,
        LocalStillMotion provides motion,
    ) {
        MaterialTheme(
            colorScheme = materialColors,
            typography = materialTypography,
            content = content,
        )
    }
}
