package com.still.launcher.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.stillDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "still_launcher_prefs",
)

class SettingsRepository(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        coerceInputValues = true
    }

    private val settingsJsonKey = stringPreferencesKey("launcher_settings_v1")
    private val autoLaunchMigratedKey = booleanPreferencesKey("migrated_auto_launch_default_v1")

    val settingsFlow: Flow<LauncherSettings> = context.stillDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            val raw = prefs[settingsJsonKey]
            if (raw.isNullOrBlank()) {
                LauncherSettings()
            } else {
                runCatching { json.decodeFromString<LauncherSettings>(raw) }
                    .getOrDefault(LauncherSettings())
            }
        }

    suspend fun update(transform: (LauncherSettings) -> LauncherSettings) {
        context.stillDataStore.edit { prefs ->
            val current = prefs[settingsJsonKey]
                ?.takeIf { it.isNotBlank() }
                ?.let { runCatching { json.decodeFromString<LauncherSettings>(it) }.getOrNull() }
                ?: LauncherSettings()
            val updated = transform(current)
            prefs[settingsJsonKey] = json.encodeToString(updated)
        }
    }

    suspend fun replaceAll(settings: LauncherSettings) {
        context.stillDataStore.edit { prefs ->
            prefs[settingsJsonKey] = json.encodeToString(settings)
        }
    }

    /**
     * One-time migration enabling auto-launch single match on existing installs
     * without overriding future user toggles.
     */
    suspend fun ensureAutoLaunchDefault() {
        context.stillDataStore.edit { prefs ->
            if (prefs[autoLaunchMigratedKey] == true) return@edit
            val raw = prefs[settingsJsonKey]
            if (!raw.isNullOrBlank()) {
                val current = runCatching { json.decodeFromString<LauncherSettings>(raw) }.getOrNull()
                if (current != null && !current.autoLaunchSingleMatch) {
                    prefs[settingsJsonKey] = json.encodeToString(current.copy(autoLaunchSingleMatch = true))
                }
            }
            prefs[autoLaunchMigratedKey] = true
        }
    }
}
