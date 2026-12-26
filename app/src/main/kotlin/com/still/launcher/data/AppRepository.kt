package com.still.launcher.data

import android.content.Context
import android.content.pm.LauncherActivityInfo
import android.content.pm.LauncherApps
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.os.Process
import android.os.UserHandle
import android.os.UserManager
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AppRepository(
    private val context: Context,
    private val onRemoved: (packageName: String, userSerial: Long) -> Unit,
) {

    private val launcherApps = context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as LauncherApps
    private val userManager = context.getSystemService(Context.USER_SERVICE) as UserManager
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _apps = MutableStateFlow<List<AppEntry>>(emptyList())
    val apps: StateFlow<List<AppEntry>> = _apps.asStateFlow()

    private val iconCache = LruCache<String, ImageBitmap>(180)
    private val infoByKey = mutableMapOf<String, LauncherActivityInfo>()

    private val callback = object : LauncherApps.Callback() {
        override fun onPackageRemoved(packageName: String, user: UserHandle) {
            // A paused work profile or an update can temporarily hide apps. Only
            // release their Home slots after an actual package removal.
            val serial = userManager.getSerialNumberForUser(user)
            if (serial >= 0) onRemoved(packageName, serial)
            refresh()
        }
        override fun onPackageAdded(packageName: String, user: UserHandle) = refresh()
        override fun onPackageChanged(packageName: String, user: UserHandle) = refresh()
        override fun onPackagesAvailable(
            packageNames: Array<out String>,
            user: UserHandle,
            replacing: Boolean,
        ) = refresh()

        override fun onPackagesUnavailable(
            packageNames: Array<out String>,
            user: UserHandle,
            replacing: Boolean,
        ) = refresh()
    }

    init {
        launcherApps.registerCallback(callback)
        refresh()
    }

    fun refresh() {
        scope.launch {
            val myProfile = Process.myUserHandle()
            val ownPackage = context.packageName
            val entries = mutableListOf<AppEntry>()
            val newMap = mutableMapOf<String, LauncherActivityInfo>()

            val profiles = runCatching { userManager.userProfiles }.getOrElse { listOf(myProfile) }
            for (profile in profiles) {
                val serial = userManager.getSerialNumberForUser(profile)
                val isWork = profile != myProfile
                val activities = runCatching {
                    launcherApps.getActivityList(null, profile)
                }.getOrDefault(emptyList())

                for (info in activities) {
                    val pkg = info.applicationInfo.packageName
                    if (pkg == ownPackage) continue
                    val activityName = info.componentName.className
                    val label = info.label?.toString()?.trim().orEmpty().ifEmpty { pkg }
                    val entry = AppEntry(
                        packageName = pkg,
                        activityName = activityName,
                        userSerialNumber = serial,
                        rawLabel = label,
                        isWorkProfile = isWork,
                    )
                    entries += entry
                    newMap[entry.componentKey] = info
                }
            }

            synchronized(infoByKey) {
                infoByKey.clear()
                infoByKey.putAll(newMap)
            }
            _apps.value = entries.sortedBy { it.displayLabel.lowercase() }
        }
    }

    fun resolveActivityInfo(componentKey: String): LauncherActivityInfo? = synchronized(infoByKey) {
        infoByKey[componentKey]
    }

    suspend fun loadSystemIcon(componentKey: String, sizePx: Int = 72): ImageBitmap? {
        iconCache.get(componentKey)?.let { return it }
        val info = resolveActivityInfo(componentKey) ?: return null
        return withContext(Dispatchers.IO) {
            runCatching {
                val drawable = info.getBadgedIcon(0)
                drawableToImageBitmap(drawable, sizePx).also { bitmap ->
                    iconCache.put(componentKey, bitmap)
                }
            }.getOrNull()
        }
    }

    fun dispose() {
        runCatching { launcherApps.unregisterCallback(callback) }
        iconCache.evictAll()
        scope.cancel()
    }

    private fun drawableToImageBitmap(drawable: Drawable, sizePx: Int): ImageBitmap {
        if (drawable is BitmapDrawable && drawable.bitmap != null) {
            return drawable.bitmap.asImageBitmap()
        }
        val width = drawable.intrinsicWidth.takeIf { it > 0 }?.coerceAtMost(sizePx) ?: sizePx
        val height = drawable.intrinsicHeight.takeIf { it > 0 }?.coerceAtMost(sizePx) ?: sizePx
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap.asImageBitmap()
    }
}
