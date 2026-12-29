package com.still.launcher.util

import android.content.Context

/**
 * No-op stub compiled into the `standard` flavor so zero NotificationListenerService
 * classes, imports, or strings enter the Play Protect-clean Standard APK.
 */
object StillNotificationListenerService {
    @Suppress("UNUSED_PARAMETER")
    fun isAccessGranted(context: Context): Boolean = false

    @Suppress("UNUSED_PARAMETER")
    fun openNotificationAccessSettings(context: Context) = Unit
}
