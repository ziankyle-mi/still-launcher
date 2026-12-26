package com.still.launcher.data

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

object BackupManager {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
        coerceInputValues = true
    }

    fun exportToJson(settings: LauncherSettings): String {
        val payload = StillBackupPayload(
            schemaVersion = StillBackupPayload.CURRENT_SCHEMA_VERSION,
            appVersion = "1.0.8",
            settings = settings,
        )
        return json.encodeToString(payload)
    }

    fun importFromJson(rawJson: String): Result<LauncherSettings> = runCatching {
        val trimmed = rawJson.trim()
        require(trimmed.isNotEmpty()) { "Backup file is empty." }
        val payload = json.decodeFromString<StillBackupPayload>(trimmed)
        require(payload.schemaVersion in 1..StillBackupPayload.CURRENT_SCHEMA_VERSION) {
            "Unsupported backup schema version: ${payload.schemaVersion}."
        }
        payload.settings
    }
}
