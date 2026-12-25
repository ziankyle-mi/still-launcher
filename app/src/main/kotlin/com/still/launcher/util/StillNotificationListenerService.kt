package com.still.launcher.util

import android.app.Notification
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.still.launcher.data.CaughtNotification
import com.still.launcher.data.NotificationRule
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * In-memory, privacy-first filter rules and quiet digest store shared between
 * LauncherViewModel and StillNotificationListenerService (full flavor only).
 * Nothing is ever written to disk or sent off-device.
 */
object NotificationFilterEngine {

    private const val MAX_DIGEST_ITEMS = 40

    @Volatile
    var rulesByPackage: Map<String, NotificationRule> = emptyMap()

    @Volatile
    var snoozeMinutes: Int = 60

    @Volatile
    var focusModeActive: Boolean = false

    @Volatile
    var silenceFocusApps: Boolean = true

    @Volatile
    var focusMutedPackages: Set<String> = emptySet()

    @Volatile
    var labelsByPackage: Map<String, String> = emptyMap()

    private val _quietDigest = MutableStateFlow<List<CaughtNotification>>(emptyList())
    val quietDigest: StateFlow<List<CaughtNotification>> = _quietDigest.asStateFlow()

    private val _unreadPackages = MutableStateFlow<Set<String>>(emptySet())
    val unreadPackages: StateFlow<Set<String>> = _unreadPackages.asStateFlow()

    fun updateUnreadPackages(packages: Set<String>) {
        _unreadPackages.value = packages
    }

    fun clearUnreadPackages() {
        _unreadPackages.value = emptySet()
    }

    fun effectiveRuleFor(packageName: String): NotificationRule {
        val explicit = rulesByPackage[packageName]
        if (explicit != null && explicit != NotificationRule.ALLOW) return explicit
        if (focusModeActive && silenceFocusApps && packageName in focusMutedPackages) {
            return NotificationRule.HIDE
        }
        return NotificationRule.ALLOW
    }

    fun recordHidden(item: CaughtNotification) {
        _quietDigest.update { current ->
            (listOf(item) + current.filterNot { it.key == item.key }).take(MAX_DIGEST_ITEMS)
        }
    }

    fun dismissDigestItem(key: String) {
        _quietDigest.update { current -> current.filterNot { it.key == key } }
    }

    fun clearDigest() {
        _quietDigest.value = emptyList()
    }
}

/**
 * Optional NotificationListenerService (bundled only in the `full` flavor) that enforces
 * per-app Block, Hide (Quiet Digest), and Snooze rules without touching ongoing calls/alarms/media.
 */
class StillNotificationListenerService : NotificationListenerService() {

    override fun onListenerConnected() {
        super.onListenerConnected()
        syncUnreadDots()
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        NotificationFilterEngine.clearUnreadPackages()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        super.onNotificationRemoved(sbn)
        syncUnreadDots()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        val posted = sbn ?: return
        val pkg = posted.packageName ?: return
        if (pkg == packageName) return
        if (posted.isOngoing) return

        val notification = posted.notification ?: return
        val category = notification.category
        if (category == Notification.CATEGORY_CALL ||
            category == Notification.CATEGORY_ALARM ||
            category == Notification.CATEGORY_NAVIGATION ||
            category == Notification.CATEGORY_TRANSPORT
        ) {
            return
        }

        val rule = NotificationFilterEngine.effectiveRuleFor(pkg)
        if (rule == NotificationRule.ALLOW) {
            syncUnreadDots()
            return
        }

        when (rule) {
            NotificationRule.BLOCK -> {
                runCatching { cancelNotification(posted.key) }
            }

            NotificationRule.HIDE -> {
                val extras = notification.extras
                val title = extras?.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
                val body = extras?.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
                val label = NotificationFilterEngine.labelsByPackage[pkg]
                    ?: runCatching {
                        val appInfo = packageManager.getApplicationInfo(pkg, 0)
                        packageManager.getApplicationLabel(appInfo).toString()
                    }.getOrDefault(pkg)

                NotificationFilterEngine.recordHidden(
                    CaughtNotification(
                        key = posted.key,
                        packageName = pkg,
                        appLabel = label,
                        title = title,
                        text = body,
                        postedAtMillis = posted.postTime,
                        rule = NotificationRule.HIDE,
                    ),
                )
                runCatching { cancelNotification(posted.key) }
            }

            NotificationRule.SNOOZE -> {
                val durationMs = NotificationFilterEngine.snoozeMinutes.coerceIn(5, 480) * 60_000L
                runCatching { snoozeNotification(posted.key, durationMs) }
            }

            NotificationRule.ALLOW -> Unit
        }
        syncUnreadDots()
    }

    private fun syncUnreadDots() {
        val active = runCatching { activeNotifications }.getOrNull() ?: return
        val packages = active
            .asSequence()
            .filter { sbn ->
                val pkg = sbn.packageName
                val notif = sbn.notification
                val flags = notif?.flags ?: 0
                val isGroupSummary = (flags and Notification.FLAG_GROUP_SUMMARY) != 0
                val isForeground = (flags and Notification.FLAG_FOREGROUND_SERVICE) != 0
                val cat = notif?.category
                pkg != null &&
                    pkg != packageName &&
                    !sbn.isOngoing &&
                    !isGroupSummary &&
                    !isForeground &&
                    cat != Notification.CATEGORY_TRANSPORT &&
                    cat != Notification.CATEGORY_NAVIGATION &&
                    NotificationFilterEngine.effectiveRuleFor(pkg) == NotificationRule.ALLOW
            }
            .mapNotNull { it.packageName }
            .toSet()
        NotificationFilterEngine.updateUnreadPackages(packages)
    }

    companion object {
        fun isAccessGranted(context: Context): Boolean {
            val enabled = Settings.Secure.getString(
                context.contentResolver,
                "enabled_notification_listeners",
            ) ?: return false
            val target = ComponentName(context, StillNotificationListenerService::class.java)
            return enabled.split(':').any { entry ->
                ComponentName.unflattenFromString(entry) == target
            }
        }

        fun openNotificationAccessSettings(context: Context) {
            val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { context.startActivity(intent) }
        }
    }
}
