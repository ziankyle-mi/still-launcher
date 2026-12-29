package com.still.launcher.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.dp
import com.still.launcher.data.StillWallpaper
import com.still.launcher.ui.theme.StillTheme
import kotlin.math.pow

/**
 * Renders any of the 7 curated ziankyle-design procedural wallpapers (plus Pure Surface).
 * Zero bitmap bloat, crisp at every DPI, live-adapts to Obsidian/Warm Paper polarity,
 * Accent preset, and GraphicsQuality (Performance / Default / Best).
 */
@Composable
fun StillWallpaperBackdrop(
    preset: StillWallpaper,
    modifier: Modifier = Modifier,
    intensity: Float = 1f,
    parallaxY: Float = 0f,
    isPreview: Boolean = false,
) {
    when (preset) {
        StillWallpaper.NONE -> Unit
        StillWallpaper.QUIET_GEOMETRY -> HomeQuietGeometryBackdrop(
            modifier = modifier,
            intensity = intensity,
            parallaxY = if (isPreview) 0f else parallaxY,
        )
        StillWallpaper.DRAFTING_GRID -> DraftingGridWallpaper(
            modifier = modifier,
            intensity = intensity,
            parallaxY = if (isPreview) 0f else parallaxY,
            isPreview = isPreview,
        )
        StillWallpaper.MONOLITH -> MonolithWallpaper(
            modifier = modifier,
            intensity = intensity,
            parallaxY = if (isPreview) 0f else parallaxY,
            isPreview = isPreview,
        )
        StillWallpaper.HALFTONE_HORIZON -> HalftoneHorizonWallpaper(
            modifier = modifier,
            intensity = intensity,
            parallaxY = if (isPreview) 0f else parallaxY,
            isPreview = isPreview,
        )
        StillWallpaper.TOPOGRAPHY -> TopographyWallpaper(
            modifier = modifier,
            intensity = intensity,
            parallaxY = if (isPreview) 0f else parallaxY,
            isPreview = isPreview,
        )
        StillWallpaper.RULED_HORIZON -> RuledHorizonWallpaper(
            modifier = modifier,
            intensity = intensity,
            parallaxY = if (isPreview) 0f else parallaxY,
            isPreview = isPreview,
        )
        StillWallpaper.SOLSTICE_ECLIPSE -> SolsticeEclipseWallpaper(
            modifier = modifier,
            intensity = intensity,
            parallaxY = if (isPreview) 0f else parallaxY,
            isPreview = isPreview,
        )
    }
}

@Composable
private fun rememberAmbientSheen(enabled: Boolean): Float {
    if (!enabled) return 1f
    val infinite = rememberInfiniteTransition(label = "still_wallpaper_sheen")
    val anim by infinite.animateFloat(
        initialValue = 0.86f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6_400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "wallpaper_sheen_alpha",
    )
    return anim
}

/**
 * 02 · Drafting Grid — Swiss millimeter/module grid with corner crop marks
 * and an asymmetric architectural frame plate on the right margin.
 */
@Composable
private fun DraftingGridWallpaper(
    modifier: Modifier,
    intensity: Float,
    parallaxY: Float,
    isPreview: Boolean,
) {
    val colors = StillTheme.colors
    val motion = StillTheme.motion
    val sheen = rememberAmbientSheen(motion.enableAmbientSheen && !isPreview)
    val effectiveParallax = if (motion.enableParallax && !isPreview) parallaxY.coerceIn(-44f, 44f) else 0f
    val alphaScale = intensity.coerceIn(0.2f, 1f)
    val drawShaders = motion.enableShaders || isPreview

    val gridLine = colors.ink.copy(alpha = (if (colors.isDark) 0.11f else 0.09f) * alphaScale)
    val majorLine = colors.ink.copy(alpha = (if (colors.isDark) 0.26f else 0.18f) * alphaScale)
    val accentLine = colors.accent.copy(alpha = (if (colors.isDark) 0.58f else 0.42f) * alphaScale)
    val accentWash = colors.accent.copy(alpha = (if (colors.isDark) 0.18f else 0.12f) * alphaScale)

    Spacer(
        modifier = modifier
            .fillMaxSize()
            .drawWithCache {
                val w = size.width
                val h = size.height
                val cols = if (isPreview) 4 else 6
                val step = w / cols
                val strokePx = if (isPreview) 0.75.dp.toPx() else 0.85.dp.toPx()
                val boldPx = if (isPreview) 1.dp.toPx() else 1.2.dp.toPx()
                val cropLen = if (isPreview) 4.dp.toPx() else 8.dp.toPx()

                // Asymmetric Swiss golden-section rectangle anchored on the right third
                val plateLeft = w * 0.50f
                val plateTop = h * 0.28f
                val plateRight = w * 0.92f
                val plateBottom = h * 0.66f
                val plateBrush = Brush.linearGradient(
                    colors = listOf(accentWash, Color.Transparent),
                    start = Offset(plateLeft, plateBottom),
                    end = Offset(plateRight, plateTop),
                )

                onDrawBehind {
                    translate(top = effectiveParallax * 0.65f) {
                        // Subtle module grid
                        var x = step
                        while (x < w) {
                            drawLine(gridLine, Offset(x, 0f), Offset(x, h), strokeWidth = strokePx)
                            x += step
                        }
                        var y = step
                        while (y < h) {
                            drawLine(gridLine, Offset(0f, y), Offset(w, y), strokeWidth = strokePx)
                            y += step
                        }

                        // Sculpted matte accent plate
                        if (drawShaders) {
                            drawRect(
                                brush = plateBrush,
                                topLeft = Offset(plateLeft, plateTop),
                                size = Size(plateRight - plateLeft, plateBottom - plateTop),
                                alpha = sheen.coerceIn(0f, 1f),
                            )
                        }

                        // Frame hairlines + diagonal rule
                        drawRect(
                            color = majorLine,
                            topLeft = Offset(plateLeft, plateTop),
                            size = Size(plateRight - plateLeft, plateBottom - plateTop),
                            style = Stroke(width = strokePx),
                        )
                        drawLine(
                            color = majorLine,
                            start = Offset(plateLeft, plateBottom),
                            end = Offset(plateRight, plateTop),
                            strokeWidth = strokePx,
                        )
                        // Vertical architectural spine descending to bottom edge
                        drawLine(
                            color = majorLine,
                            start = Offset(plateLeft, plateBottom),
                            end = Offset(plateLeft, h),
                            strokeWidth = strokePx,
                        )

                        // Corner crop crosshairs (+)
                        val corners = listOf(
                            Offset(plateLeft, plateTop),
                            Offset(plateRight, plateTop),
                            Offset(plateLeft, plateBottom),
                            Offset(plateRight, plateBottom),
                        )
                        corners.forEachIndexed { idx, c ->
                            val tint = if (idx == 0 || idx == 3) accentLine else majorLine
                            drawLine(tint, Offset(c.x - cropLen, c.y), Offset(c.x + cropLen, c.y), strokeWidth = boldPx)
                            drawLine(tint, Offset(c.x, c.y - cropLen), Offset(c.x, c.y + cropLen), strokeWidth = boldPx)
                        }
                    }
                }
            },
    )
}

/**
 * 03 · Monolith — Brutalist architectural light-and-shadow diagonal slabs
 * with crisp edge highlights, keeping the left clock/app column open.
 */
@Composable
private fun MonolithWallpaper(
    modifier: Modifier,
    intensity: Float,
    parallaxY: Float,
    isPreview: Boolean,
) {
    val colors = StillTheme.colors
    val motion = StillTheme.motion
    val sheen = rememberAmbientSheen(motion.enableAmbientSheen && !isPreview)
    val effectiveParallax = if (motion.enableParallax && !isPreview) parallaxY.coerceIn(-44f, 44f) else 0f
    val alphaScale = intensity.coerceIn(0.2f, 1f)
    val drawShaders = motion.enableShaders || isPreview

    val slabPrimary = if (colors.isDark) {
        Color(0xFF1A1B1A).copy(alpha = 0.92f * alphaScale)
    } else {
        Color(0xFFE4E2DA).copy(alpha = 0.92f * alphaScale)
    }
    val slabSecondary = if (colors.isDark) {
        Color(0xFF121312).copy(alpha = 0.90f * alphaScale)
    } else {
        Color(0xFFECEAE2).copy(alpha = 0.90f * alphaScale)
    }
    val rimLight = colors.ink.copy(alpha = (if (colors.isDark) 0.36f else 0.24f) * alphaScale)
    val accentRim = colors.accent.copy(alpha = (if (colors.isDark) 0.52f else 0.34f) * alphaScale)
    val accentGlow = colors.accent.copy(alpha = (if (colors.isDark) 0.22f else 0.14f) * alphaScale)

    Spacer(
        modifier = modifier
            .fillMaxSize()
            .drawWithCache {
                val w = size.width
                val h = size.height
                val strokePx = if (isPreview) 0.8.dp.toPx() else 1.dp.toPx()

                // Rear towering diagonal monolith slab
                val rearSlab = Path().apply {
                    moveTo(w * 0.62f, h * 0.10f)
                    lineTo(w, h * 0.02f)
                    lineTo(w, h * 0.86f)
                    lineTo(w * 0.42f, h * 0.74f)
                    close()
                }
                val rearBrush = Brush.linearGradient(
                    colors = listOf(slabSecondary, Color.Transparent),
                    start = Offset(w * 0.62f, h * 0.10f),
                    end = Offset(w * 0.42f, h * 0.86f),
                )

                // Front sharp architectural wedge slab
                val frontSlab = Path().apply {
                    moveTo(w * 0.48f, h * 0.46f)
                    lineTo(w, h * 0.32f)
                    lineTo(w, h)
                    lineTo(w * 0.34f, h)
                    close()
                }
                val frontBrush = Brush.linearGradient(
                    colorStops = arrayOf(
                        0.0f to slabPrimary,
                        0.52f to slabSecondary,
                        1.0f to Color.Transparent,
                    ),
                    start = Offset(w * 0.48f, h * 0.46f),
                    end = Offset(w * 0.96f, h),
                )

                // Subtle oblique Sage architectural light shaft along the monolith bevel
                val lightShaft = Path().apply {
                    moveTo(w * 0.48f, h * 0.46f)
                    lineTo(w, h * 0.32f)
                    lineTo(w, h * 0.42f)
                    lineTo(w * 0.56f, h * 0.56f)
                    close()
                }
                val shaftBrush = Brush.linearGradient(
                    colors = listOf(accentGlow, Color.Transparent),
                    start = Offset(w * 0.48f, h * 0.46f),
                    end = Offset(w, h * 0.40f),
                )

                onDrawBehind {
                    translate(top = effectiveParallax * 0.85f) {
                        if (drawShaders) {
                            drawPath(rearSlab, brush = rearBrush)
                            drawPath(frontSlab, brush = frontBrush)
                            drawPath(lightShaft, brush = shaftBrush, alpha = sheen.coerceIn(0f, 1f))
                        }

                        // Crisp brutalist edge hairlines
                        drawLine(rimLight, Offset(w * 0.62f, h * 0.10f), Offset(w, h * 0.02f), strokeWidth = strokePx)
                        drawLine(rimLight, Offset(w * 0.62f, h * 0.10f), Offset(w * 0.42f, h * 0.74f), strokeWidth = strokePx)
                        drawLine(accentRim, Offset(w * 0.48f, h * 0.46f), Offset(w, h * 0.32f), strokeWidth = strokePx * 1.2f)
                        drawLine(rimLight, Offset(w * 0.48f, h * 0.46f), Offset(w * 0.34f, h), strokeWidth = strokePx)
                    }
                }
            },
    )
}

/**
 * 04 · Halftone Horizon — Print-studio graduated dot-matrix field dissolving cleanly
 * upward from the lower-right horizon into matte open negative space.
 */
@Composable
private fun HalftoneHorizonWallpaper(
    modifier: Modifier,
    intensity: Float,
    parallaxY: Float,
    isPreview: Boolean,
) {
    val colors = StillTheme.colors
    val motion = StillTheme.motion
    val sheen = rememberAmbientSheen(motion.enableAmbientSheen && !isPreview)
    val effectiveParallax = if (motion.enableParallax && !isPreview) parallaxY.coerceIn(-44f, 44f) else 0f
    val alphaScale = intensity.coerceIn(0.2f, 1f)

    val dotInk = colors.ink.copy(alpha = (if (colors.isDark) 0.34f else 0.24f) * alphaScale)
    val dotAccent = colors.accent.copy(alpha = (if (colors.isDark) 0.56f else 0.42f) * alphaScale)
    val horizonRule = colors.ink.copy(alpha = (if (colors.isDark) 0.22f else 0.16f) * alphaScale)

    Spacer(
        modifier = modifier
            .fillMaxSize()
            .drawWithCache {
                val w = size.width
                val h = size.height
                val cols = if (isPreview) 11 else 18
                val step = w / cols
                val startRow = ((h * 0.24f) / step).toInt()
                val endRow = (h / step).toInt() + 1
                val maxRadius = step * 0.32f
                val strokePx = if (isPreview) 0.75.dp.toPx() else 1.dp.toPx()

                // Precompute dot positions & graduated radii once in drawWithCache (zero GC per frame)
                val dots = ArrayList<Triple<Offset, Float, Boolean>>(cols * (endRow - startRow))
                for (row in startRow..endRow) {
                    val y = row * step
                    val yNorm = ((y - h * 0.24f) / (h * 0.76f)).coerceIn(0f, 1f)
                    for (col in 0..cols) {
                        val x = col * step + if (row % 2 == 1) step * 0.5f else 0f
                        val xNorm = (x / w).coerceIn(0f, 1f)
                        // Concentrate density cleanly toward bottom-right so clock & left app list stay crisp
                        val field = (yNorm.pow(1.45f) * (0.28f + 0.72f * xNorm.pow(1.15f))).coerceIn(0f, 1f)
                        if (field > 0.08f) {
                            val radius = maxRadius * field
                            val isAccentBand = yNorm in 0.42f..0.64f && xNorm > 0.55f
                            dots.add(Triple(Offset(x, y), radius, isAccentBand))
                        }
                    }
                }

                val horizonY = h * 0.58f

                onDrawBehind {
                    translate(top = effectiveParallax * 0.7f) {
                        drawLine(
                            color = horizonRule,
                            start = Offset(w * 0.52f, horizonY),
                            end = Offset(w, horizonY),
                            strokeWidth = strokePx,
                        )
                        for (i in dots.indices) {
                            val (pos, radius, isAccent) = dots[i]
                            drawCircle(
                                color = if (isAccent) dotAccent else dotInk,
                                radius = radius,
                                center = pos,
                                alpha = if (isAccent) sheen.coerceIn(0f, 1f) else 1f,
                            )
                        }
                    }
                }
            },
    )
}

/**
 * 05 · Topography — Calm concentric elevation contour hairlines sweeping off the
 * right margin with one disciplined Sage index contour.
 */
@Composable
private fun TopographyWallpaper(
    modifier: Modifier,
    intensity: Float,
    parallaxY: Float,
    isPreview: Boolean,
) {
    val colors = StillTheme.colors
    val motion = StillTheme.motion
    val sheen = rememberAmbientSheen(motion.enableAmbientSheen && !isPreview)
    val effectiveParallax = if (motion.enableParallax && !isPreview) parallaxY.coerceIn(-44f, 44f) else 0f
    val alphaScale = intensity.coerceIn(0.2f, 1f)
    val drawShaders = motion.enableShaders || isPreview

    val contourLine = colors.ink.copy(alpha = (if (colors.isDark) 0.24f else 0.16f) * alphaScale)
    val contourSoft = colors.ink.copy(alpha = (if (colors.isDark) 0.12f else 0.09f) * alphaScale)
    val accentContour = colors.accent.copy(alpha = (if (colors.isDark) 0.62f else 0.46f) * alphaScale)
    val coreWash = colors.accent.copy(alpha = (if (colors.isDark) 0.16f else 0.10f) * alphaScale)

    Spacer(
        modifier = modifier
            .fillMaxSize()
            .drawWithCache {
                val w = size.width
                val h = size.height
                val center = Offset(w * 1.06f, h * 0.58f)
                val strokePx = if (isPreview) 0.8.dp.toPx() else 1.dp.toPx()
                val ringCount = if (isPreview) 7 else 10
                val ringRects = (1..ringCount).map { idx ->
                    val frac = idx / ringCount.toFloat()
                    val rx = w * (0.16f + frac * 0.84f)
                    val ry = h * (0.10f + frac * 0.46f)
                    // Subtle organic offset per elevation ring
                    val shiftY = (idx - ringCount / 2f) * (h * 0.012f)
                    Rect(
                        left = center.x - rx,
                        top = center.y + shiftY - ry,
                        right = center.x + rx,
                        bottom = center.y + shiftY + ry,
                    )
                }

                val coreBrush = Brush.radialGradient(
                    colors = listOf(coreWash, Color.Transparent),
                    center = Offset(w * 0.92f, h * 0.56f),
                    radius = w * 0.68f,
                )

                val strokeThin = Stroke(width = strokePx)
                val strokeIndex = Stroke(width = strokePx * 1.45f)

                onDrawBehind {
                    translate(top = effectiveParallax * 0.75f) {
                        if (drawShaders) {
                            drawCircle(
                                brush = coreBrush,
                                radius = w * 0.68f,
                                center = Offset(w * 0.92f, h * 0.56f),
                                alpha = sheen.coerceIn(0f, 1f),
                            )
                        }

                        ringRects.forEachIndexed { idx, rect ->
                            val isIndexRing = idx == 3 || idx == 6
                            val color = when {
                                idx == 3 -> accentContour
                                isIndexRing -> contourLine
                                else -> contourSoft
                            }
                            drawOval(
                                color = color,
                                topLeft = rect.topLeft,
                                size = rect.size,
                                style = if (idx == 3) strokeIndex else strokeThin,
                            )
                        }

                        // Architectural datum reference line
                        drawLine(
                            color = accentContour.copy(alpha = accentContour.alpha * 0.65f),
                            start = Offset(w * 0.64f, h * 0.58f),
                            end = Offset(w, h * 0.58f),
                            strokeWidth = strokePx,
                        )
                    }
                }
            },
    )
}

/**
 * 06 · Horizon — Minimal twin hairline datum sitting at the lower golden third
 * with a whisper-soft atmospheric dusk wash and one right-edge meridian tick.
 */
@Composable
private fun RuledHorizonWallpaper(
    modifier: Modifier,
    intensity: Float,
    parallaxY: Float,
    isPreview: Boolean,
) {
    val colors = StillTheme.colors
    val motion = StillTheme.motion
    val sheen = rememberAmbientSheen(motion.enableAmbientSheen && !isPreview)
    val effectiveParallax = if (motion.enableParallax && !isPreview) parallaxY.coerceIn(-44f, 44f) else 0f
    val alphaScale = intensity.coerceIn(0.2f, 1f)
    val drawShaders = motion.enableShaders || isPreview

    val primaryLine = colors.ink.copy(alpha = (if (colors.isDark) 0.34f else 0.24f) * alphaScale)
    val secondaryLine = colors.ink.copy(alpha = (if (colors.isDark) 0.14f else 0.10f) * alphaScale)
    val accentLine = colors.accent.copy(alpha = (if (colors.isDark) 0.68f else 0.52f) * alphaScale)
    val duskWash = colors.accent.copy(alpha = (if (colors.isDark) 0.15f else 0.10f) * alphaScale)
    val groundTone = if (colors.isDark) {
        Color(0xFF141614).copy(alpha = 0.62f * alphaScale)
    } else {
        Color(0xFFE7E4DC).copy(alpha = 0.62f * alphaScale)
    }

    Spacer(
        modifier = modifier
            .fillMaxSize()
            .drawWithCache {
                val w = size.width
                val h = size.height
                val horizonY = h * 0.66f
                val echoOffset = if (isPreview) 5.dp.toPx() else 12.dp.toPx()
                val strokePx = if (isPreview) 0.8.dp.toPx() else 1.dp.toPx()
                val accentTickLen = if (isPreview) 14.dp.toPx() else 40.dp.toPx()
                val marginX = if (isPreview) w * 0.12f else w * 0.08f

                val skyBrush = Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to Color.Transparent,
                        0.68f to duskWash,
                        1.0f to Color.Transparent,
                    ),
                    startY = horizonY - h * 0.26f,
                    endY = horizonY,
                )
                val groundBrush = Brush.verticalGradient(
                    colors = listOf(groundTone, Color.Transparent),
                    startY = horizonY,
                    endY = h,
                )

                onDrawBehind {
                    translate(top = effectiveParallax * 0.55f) {
                        if (drawShaders) {
                            drawRect(
                                brush = skyBrush,
                                topLeft = Offset(0f, horizonY - h * 0.26f),
                                size = Size(w, h * 0.26f),
                                alpha = sheen.coerceIn(0f, 1f),
                            )
                            drawRect(
                                brush = groundBrush,
                                topLeft = Offset(0f, horizonY),
                                size = Size(w, h - horizonY),
                            )
                        }

                        // Twin architectural horizon lines
                        drawLine(
                            color = primaryLine,
                            start = Offset(marginX, horizonY),
                            end = Offset(w, horizonY),
                            strokeWidth = strokePx,
                        )
                        drawLine(
                            color = secondaryLine,
                            start = Offset(marginX, horizonY + echoOffset),
                            end = Offset(w, horizonY + echoOffset),
                            strokeWidth = strokePx * 0.85f,
                        )

                        // Single disciplined accent segment + vertical meridian tick on the right edge
                        val segStart = (w - marginX - accentTickLen * 2.4f).coerceAtLeast(marginX)
                        drawLine(
                            color = accentLine,
                            start = Offset(segStart, horizonY),
                            end = Offset(w - marginX, horizonY),
                            strokeWidth = strokePx * 1.5f,
                        )
                        drawLine(
                            color = accentLine,
                            start = Offset(w - marginX, horizonY - accentTickLen * 0.45f),
                            end = Offset(w - marginX, horizonY + echoOffset + accentTickLen * 0.45f),
                            strokeWidth = strokePx,
                        )
                    }
                }
            },
    )
}

/**
 * 07 · Solstice — Serene matte tonal disc balanced off the right margin,
 * eclipsed by a crisp hairline ring and one intersecting meridian rule.
 */
@Composable
private fun SolsticeEclipseWallpaper(
    modifier: Modifier,
    intensity: Float,
    parallaxY: Float,
    isPreview: Boolean,
) {
    val colors = StillTheme.colors
    val motion = StillTheme.motion
    val sheen = rememberAmbientSheen(motion.enableAmbientSheen && !isPreview)
    val effectiveParallax = if (motion.enableParallax && !isPreview) parallaxY.coerceIn(-44f, 44f) else 0f
    val alphaScale = intensity.coerceIn(0.2f, 1f)
    val drawShaders = motion.enableShaders || isPreview

    val discFill = if (colors.isDark) {
        Color(0xFF1A1C1A).copy(alpha = 0.88f * alphaScale)
    } else {
        Color(0xFFE5E2D9).copy(alpha = 0.88f * alphaScale)
    }
    val ringLine = colors.ink.copy(alpha = (if (colors.isDark) 0.28f else 0.19f) * alphaScale)
    val meridianLine = colors.ink.copy(alpha = (if (colors.isDark) 0.16f else 0.12f) * alphaScale)
    val accentRim = colors.accent.copy(alpha = (if (colors.isDark) 0.66f else 0.48f) * alphaScale)
    val haloWash = colors.accent.copy(alpha = (if (colors.isDark) 0.16f else 0.10f) * alphaScale)

    Spacer(
        modifier = modifier
            .fillMaxSize()
            .drawWithCache {
                val w = size.width
                val h = size.height
                val strokePx = if (isPreview) 0.8.dp.toPx() else 1.dp.toPx()
                val radius = w * (if (isPreview) 0.34f else 0.32f)
                val discCenter = Offset(w * 0.78f, h * 0.46f)
                val ringCenter = Offset(discCenter.x - radius * 0.18f, discCenter.y + radius * 0.16f)

                val haloBrush = Brush.radialGradient(
                    colors = listOf(haloWash, Color.Transparent),
                    center = discCenter,
                    radius = radius * 1.9f,
                )
                val discBrush = Brush.linearGradient(
                    colors = listOf(discFill, Color.Transparent),
                    start = Offset(discCenter.x - radius, discCenter.y - radius),
                    end = Offset(discCenter.x + radius, discCenter.y + radius),
                )
                val ringRect = Rect(
                    left = ringCenter.x - radius * 1.06f,
                    top = ringCenter.y - radius * 1.06f,
                    right = ringCenter.x + radius * 1.06f,
                    bottom = ringCenter.y + radius * 1.06f,
                )

                onDrawBehind {
                    translate(top = effectiveParallax * 0.72f) {
                        if (drawShaders) {
                            drawCircle(
                                brush = haloBrush,
                                radius = radius * 1.9f,
                                center = discCenter,
                                alpha = sheen.coerceIn(0f, 1f),
                            )
                            drawCircle(
                                brush = discBrush,
                                radius = radius,
                                center = discCenter,
                            )
                        }

                        // Offset fine eclipse ring
                        drawCircle(
                            color = ringLine,
                            radius = radius * 1.06f,
                            center = ringCenter,
                            style = Stroke(width = strokePx),
                        )

                        // Disciplined accent arc along the upper-left eclipse crest
                        drawArc(
                            color = accentRim,
                            startAngle = 195f,
                            sweepAngle = 72f,
                            useCenter = false,
                            topLeft = ringRect.topLeft,
                            size = ringRect.size,
                            style = Stroke(width = strokePx * 1.6f, cap = StrokeCap.Square),
                        )

                        // Calm vertical meridian hairline crossing the disc center
                        drawLine(
                            color = meridianLine,
                            start = Offset(discCenter.x, 0f),
                            end = Offset(discCenter.x, h),
                            strokeWidth = strokePx * 0.85f,
                        )
                    }
                }
            },
    )
}
