package com.still.launcher.util

import android.app.Notification
import android.app.Person
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Parcelable
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.still.launcher.data.CaughtNotification
import com.still.launcher.data.NotificationRule
import com.still.launcher.data.QuietDigestLogic
import com.still.launcher.data.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Optional NotificationListenerService (bundled only in the `full` flavor) that enforces
 * per-app Block, Hide (Quiet Digest), and Snooze rules without touching ongoing calls/alarms/media.
 */
class StillNotificationListenerService : NotificationListenerService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onListenerConnected() {
        super.onListenerConnected()
        NotificationFilterEngine.ensureInitialized(applicationContext)
        hydrateRulesIfNeeded()
        syncUnreadDots()
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        NotificationFilterEngine.clearUnreadPackages()
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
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
        val flags = notification.flags
        if ((flags and Notification.FLAG_FOREGROUND_SERVICE) != 0) return

        val category = notification.category
        if (category == Notification.CATEGORY_CALL ||
            category == Notification.CATEGORY_ALARM ||
            category == Notification.CATEGORY_NAVIGATION ||
            category == Notification.CATEGORY_TRANSPORT
        ) {
            return
        }

        NotificationFilterEngine.ensureInitialized(applicationContext)

        val rule = NotificationFilterEngine.effectiveRuleFor(pkg)
        if (rule == NotificationRule.ALLOW) {
            syncUnreadDots()
            return
        }

        val isGroupSummary = (flags and Notification.FLAG_GROUP_SUMMARY) != 0

        when (rule) {
            NotificationRule.BLOCK -> {
                runCatching { cancelNotification(posted.key) }
            }

            NotificationRule.HIDE -> {
                if (!isGroupSummary) {
                    val caught = extractCaughtNotification(posted, notification, pkg)
                    if (caught != null) {
                        NotificationFilterEngine.recordHidden(caught)
                    }
                }
                runCatching { cancelNotification(posted.key) }
            }

            NotificationRule.SNOOZE -> {
                if (!isGroupSummary) {
                    val durationMs = NotificationFilterEngine.snoozeMinutes.coerceIn(5, 480) * 60_000L
                    runCatching { snoozeNotification(posted.key, durationMs) }
                }
            }

            NotificationRule.ALLOW -> Unit
        }
        syncUnreadDots()
    }

    private fun hydrateRulesIfNeeded() {
        if (NotificationFilterEngine.rulesHydrated) return
        serviceScope.launch {
            runCatching {
                val settings = SettingsRepository(applicationContext).settingsFlow.first()
                if (!NotificationFilterEngine.rulesHydrated) {
                    NotificationFilterEngine.rulesByPackage = settings.notificationRules
                    NotificationFilterEngine.snoozeMinutes = settings.notificationSnoozeMinutes
                    NotificationFilterEngine.focusModeActive = settings.focusModeEnabled
                    NotificationFilterEngine.silenceFocusApps = settings.silenceFocusAppsNotifications
                    NotificationFilterEngine.focusMutedPackages = settings.focusBlockedAppKeys
                        .map { it.substringBefore('/') }
                        .toSet()
                    NotificationFilterEngine.rulesHydrated = true
                }
            }
        }
    }

    private fun extractCaughtNotification(
        posted: StatusBarNotification,
        notification: Notification,
        pkg: String,
    ): CaughtNotification? {
        val extras = notification.extras
        val title = listOf(
            extras?.getCharSequence(Notification.EXTRA_CONVERSATION_TITLE),
            extras?.getCharSequence(Notification.EXTRA_TITLE_BIG),
            extras?.getCharSequence(Notification.EXTRA_TITLE),
        ).firstNotNullOfOrNull { it?.toString()?.trim()?.takeIf(String::isNotEmpty) }.orEmpty()

        val subText = listOf(
            extras?.getCharSequence(Notification.EXTRA_SUB_TEXT),
            extras?.getCharSequence(Notification.EXTRA_INFO_TEXT),
        ).firstNotNullOfOrNull { it?.toString()?.trim()?.takeIf(String::isNotEmpty) }.orEmpty()

        val text = extras?.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.trim().orEmpty()
        val rawBigText = extras?.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()?.trim().orEmpty()
        val textLines = extras?.getCharSequenceArray(Notification.EXTRA_TEXT_LINES)
            ?.mapNotNull { it?.toString()?.trim()?.takeIf(String::isNotEmpty) }
            .orEmpty()
        val messageLines = extractMessagingLines(extras)

        val resolvedBig = QuietDigestLogic.resolveFullBody(
            text = text,
            bigText = rawBigText,
            textLines = textLines,
            messageLines = messageLines,
        )

        if (title.isBlank() && resolvedBig.isBlank()) return null

        val label = NotificationFilterEngine.labelsByPackage[pkg]
            ?: runCatching {
                val appInfo = packageManager.getApplicationInfo(pkg, 0)
                packageManager.getApplicationLabel(appInfo).toString()
            }.getOrDefault(pkg)

        return CaughtNotification(
            id = "${posted.key}@${posted.postTime}",
            key = posted.key,
            packageName = pkg,
            appLabel = label,
            title = title,
            text = text,
            bigText = resolvedBig,
            subText = subText,
            channelId = notification.channelId,
            postedAtMillis = posted.postTime,
            rule = NotificationRule.HIDE,
            isRead = false,
        )
    }

    @Suppress("DEPRECATION")
    private fun extractMessagingLines(extras: Bundle?): List<String> {
        if (extras == null) return emptyList()
        val rawMessages: Array<out Parcelable>? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            extras.getParcelableArray(Notification.EXTRA_MESSAGES, Parcelable::class.java)
        } else {
            extras.getParcelableArray(Notification.EXTRA_MESSAGES)
        }
        if (rawMessages.isNullOrEmpty()) return emptyList()
        return rawMessages.mapNotNull { entry ->
            val bundle = entry as? Bundle ?: return@mapNotNull null
            val msgText = bundle.getCharSequence("text")?.toString()?.trim().orEmpty()
            if (msgText.isEmpty()) return@mapNotNull null
            val sender = extractSenderName(bundle)
            if (sender.isNotEmpty()) "$sender: $msgText" else msgText
        }
    }

    @Suppress("DEPRECATION")
    private fun extractSenderName(bundle: Bundle): String {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val person = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                bundle.getParcelable("sender_person", Person::class.java)
            } else {
                bundle.getParcelable("sender_person") as? Person
            }
            val personName = person?.name?.toString()?.trim()
            if (!personName.isNullOrEmpty()) return personName
        }
        return bundle.getCharSequence("sender")?.toString()?.trim().orEmpty()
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
