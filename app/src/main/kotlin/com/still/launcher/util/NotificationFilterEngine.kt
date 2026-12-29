package com.still.launcher.util

import android.content.Context
import com.still.launcher.data.CaughtNotification
import com.still.launcher.data.NotificationRule
import com.still.launcher.data.QuietDigestLogic
import com.still.launcher.data.QuietDigestStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Local, offline-only notification filter rules and persistent Quiet Digest store
 * shared between LauncherViewModel and StillNotificationListenerService (full flavor only).
 * Nothing is ever sent off-device.
 */
object NotificationFilterEngine {

    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    private var store: QuietDigestStore? = null

    @Volatile
    private var initialized: Boolean = false

    @Volatile
    var rulesHydrated: Boolean = false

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

    fun ensureInitialized(context: Context) {
        if (initialized) return
        synchronized(this) {
            if (initialized) return
            val digestStore = QuietDigestStore(context.applicationContext)
            store = digestStore
            initialized = true
            ioScope.launch {
                val persisted = digestStore.load()
                if (persisted.isNotEmpty()) {
                    _quietDigest.update { live ->
                        persisted.fold(live) { acc, item ->
                            QuietDigestLogic.mergeCaught(acc, item)
                        }
                    }
                }
            }
        }
    }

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
        var snapshot: List<CaughtNotification> = emptyList()
        _quietDigest.update { current ->
            val next = QuietDigestLogic.mergeCaught(current, item)
            snapshot = next
            next
        }
        persistAsync(snapshot)
    }

    fun markRead(id: String) {
        var changed = false
        var snapshot: List<CaughtNotification> = emptyList()
        _quietDigest.update { current ->
            val next = current.map { item ->
                if (item.id == id && !item.isRead) {
                    changed = true
                    item.copy(isRead = true)
                } else {
                    item
                }
            }
            snapshot = next
            next
        }
        if (changed) persistAsync(snapshot)
    }

    fun markPackageRead(packageName: String) {
        var changed = false
        var snapshot: List<CaughtNotification> = emptyList()
        _quietDigest.update { current ->
            val next = current.map { item ->
                if (item.packageName == packageName && !item.isRead) {
                    changed = true
                    item.copy(isRead = true)
                } else {
                    item
                }
            }
            snapshot = next
            next
        }
        if (changed) persistAsync(snapshot)
    }

    fun markAllRead() {
        var changed = false
        var snapshot: List<CaughtNotification> = emptyList()
        _quietDigest.update { current ->
            val next = current.map { item ->
                if (!item.isRead) {
                    changed = true
                    item.copy(isRead = true)
                } else {
                    item
                }
            }
            snapshot = next
            next
        }
        if (changed) persistAsync(snapshot)
    }

    fun dismissDigestItem(id: String) {
        var snapshot: List<CaughtNotification> = emptyList()
        _quietDigest.update { current ->
            val next = current.filterNot { it.id == id }
            snapshot = next
            next
        }
        persistAsync(snapshot)
    }

    fun dismissPackageDigest(packageName: String) {
        var snapshot: List<CaughtNotification> = emptyList()
        _quietDigest.update { current ->
            val next = current.filterNot { it.packageName == packageName }
            snapshot = next
            next
        }
        persistAsync(snapshot)
    }

    fun clearDigest() {
        _quietDigest.value = emptyList()
        persistAsync(emptyList())
    }

    private fun persistAsync(items: List<CaughtNotification>) {
        val digestStore = store ?: return
        ioScope.launch {
            digestStore.save(items)
        }
    }
}
