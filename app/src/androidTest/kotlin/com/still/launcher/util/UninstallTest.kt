package com.still.launcher.util

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Process
import android.os.UserHandle
import androidx.core.content.IntentCompat
import androidx.test.core.app.ApplicationProvider
import com.still.launcher.data.AppEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UninstallTest {
    private val app = ApplicationProvider.getApplicationContext<Context>()
    private val entry = AppEntry("com.example.target", "Main", rawLabel = "Target")

    @Test
    fun installedLauncherHasPermissionToRequestRemoval() {
        // startActivity can succeed even when the system immediately rejects the request.
        assertEquals(
            PackageManager.PERMISSION_GRANTED,
            app.checkSelfPermission(Manifest.permission.REQUEST_DELETE_PACKAGES),
        )
    }

    @Test
    fun requestsConfirmationForSelectedPackageAndProfile() {
        lateinit var request: Intent
        val context = object : ContextWrapper(app) {
            override fun startActivity(intent: Intent) { request = intent }
        }
        val user = Process.myUserHandle()
        assertTrue(SystemActions.uninstallApp(context, entry, user))
        assertEquals(Intent.ACTION_DELETE, request.action)
        assertEquals("package:com.example.target", request.dataString)
        assertEquals(user, IntentCompat.getParcelableExtra(request, Intent.EXTRA_USER, UserHandle::class.java))
        assertTrue(request.flags and Intent.FLAG_ACTIVITY_NEW_TASK != 0)
    }

    @Test
    fun reportsUnavailableUninstaller() {
        val context = object : ContextWrapper(app) {
            override fun startActivity(intent: Intent) = throw ActivityNotFoundException()
        }
        assertFalse(SystemActions.uninstallApp(context, entry, Process.myUserHandle()))
    }
}
