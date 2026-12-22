package com.example.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.NotePalettePreset
import com.example.data.model.ViewMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.syncDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "pugillares_preferences"
)

data class SyncSettings(
    val serverUrl: String = "",
    val authToken: String = "",
    val lastServerVersion: Long = 0L,
    val lastSyncEpochMs: Long = 0L,
    val lastSyncError: String? = null,
    val autoSyncEnabled: Boolean = true,
    val viewMode: ViewMode = ViewMode.GRID,
    val hasSeededDemo: Boolean = false,
    val palettePreset: NotePalettePreset = NotePalettePreset.CLASSIC,
    val glassmorphismEnabled: Boolean = true
) {
    val isServerConfigured: Boolean
        get() = serverUrl.isNotBlank()
}

class SyncPreferences(private val context: Context) {

    private object Keys {
        val SERVER_URL = stringPreferencesKey("server_url")
        val AUTH_TOKEN = stringPreferencesKey("auth_token")
        val LAST_SERVER_VERSION = longPreferencesKey("last_server_version")
        val LAST_SYNC_EPOCH_MS = longPreferencesKey("last_sync_epoch_ms")
        val LAST_SYNC_ERROR = stringPreferencesKey("last_sync_error")
        val AUTO_SYNC_ENABLED = booleanPreferencesKey("auto_sync_enabled")
        val VIEW_MODE = stringPreferencesKey("view_mode")
        val HAS_SEEDED_DEMO = booleanPreferencesKey("has_seeded_demo")
        val PALETTE_PRESET = stringPreferencesKey("palette_preset")
        val GLASS_ENABLED = booleanPreferencesKey("glass_enabled")
    }

    val settingsFlow: Flow<SyncSettings> = context.syncDataStore.data.map { prefs ->
        SyncSettings(
            serverUrl = prefs[Keys.SERVER_URL].orEmpty(),
            authToken = prefs[Keys.AUTH_TOKEN].orEmpty(),
            lastServerVersion = prefs[Keys.LAST_SERVER_VERSION] ?: 0L,
            lastSyncEpochMs = prefs[Keys.LAST_SYNC_EPOCH_MS] ?: 0L,
            lastSyncError = prefs[Keys.LAST_SYNC_ERROR]?.takeIf { it.isNotBlank() },
            autoSyncEnabled = prefs[Keys.AUTO_SYNC_ENABLED] ?: true,
            viewMode = ViewMode.fromString(prefs[Keys.VIEW_MODE]),
            hasSeededDemo = prefs[Keys.HAS_SEEDED_DEMO] ?: false,
            palettePreset = NotePalettePreset.fromKey(prefs[Keys.PALETTE_PRESET]),
            glassmorphismEnabled = prefs[Keys.GLASS_ENABLED] ?: true
        )
    }

    suspend fun getSettings(): SyncSettings = settingsFlow.first()

    suspend fun saveServerSettings(serverUrl: String, authToken: String, autoSyncEnabled: Boolean) {
        val normalized = normalizeUrl(serverUrl)
        context.syncDataStore.edit { prefs ->
            prefs[Keys.SERVER_URL] = normalized
            prefs[Keys.AUTH_TOKEN] = authToken.trim()
            prefs[Keys.AUTO_SYNC_ENABLED] = autoSyncEnabled
            if (normalized.isBlank()) {
                prefs.remove(Keys.LAST_SYNC_ERROR)
            }
        }
    }

    suspend fun updateViewMode(viewMode: ViewMode) {
        context.syncDataStore.edit { prefs ->
            prefs[Keys.VIEW_MODE] = viewMode.name
        }
    }

    suspend fun updatePalettePreset(preset: NotePalettePreset) {
        context.syncDataStore.edit { prefs ->
            prefs[Keys.PALETTE_PRESET] = preset.key
        }
    }

    suspend fun updateGlassmorphismEnabled(enabled: Boolean) {
        context.syncDataStore.edit { prefs ->
            prefs[Keys.GLASS_ENABLED] = enabled
        }
    }

    suspend fun recordSyncSuccess(newCursor: Long, timestampMs: Long = System.currentTimeMillis()) {
        context.syncDataStore.edit { prefs ->
            prefs[Keys.LAST_SERVER_VERSION] = newCursor
            prefs[Keys.LAST_SYNC_EPOCH_MS] = timestampMs
            prefs.remove(Keys.LAST_SYNC_ERROR)
        }
    }

    suspend fun recordSyncError(message: String) {
        context.syncDataStore.edit { prefs ->
            prefs[Keys.LAST_SYNC_ERROR] = message
        }
    }

    suspend fun markDemoSeeded() {
        context.syncDataStore.edit { prefs ->
            prefs[Keys.HAS_SEEDED_DEMO] = true
        }
    }

    companion object {
        fun normalizeUrl(raw: String): String {
            val trimmed = raw.trim()
            if (trimmed.isEmpty()) return ""
            return if (trimmed.endsWith("/")) trimmed else "$trimmed/"
        }
    }
}
