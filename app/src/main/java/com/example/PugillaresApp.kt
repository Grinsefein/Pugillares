package com.example

import android.app.Application
import com.example.data.local.PugillaresDatabase
import com.example.data.prefs.SyncPreferences
import com.example.data.repository.NotesRepository
import com.example.data.sync.SyncEngine
import com.example.data.sync.SyncScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class PugillaresApp : Application() {
    lateinit var database: PugillaresDatabase
        private set
    lateinit var syncPreferences: SyncPreferences
        private set
    lateinit var syncEngine: SyncEngine
        private set
    lateinit var repository: NotesRepository
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        database = PugillaresDatabase.getInstance(this)
        syncPreferences = SyncPreferences(this)
        syncEngine = SyncEngine(database.dao(), syncPreferences)
        repository = NotesRepository(
            dao = database.dao(),
            preferences = syncPreferences,
            syncEngine = syncEngine,
            appContext = this
        )

        appScope.launch {
            repository.seedDemoNotesIfNeeded()
            val settings = syncPreferences.getSettings()
            SyncScheduler.updatePeriodicSchedule(
                this@PugillaresApp,
                enabled = settings.isServerConfigured && settings.autoSyncEnabled
            )
        }
    }
}
