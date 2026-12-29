package com.still.launcher.data

import android.content.Context
import java.io.File
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Pure, JVM-testable logic for Quiet Digest deduplication, body extraction,
 * app grouping, and JSON serialization.
 */
object QuietDigestLogic {

    const val MAX_DIGEST_ITEMS = 200
    const val BURST_DEDUP_WINDOW_MS = 5_000L

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        coerceInputValues = true
    }

    fun resolveFullBody(
        text: String,
        bigText: String,
        textLines: List<String> = emptyList(),
        messageLines: List<String> = emptyList(),
    ): String {
        val cleanedMessages = messageLines.map { it.trim() }.filter { it.isNotEmpty() }
        if (cleanedMessages.isNotEmpty()) {
            return cleanedMessages.joinToString("\n")
        }
        val cleanedLines = textLines.map { it.trim() }.filter { it.isNotEmpty() }
        if (cleanedLines.isNotEmpty()) {
            return cleanedLines.joinToString("\n")
        }
        return bigText.trim().ifEmpty { text.trim() }
    }

    fun mergeCaught(
        current: List<CaughtNotification>,
        incoming: CaughtNotification,
        maxItems: Int = MAX_DIGEST_ITEMS,
    ): List<CaughtNotification> {
        val filtered = current.filterNot { existing ->
            existing.id == incoming.id ||
                (
                    existing.packageName == incoming.packageName &&
                        existing.title == incoming.title &&
                        existing.fullBody == incoming.fullBody &&
                        kotlin.math.abs(incoming.postedAtMillis - existing.postedAtMillis) <= BURST_DEDUP_WINDOW_MS
                    )
        }
        return (listOf(incoming) + filtered)
            .sortedByDescending { it.postedAtMillis }
            .take(maxItems)
    }

    fun groupByApp(items: List<CaughtNotification>): List<QuietDigestAppGroup> {
        if (items.isEmpty()) return emptyList()
        return items
            .groupBy { it.packageName }
            .values
            .map { groupItems ->
                val sorted = groupItems.sortedByDescending { it.postedAtMillis }
                val latest = sorted.first()
                QuietDigestAppGroup(
                    packageName = latest.packageName,
                    appLabel = latest.appLabel,
                    items = sorted,
                )
            }
            .sortedByDescending { it.latest.postedAtMillis }
    }

    fun encode(items: List<CaughtNotification>): String = json.encodeToString(items)

    fun decode(raw: String): List<CaughtNotification> {
        if (raw.isBlank()) return emptyList()
        return runCatching {
            json.decodeFromString<List<CaughtNotification>>(raw)
                .sortedByDescending { it.postedAtMillis }
                .take(MAX_DIGEST_ITEMS)
        }.getOrDefault(emptyList())
    }
}

/**
 * Local, offline-only JSON file store for caught Quiet Digest notifications.
 * Uses atomic temp-file replacement so partial writes never corrupt saved alerts.
 */
class QuietDigestStore(private val file: File) {

    constructor(context: Context) : this(File(context.applicationContext.filesDir, FILE_NAME))

    private val lock = Any()

    fun load(): List<CaughtNotification> = synchronized(lock) {
        if (!file.exists()) return emptyList()
        val raw = runCatching { file.readText(Charsets.UTF_8) }.getOrNull() ?: return emptyList()
        QuietDigestLogic.decode(raw)
    }

    fun save(items: List<CaughtNotification>) {
        synchronized(lock) {
            runCatching {
                file.parentFile?.mkdirs()
                if (items.isEmpty()) {
                    if (file.exists()) file.delete()
                } else {
                    val tmp = File(file.parentFile, "${file.name}.tmp")
                    tmp.writeText(QuietDigestLogic.encode(items), Charsets.UTF_8)
                    if (!tmp.renameTo(file)) {
                        tmp.copyTo(file, overwrite = true)
                        tmp.delete()
                    }
                }
            }
        }
    }

    companion object {
        private const val FILE_NAME = "still_quiet_digest_v1.json"
    }
}
