package com.still.launcher.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.still.launcher.data.AccentPreset
import com.still.launcher.data.ThemePolarity

// Exact still. mockup palette
val Obsidian = Color(0xFF050505)
val Graphite = Color(0xFF191919)
val GraphiteElevated = Color(0xFF222222)
val Chalk = Color(0xFFE6E5E0)
val Ash = Color(0xFF818181)
val Sage = Color(0xFF9BC5A3)

// Warm archival paper polarity (ziankyle-design)
val WarmPaper = Color(0xFFF7F6F2)
val WarmPaperSurface = Color(0xFFECEAE2)
val WarmPaperPressed = Color(0xFFE3E0D6)
val CharcoalInk = Color(0xFF161614)
val WarmMutedInk = Color(0xFF6B6961)
val DeepSage = Color(0xFF476F52)

@Immutable
data class StillColors(
    val background: Color,
    val surface: Color,
    val surfacePressed: Color,
    val ink: Color,
    val inkMuted: Color,
    val hairline: Color,
    val accent: Color,
    val onAccent: Color,
    val isDark: Boolean,
)

fun resolveStillColors(
    polarity: ThemePolarity,
    accentPreset: AccentPreset,
): StillColors {
    val isDark = polarity == ThemePolarity.OBSIDIAN
    val accent = when (accentPreset) {
        AccentPreset.SAGE -> if (isDark) Sage else DeepSage
        AccentPreset.CHALK -> if (isDark) Chalk else CharcoalInk
        AccentPreset.STONE -> if (isDark) Color(0xFFC8B99D) else Color(0xFF726247)
        AccentPreset.SLATE -> if (isDark) Color(0xFF8EAAB8) else Color(0xFF3A5766)
    }
    return if (isDark) {
        StillColors(
            background = Obsidian,
            surface = Graphite,
            surfacePressed = GraphiteElevated,
            ink = Chalk,
            inkMuted = Ash,
            hairline = Ash.copy(alpha = 0.28f),
            accent = accent,
            onAccent = Obsidian,
            isDark = true,
        )
    } else {
        StillColors(
            background = WarmPaper,
            surface = WarmPaperSurface,
            surfacePressed = WarmPaperPressed,
            ink = CharcoalInk,
            inkMuted = WarmMutedInk,
            hairline = CharcoalInk.copy(alpha = 0.16f),
            accent = accent,
            onAccent = WarmPaper,
            isDark = false,
        )
    }
}
