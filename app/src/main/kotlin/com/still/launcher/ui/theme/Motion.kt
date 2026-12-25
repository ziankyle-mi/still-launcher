package com.still.launcher.ui.theme

import android.content.Context
import android.provider.Settings
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.runtime.Immutable
import com.still.launcher.data.GraphicsQuality

/**
 * Zian Kyle signature exponential ease-out curve: fast initial response,
 * decisive damped settle, zero cartoon overshoot.
 */
val StillEaseOut: Easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

@Immutable
data class StillMotion(
    val quality: GraphicsQuality,
    val microMs: Int,
    val transitionMs: Int,
    val enableShaders: Boolean,
    val enableAmbientSheen: Boolean,
    val enableParallax: Boolean,
    val enableStagger: Boolean,
    val enablePressScale: Boolean,
    val enableScrubLoupe: Boolean,
    val enableDirectionalScale: Boolean,
)

fun resolveStillMotion(
    quality: GraphicsQuality,
    reducedMotion: Boolean = false,
): StillMotion {
    if (reducedMotion) {
        return StillMotion(
            quality = GraphicsQuality.PERFORMANCE,
            microMs = 0,
            transitionMs = 0,
            enableShaders = quality != GraphicsQuality.PERFORMANCE,
            enableAmbientSheen = false,
            enableParallax = false,
            enableStagger = false,
            enablePressScale = false,
            enableScrubLoupe = true,
            enableDirectionalScale = false,
        )
    }

    return when (quality) {
        GraphicsQuality.PERFORMANCE -> StillMotion(
            quality = quality,
            microMs = 60,
            transitionMs = 70,
            enableShaders = false,
            enableAmbientSheen = false,
            enableParallax = false,
            enableStagger = false,
            enablePressScale = false,
            enableScrubLoupe = true,
            enableDirectionalScale = false,
        )

        GraphicsQuality.DEFAULT -> StillMotion(
            quality = quality,
            microMs = 125,
            transitionMs = 190,
            enableShaders = true,
            enableAmbientSheen = false,
            enableParallax = true,
            enableStagger = false,
            enablePressScale = true,
            enableScrubLoupe = true,
            enableDirectionalScale = false,
        )

        GraphicsQuality.BEST -> StillMotion(
            quality = quality,
            microMs = 145,
            transitionMs = 230,
            enableShaders = true,
            enableAmbientSheen = true,
            enableParallax = true,
            enableStagger = true,
            enablePressScale = true,
            enableScrubLoupe = true,
            enableDirectionalScale = true,
        )
    }
}

fun isSystemReducedMotion(context: Context): Boolean = runCatching {
    Settings.Global.getFloat(
        context.contentResolver,
        Settings.Global.ANIMATOR_DURATION_SCALE,
        1f,
    ) == 0f
}.getOrDefault(false)
