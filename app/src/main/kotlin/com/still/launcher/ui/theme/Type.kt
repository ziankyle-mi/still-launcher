package com.still.launcher.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.still.launcher.R
import com.still.launcher.data.FontScalePreset

@OptIn(ExperimentalTextApi::class)
val StillInterFamily = FontFamily(
    Font(
        resId = R.font.inter_variable,
        weight = FontWeight.ExtraLight,
        style = FontStyle.Normal,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(200),
            FontVariation.Setting("opsz", 32f),
        ),
    ),
    Font(
        resId = R.font.inter_variable,
        weight = FontWeight.Normal,
        style = FontStyle.Normal,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(400),
            FontVariation.Setting("opsz", 16f),
        ),
    ),
    Font(
        resId = R.font.inter_variable,
        weight = FontWeight.Medium,
        style = FontStyle.Normal,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(500),
            FontVariation.Setting("opsz", 16f),
        ),
    ),
)

@OptIn(ExperimentalTextApi::class)
val StillMonoFamily = FontFamily(
    Font(
        resId = R.font.jetbrains_mono_variable,
        weight = FontWeight.Normal,
        style = FontStyle.Normal,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(400),
        ),
    ),
    Font(
        resId = R.font.jetbrains_mono_variable,
        weight = FontWeight.Medium,
        style = FontStyle.Normal,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(500),
        ),
    ),
)

@Immutable
data class StillTypography(
    val clockDigit: TextStyle,
    val dateLabel: TextStyle,
    val screenTitle: TextStyle,
    val appLabel: TextStyle,
    val settingTitle: TextStyle,
    val settingSubtitle: TextStyle,
    val sectionLabel: TextStyle,
    val indexLetter: TextStyle,
    val caption: TextStyle,
)

fun resolveStillTypography(scalePreset: FontScalePreset): StillTypography {
    val factor = when (scalePreset) {
        FontScalePreset.COMPACT -> 0.92f
        FontScalePreset.DEFAULT -> 1.0f
        FontScalePreset.LARGE -> 1.1f
    }
    return StillTypography(
        clockDigit = TextStyle(
            fontFamily = StillInterFamily,
            fontWeight = FontWeight.ExtraLight,
            fontSize = (74f * factor).sp,
            lineHeight = (66f * factor).sp,
            letterSpacing = (-2.4f * factor).sp,
            fontFeatureSettings = "tnum",
        ),
        dateLabel = TextStyle(
            fontFamily = StillMonoFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (13f * factor).sp,
            lineHeight = (19f * factor).sp,
            letterSpacing = 1.6.sp,
            fontFeatureSettings = "tnum",
        ),
        screenTitle = TextStyle(
            fontFamily = StillInterFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (22f * factor).sp,
            lineHeight = (28f * factor).sp,
            letterSpacing = (-0.4f).sp,
        ),
        appLabel = TextStyle(
            fontFamily = StillInterFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (16f * factor).sp,
            lineHeight = (22f * factor).sp,
            letterSpacing = 0.sp,
        ),
        settingTitle = TextStyle(
            fontFamily = StillInterFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (16f * factor).sp,
            lineHeight = (21f * factor).sp,
            letterSpacing = 0.sp,
        ),
        settingSubtitle = TextStyle(
            fontFamily = StillInterFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (12.5f * factor).sp,
            lineHeight = (17f * factor).sp,
            letterSpacing = 0.1.sp,
        ),
        sectionLabel = TextStyle(
            fontFamily = StillMonoFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (11.5f * factor).sp,
            lineHeight = (16f * factor).sp,
            letterSpacing = 1.8.sp,
        ),
        indexLetter = TextStyle(
            fontFamily = StillMonoFamily,
            fontWeight = FontWeight.Medium,
            fontSize = (11f * factor).sp,
            lineHeight = (14f * factor).sp,
            letterSpacing = 0.sp,
            fontFeatureSettings = "tnum",
        ),
        caption = TextStyle(
            fontFamily = StillInterFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (12f * factor).sp,
            lineHeight = (17f * factor).sp,
            letterSpacing = 0.1.sp,
        ),
    )
}
