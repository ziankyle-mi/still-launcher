package com.still.launcher.ui.theme

import com.still.launcher.data.GraphicsQuality
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StillMotionTest {

    @Test
    fun performanceTierDisablesShadersParallaxAndStagger() {
        val motion = resolveStillMotion(GraphicsQuality.PERFORMANCE, reducedMotion = false)
        assertFalse(motion.enableShaders)
        assertFalse(motion.enableAmbientSheen)
        assertFalse(motion.enableParallax)
        assertFalse(motion.enableStagger)
        assertFalse(motion.enablePressScale)
        assertTrue(motion.transitionMs <= 80)
    }

    @Test
    fun defaultTierBalancesShadersAndDampedMotionWithoutAmbientOverhead() {
        val motion = resolveStillMotion(GraphicsQuality.DEFAULT, reducedMotion = false)
        assertTrue(motion.enableShaders)
        assertFalse(motion.enableAmbientSheen)
        assertTrue(motion.enableParallax)
        assertFalse(motion.enableStagger)
        assertTrue(motion.enablePressScale)
    }

    @Test
    fun bestTierEnablesFullCraftedMotionAndSheen() {
        val motion = resolveStillMotion(GraphicsQuality.BEST, reducedMotion = false)
        assertTrue(motion.enableShaders)
        assertTrue(motion.enableAmbientSheen)
        assertTrue(motion.enableParallax)
        assertTrue(motion.enableStagger)
        assertTrue(motion.enableDirectionalScale)
        assertTrue(motion.transitionMs <= 260)
    }

    @Test
    fun reducedMotionCollapsesDurationsToZero() {
        val motion = resolveStillMotion(GraphicsQuality.BEST, reducedMotion = true)
        assertEquals(0, motion.microMs)
        assertEquals(0, motion.transitionMs)
        assertFalse(motion.enableAmbientSheen)
        assertFalse(motion.enableParallax)
        assertFalse(motion.enableStagger)
    }
}
