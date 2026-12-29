package com.still.launcher.util

import android.content.Context

/**
 * No-op stub compiled into the `standard` flavor so zero AccessibilityService
 * classes, imports, or strings enter the Play Protect-clean Standard APK.
 */
object StillLockAccessibilityService {
    fun isEnabled(): Boolean = false

    fun lockScreenNow(): Boolean = false

    @Suppress("UNUSED_PARAMETER")
    fun openAccessibilitySettings(context: Context) = Unit
}
