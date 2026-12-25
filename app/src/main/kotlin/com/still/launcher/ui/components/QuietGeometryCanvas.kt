package com.still.launcher.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.still.launcher.domain.MinimalGlyphMapper
import com.still.launcher.domain.StillGlyph
import com.still.launcher.ui.theme.StillTheme

@Composable
fun StillIcon(
    glyph: StillGlyph,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
    tint: Color = StillTheme.colors.ink,
) {
    Icon(
        imageVector = MinimalGlyphMapper.imageVector(glyph),
        contentDescription = contentDescription,
        tint = tint,
        modifier = modifier.size(size),
    )
}

/**
 * GPU-friendly drawWithCache Quiet Geometry backdrop:
 * - Zero Path/Brush allocations per frame during drag parallax or ambient breathing.
 * - Performance tier: crisp vector hairlines only (zero gradient shaders).
 * - Default tier: full sculpted matte Sage light planes + responsive parallax.
 * - Best tier: subtle living architectural sheen + micro drafting ticks + 1:1 parallax.
 */
@Composable
fun HomeQuietGeometryBackdrop(
    modifier: Modifier = Modifier,
    intensity: Float = 1f,
    parallaxY: Float = 0f,
) {
    val colors = StillTheme.colors
    val motion = StillTheme.motion

    val sheenPulse: Float = if (motion.enableAmbientSheen) {
        val infinite = rememberInfiniteTransition(label = "quiet_geometry_sheen")
        val anim by infinite.animateFloat(
            initialValue = 0.86f,
            targetValue = 1.12f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 6_400, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "sheen_alpha",
        )
        anim
    } else {
        1f
    }

    val effectiveParallax = if (motion.enableParallax) parallaxY.coerceIn(-44f, 44f) else 0f
    val alphaScale = intensity.coerceIn(0.2f, 1f)
    val lineColor = colors.ink.copy(alpha = (if (colors.isDark) 0.38f else 0.24f) * alphaScale)
    val softLine = colors.ink.copy(alpha = (if (colors.isDark) 0.18f else 0.12f) * alphaScale)
    val accentPeak = colors.accent.copy(alpha = (if (colors.isDark) 0.42f else 0.22f) * alphaScale)
    val accentMid = colors.accent.copy(alpha = (if (colors.isDark) 0.14f else 0.08f) * alphaScale)
    val drawShaders = motion.enableShaders
    val drawDraftingTicks = motion.enableAmbientSheen

    Spacer(
        modifier = modifier
            .fillMaxSize()
            .drawWithCache {
                val w = size.width
                val h = size.height
                val arcLeftX = w * 0.54f
                val arcBottomY = h * 0.61f
                val arcTopY = h * 0.34f
                val pillarX = w * 0.72f
                val railY = h
                val strokePx = 1.dp.toPx()

                val arcFillPath = Path().apply {
                    moveTo(arcLeftX, arcBottomY)
                    cubicTo(
                        arcLeftX,
                        arcTopY + (arcBottomY - arcTopY) * 0.20f,
                        w * 0.73f,
                        arcTopY,
                        w,
                        arcTopY,
                    )
                    lineTo(w, arcBottomY - h * 0.085f)
                    lineTo(arcLeftX, arcBottomY)
                    close()
                }
                val arcBrush = Brush.linearGradient(
                    colorStops = arrayOf(
                        0.0f to accentPeak,
                        0.34f to accentMid,
                        0.78f to Color.Transparent,
                    ),
                    start = Offset(arcLeftX, arcBottomY),
                    end = Offset(w * 0.96f, arcTopY + (arcBottomY - arcTopY) * 0.15f),
                )

                val pillarFillPath = Path().apply {
                    moveTo(pillarX, arcBottomY - h * 0.035f)
                    lineTo(w, arcBottomY - h * 0.085f)
                    lineTo(w, railY)
                    lineTo(pillarX, railY)
                    close()
                }
                val pillarBrush = Brush.linearGradient(
                    colorStops = arrayOf(
                        0.0f to accentMid.copy(alpha = accentMid.alpha * 0.9f),
                        0.55f to accentMid.copy(alpha = accentMid.alpha * 0.25f),
                        1.0f to Color.Transparent,
                    ),
                    start = Offset(pillarX, arcBottomY),
                    end = Offset(w, railY),
                )

                val lowerWedge = Path().apply {
                    moveTo(w * 0.68f, railY)
                    lineTo(w, h * 0.75f)
                    lineTo(w, railY)
                    close()
                }
                val lowerBrush = Brush.linearGradient(
                    colors = listOf(
                        accentPeak.copy(alpha = accentPeak.alpha * 0.55f),
                        Color.Transparent,
                    ),
                    start = Offset(w, railY),
                    end = Offset(w * 0.68f, h * 0.78f),
                )

                val arcStroke = Path().apply {
                    moveTo(arcLeftX, arcBottomY)
                    cubicTo(
                        arcLeftX,
                        arcTopY + (arcBottomY - arcTopY) * 0.20f,
                        w * 0.73f,
                        arcTopY,
                        w,
                        arcTopY,
                    )
                }
                val strokeStyle = Stroke(width = strokePx, cap = StrokeCap.Square)

                onDrawBehind {
                    translate(top = effectiveParallax) {
                        if (drawShaders) {
                            drawPath(path = arcFillPath, brush = arcBrush, alpha = sheenPulse.coerceIn(0f, 1f))
                            drawPath(path = pillarFillPath, brush = pillarBrush, alpha = 1f)
                            drawPath(path = lowerWedge, brush = lowerBrush, alpha = sheenPulse.coerceIn(0f, 1f))
                        }

                        drawPath(path = arcStroke, color = lineColor, style = strokeStyle)
                        drawLine(
                            color = lineColor,
                            start = Offset(arcLeftX, arcBottomY),
                            end = Offset(w, arcBottomY - h * 0.085f),
                            strokeWidth = strokePx,
                        )
                        drawLine(
                            color = softLine,
                            start = Offset(pillarX, arcBottomY - h * 0.035f),
                            end = Offset(pillarX, railY),
                            strokeWidth = strokePx,
                        )
                        drawLine(
                            color = softLine,
                            start = Offset(w * 0.64f, railY),
                            end = Offset(w, h * 0.76f),
                            strokeWidth = strokePx,
                        )

                        // Architectural drafting intersection tick mark in Best quality mode
                        if (drawDraftingTicks) {
                            val tickLen = 4.dp.toPx()
                            val ix = pillarX
                            val iy = arcBottomY - h * 0.035f
                            drawLine(
                                color = colors.accent.copy(alpha = 0.7f * alphaScale),
                                start = Offset(ix - tickLen, iy),
                                end = Offset(ix + tickLen, iy),
                                strokeWidth = strokePx,
                            )
                        }
                    }
                }
            },
    )
}

/**
 * drawWithCache Quiet Geometry arc for App Search, flush to keyboard top edge.
 */
@Composable
fun SearchQuietGeometryAccent(
    modifier: Modifier = Modifier,
) {
    val colors = StillTheme.colors
    val motion = StillTheme.motion
    val lineColor = colors.ink.copy(alpha = if (colors.isDark) 0.28f else 0.18f)
    val accentWash = colors.accent.copy(alpha = if (colors.isDark) 0.18f else 0.11f)
    val drawShaders = motion.enableShaders

    Spacer(
        modifier = modifier
            .fillMaxSize()
            .drawWithCache {
                val w = size.width
                val h = size.height
                val arcStartX = w * 0.64f
                val arcTopY = h * 0.56f
                val strokePx = 1.dp.toPx()

                val fillPath = Path().apply {
                    moveTo(arcStartX, h)
                    cubicTo(
                        arcStartX,
                        arcTopY + (h - arcTopY) * 0.22f,
                        w * 0.80f,
                        arcTopY,
                        w,
                        arcTopY,
                    )
                    lineTo(w, h)
                    close()
                }
                val brush = Brush.linearGradient(
                    colors = listOf(accentWash, Color.Transparent),
                    start = Offset(arcStartX, h),
                    end = Offset(w, arcTopY),
                )
                val arcPath = Path().apply {
                    moveTo(arcStartX, h)
                    cubicTo(
                        arcStartX,
                        arcTopY + (h - arcTopY) * 0.22f,
                        w * 0.80f,
                        arcTopY,
                        w,
                        arcTopY,
                    )
                }
                val strokeStyle = Stroke(width = strokePx)

                onDrawBehind {
                    if (drawShaders) {
                        drawPath(path = fillPath, brush = brush)
                    }
                    drawPath(path = arcPath, color = lineColor, style = strokeStyle)
                    drawLine(
                        color = lineColor,
                        start = Offset(w * 0.30f, h),
                        end = Offset(w, h * 0.76f),
                        strokeWidth = strokePx,
                    )
                }
            },
    )
}

/**
 * Signature stepped architectural hairline used beneath All Apps and Settings headers.
 */
@Composable
fun SteppedHeaderDivider(
    modifier: Modifier = Modifier,
    withSageBevel: Boolean = false,
) {
    val colors = StillTheme.colors
    val motion = StillTheme.motion
    val lineColor = colors.ink.copy(alpha = if (colors.isDark) 0.42f else 0.26f)
    val accentWash = colors.accent.copy(alpha = if (colors.isDark) 0.38f else 0.20f)
    val drawShaders = motion.enableShaders

    Spacer(
        modifier = modifier
            .fillMaxWidth()
            .height(if (withSageBevel) 22.dp else 14.dp)
            .drawWithCache {
                val w = size.width
                val h = size.height
                val strokePx = 1.dp.toPx()
                val lowY = h - strokePx
                val highY = if (withSageBevel) h * 0.24f else h * 0.28f
                val stepStart = w * (if (withSageBevel) 0.64f else 0.56f)
                val stepEnd = stepStart + 18.dp.toPx()

                val wedge = if (withSageBevel) {
                    Path().apply {
                        moveTo(stepStart, lowY)
                        lineTo(stepEnd, highY)
                        lineTo(w, highY)
                        lineTo(w, lowY)
                        close()
                    }
                } else {
                    null
                }
                val wedgeBrush = if (withSageBevel) {
                    Brush.linearGradient(
                        colors = listOf(accentWash, Color.Transparent),
                        start = Offset(stepEnd, highY),
                        end = Offset(w, lowY),
                    )
                } else {
                    null
                }
                val strokePath = Path().apply {
                    moveTo(0f, lowY)
                    lineTo(stepStart, lowY)
                    lineTo(stepEnd, highY)
                    lineTo(w, highY)
                }
                val strokeStyle = Stroke(width = strokePx, cap = StrokeCap.Square)

                onDrawBehind {
                    if (drawShaders && wedge != null && wedgeBrush != null) {
                        drawPath(path = wedge, brush = wedgeBrush)
                    }
                    drawPath(path = strokePath, color = lineColor, style = strokeStyle)
                }
            },
    )
}
