package com.example.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.SyncDashboardStats
import com.example.data.prefs.SyncPreferences
import com.example.data.prefs.SyncSettings
import com.example.data.repository.NotesRepository
import com.example.data.sync.HealthResult
import com.example.data.sync.SyncEngine
import com.example.data.sync.SyncResult
import com.example.data.sync.SyncScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SyncUiState(
    val settings: SyncSettings = SyncSettings(),
    val stats: SyncDashboardStats = SyncDashboardStats(),
    val isSyncing: Boolean = false,
    val isTestingHealth: Boolean = false,
    val feedbackMessage: String? = null,
    val feedbackIsError: Boolean = false
)

class SyncViewModel(
    private val appContext: Context,
    private val repository: NotesRepository,
    private val preferences: SyncPreferences,
    private val syncEngine: SyncEngine
) : ViewModel() {

    private val isTestingHealth = MutableStateFlow(false)
    private val feedback = MutableStateFlow<Pair<String, Boolean>?>(null)

    val uiState: StateFlow<SyncUiState> = combine(
        preferences.settingsFlow,
        repository.syncStatsFlow,
        syncEngine.isSyncing,
        isTestingHealth,
        feedback
    ) { settings, stats, syncing, testing, fb ->
        SyncUiState(
            settings = settings,
            stats = stats,
            isSyncing = syncing,
            isTestingHealth = testing,
            feedbackMessage = fb?.first,
            feedbackIsError = fb?.second ?: false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SyncUiState()
    )

    fun saveSettings(serverUrl: String, authToken: String, autoSyncEnabled: Boolean) {
        viewModelScope.launch {
            preferences.saveServerSettings(serverUrl, authToken, autoSyncEnabled)
            val configured = serverUrl.isNotBlank()
            SyncScheduler.updatePeriodicSchedule(appContext, enabled = configured && autoSyncEnabled)
            feedback.value = "Sync-Einstellungen gespeichert" to false
        }
    }

    fun testHealth(serverUrl: String, authToken: String) {
        viewModelScope.launch {
            isTestingHealth.value = true
            feedback.value = null
            when (val result = syncEngine.testHealth(serverUrl, authToken)) {
                is HealthResult.Ok -> {
                    feedback.value = "Server erreichbar (HTTP 200 • Protokoll v${result.protocolVersion})" to false
                }
                is HealthResult.Error -> {
                    feedback.value = result.message to true
                }
            }
            isTestingHealth.value = false
        }
    }

    fun syncNow() {
        viewModelScope.launch {
            feedback.value = null
            when (val result = syncEngine.syncOnce()) {
                SyncResult.OfflineUnconfigured -> {
                    feedback.value = "Offline-Modus aktiv: Es ist noch keine Server-URL hinterlegt." to false
                }
                is SyncResult.Success -> {
                    feedback.value = "Sync fertig • Cursor v${result.newCursor} (↑${result.pushedCount} / ↓${result.pulledCount})" to false
                }
                is SyncResult.Error -> {
                    feedback.value = result.message to true
                }
            }
        }
    }

    fun insertDemoNotes() {
        viewModelScope.launch {
            repository.insertDemoNotes()
            feedback.value = "Beispiel-Notizen hinzugefügt" to false
        }
    }

    class Factory(
        private val appContext: Context,
        private val repository: NotesRepository,
        private val preferences: SyncPreferences,
        private val syncEngine: SyncEngine
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SyncViewModel(appContext, repository, preferences, syncEngine) as T
        }
    }
}
