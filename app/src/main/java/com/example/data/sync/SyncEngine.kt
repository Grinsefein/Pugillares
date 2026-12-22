package com.example.data.sync

import com.example.data.local.ChecklistItemEntity
import com.example.data.local.LabelEntity
import com.example.data.local.NoteEntity
import com.example.data.local.NoteLabelCrossRef
import com.example.data.local.PugillaresDao
import com.example.data.prefs.SyncPreferences
import com.example.data.remote.ApiFactory
import com.example.data.remote.ChecklistItemSyncDto
import com.example.data.remote.LabelSyncDto
import com.example.data.remote.NoteLabelCrossRefSyncDto
import com.example.data.remote.NoteSyncDto
import com.example.data.remote.PugillaresApi
import com.example.data.remote.SyncPayloadDto
import com.example.data.remote.SyncRequestDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

sealed interface SyncResult {
    data object OfflineUnconfigured : SyncResult
    data class Success(val newCursor: Long, val pushedCount: Int, val pulledCount: Int) : SyncResult
    data class Error(val message: String) : SyncResult
}

sealed interface HealthResult {
    data class Ok(val protocolVersion: Int) : HealthResult
    data class Error(val message: String) : HealthResult
}

class SyncEngine(
    private val dao: PugillaresDao,
    private val preferences: SyncPreferences,
    private val apiProvider: (baseUrl: String, authToken: String) -> PugillaresApi = ApiFactory::create
) {
    private val mutex = Mutex()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    suspend fun testHealth(serverUrl: String, authToken: String): HealthResult {
        if (serverUrl.isBlank()) {
            return HealthResult.Error("Bitte gib zuerst eine Server-URL ein.")
        }
        return try {
            val api = apiProvider(serverUrl, authToken)
            val response = api.health()
            val body = response.body()
            if (response.isSuccessful && body != null) {
                HealthResult.Ok(body.protocolVersion)
            } else {
                HealthResult.Error("Server antwortete mit HTTP ${response.code()}")
            }
        } catch (e: Exception) {
            HealthResult.Error(e.localizedMessage ?: "Verbindung fehlgeschlagen")
        }
    }

    suspend fun syncOnce(
        overrideBeforeAck: (suspend () -> Unit)? = null
    ): SyncResult = mutex.withLock {
        val settings = preferences.getSettings()
        if (!settings.isServerConfigured) {
            return SyncResult.OfflineUnconfigured
        }

        _isSyncing.value = true
        val pendingNotes = dao.getPendingNotes()
        val pendingItems = dao.getPendingChecklistItems()
        val pendingLabels = dao.getPendingLabels()
        val pendingCrossRefs = dao.getPendingCrossRefs()

        // Capture exact revisions being uploaded BEFORE network call (race-condition guard!)
        val sentNoteRevisions = pendingNotes.associate { it.id to it.localRevision }
        val sentItemRevisions = pendingItems.associate { it.id to it.localRevision }
        val sentLabelRevisions = pendingLabels.associate { it.id to it.localRevision }
        val sentCrossRefRevisions = pendingCrossRefs.associate {
            (it.noteId to it.labelId) to it.localRevision
        }

        try {
            pendingNotes.forEach { dao.updateNoteSyncStateIfMatches(it.id, it.localRevision, "SYNCING") }

            val request = SyncRequestDto(
                cursor = settings.lastServerVersion,
                changes = SyncPayloadDto(
                    notes = pendingNotes.map { it.toDto() },
                    checklistItems = pendingItems.map { it.toDto() },
                    labels = pendingLabels.map { it.toDto() },
                    noteLabels = pendingCrossRefs.map { it.toDto() }
                )
            )

            val api = apiProvider(settings.serverUrl, settings.authToken)
            val response = api.sync(request)
            val body = response.body()

            if (!response.isSuccessful || body == null) {
                val errMsg = "HTTP ${response.code()}: ${response.message().ifBlank { "Sync fehlgeschlagen" }}"
                markBatchError(sentNoteRevisions, sentItemRevisions, sentLabelRevisions, sentCrossRefRevisions)
                preferences.recordSyncError(errMsg)
                return SyncResult.Error(errMsg)
            }

            // Optional test hook to simulate user editing a note while network request was in flight
            overrideBeforeAck?.invoke()

            val newCursor = maxOf(settings.lastServerVersion, body.newCursor)

            // 1. Acknowledge uploaded revisions ONLY if localRevision == sentRevision
            sentNoteRevisions.forEach { (id, sentRev) ->
                dao.markNoteSyncedIfRevisionMatches(id, sentRev, newCursor)
            }
            sentItemRevisions.forEach { (id, sentRev) ->
                dao.markChecklistSyncedIfRevisionMatches(id, sentRev, newCursor)
            }
            sentLabelRevisions.forEach { (id, sentRev) ->
                dao.markLabelSyncedIfRevisionMatches(id, sentRev, newCursor)
            }
            sentCrossRefRevisions.forEach { (key, sentRev) ->
                dao.markCrossRefSyncedIfRevisionMatches(key.first, key.second, sentRev, newCursor)
            }

            // 2. Merge incoming server deltas per entity (item-level LWW, never clobbering dirty local edits)
            val touchedNoteIds = mutableSetOf<String>()

            body.changes.notes.forEach { dto ->
                val local = dao.getNoteById(dto.id)
                val localDirty = local != null && local.localRevision > local.syncedRevision
                if (local == null || (!localDirty && dto.updatedAt >= local.updatedAt)) {
                    val rev = maxOf(local?.localRevision ?: 1L, 1L)
                    dao.upsertNote(
                        NoteEntity(
                            id = dto.id,
                            title = dto.title,
                            content = dto.content,
                            noteType = dto.noteType,
                            colorKey = dto.colorKey,
                            isPinned = dto.isPinned,
                            sortOrder = dto.sortOrder,
                            createdAt = dto.createdAt,
                            updatedAt = dto.updatedAt,
                            trashedAt = dto.trashedAt,
                            deletedAt = dto.deletedAt,
                            localRevision = rev,
                            syncedRevision = rev,
                            serverVersion = dto.serverVersion.takeIf { it > 0L } ?: newCursor,
                            syncState = "SYNCED"
                        )
                    )
                    touchedNoteIds.add(dto.id)
                }
            }

            body.changes.checklistItems.forEach { dto ->
                val local = dao.getChecklistItemById(dto.id)
                val localDirty = local != null && local.localRevision > local.syncedRevision
                if (local == null || (!localDirty && dto.updatedAt >= local.updatedAt)) {
                    val rev = maxOf(local?.localRevision ?: 1L, 1L)
                    dao.upsertChecklistItem(
                        ChecklistItemEntity(
                            id = dto.id,
                            noteId = dto.noteId,
                            text = dto.text,
                            isChecked = dto.isChecked,
                            sortOrder = dto.sortOrder,
                            updatedAt = dto.updatedAt,
                            deletedAt = dto.deletedAt,
                            localRevision = rev,
                            syncedRevision = rev,
                            serverVersion = dto.serverVersion.takeIf { it > 0L } ?: newCursor,
                            syncState = "SYNCED"
                        )
                    )
                    touchedNoteIds.add(dto.noteId)
                }
            }

            body.changes.labels.forEach { dto ->
                val local = dao.getLabelById(dto.id)
                val localDirty = local != null && local.localRevision > local.syncedRevision
                if (local == null || (!localDirty && dto.updatedAt >= local.updatedAt)) {
                    val rev = maxOf(local?.localRevision ?: 1L, 1L)
                    dao.upsertLabel(
                        LabelEntity(
                            id = dto.id,
                            name = dto.name,
                            updatedAt = dto.updatedAt,
                            deletedAt = dto.deletedAt,
                            localRevision = rev,
                            syncedRevision = rev,
                            serverVersion = dto.serverVersion.takeIf { it > 0L } ?: newCursor,
                            syncState = "SYNCED"
                        )
                    )
                }
            }

            body.changes.noteLabels.forEach { dto ->
                val local = dao.getCrossRef(dto.noteId, dto.labelId)
                val localDirty = local != null && local.localRevision > local.syncedRevision
                if (local == null || (!localDirty && dto.updatedAt >= local.updatedAt)) {
                    val rev = maxOf(local?.localRevision ?: 1L, 1L)
                    dao.upsertCrossRef(
                        NoteLabelCrossRef(
                            noteId = dto.noteId,
                            labelId = dto.labelId,
                            updatedAt = dto.updatedAt,
                            deletedAt = dto.deletedAt,
                            localRevision = rev,
                            syncedRevision = rev,
                            serverVersion = dto.serverVersion.takeIf { it > 0L } ?: newCursor,
                            syncState = "SYNCED"
                        )
                    )
                }
            }

            touchedNoteIds.forEach { noteId ->
                dao.refreshFtsForNote(noteId)
            }

            preferences.recordSyncSuccess(newCursor)
            val pushedCount = sentNoteRevisions.size + sentItemRevisions.size +
                sentLabelRevisions.size + sentCrossRefRevisions.size
            val pulledCount = body.changes.notes.size + body.changes.checklistItems.size +
                body.changes.labels.size + body.changes.noteLabels.size

            return SyncResult.Success(
                newCursor = newCursor,
                pushedCount = pushedCount,
                pulledCount = pulledCount
            )
        } catch (e: Exception) {
            val message = e.localizedMessage ?: "Netzwerkfehler beim Sync"
            markBatchError(sentNoteRevisions, sentItemRevisions, sentLabelRevisions, sentCrossRefRevisions)
            preferences.recordSyncError(message)
            return SyncResult.Error(message)
        } finally {
            _isSyncing.value = false
        }
    }

    private suspend fun markBatchError(
        notes: Map<String, Long>,
        items: Map<String, Long>,
        labels: Map<String, Long>,
        crossRefs: Map<Pair<String, String>, Long>
    ) {
        notes.forEach { (id, rev) -> dao.markNoteErrorIfMatches(id, rev) }
        items.forEach { (id, rev) -> dao.markChecklistErrorIfMatches(id, rev) }
        labels.forEach { (id, rev) -> dao.markLabelErrorIfMatches(id, rev) }
        crossRefs.forEach { (key, rev) -> dao.markCrossRefErrorIfMatches(key.first, key.second, rev) }
    }

    private fun NoteEntity.toDto() = NoteSyncDto(
        id = id,
        title = title,
        content = content,
        noteType = noteType,
        colorKey = colorKey,
        isPinned = isPinned,
        sortOrder = sortOrder,
        createdAt = createdAt,
        updatedAt = updatedAt,
        trashedAt = trashedAt,
        deletedAt = deletedAt,
        serverVersion = serverVersion
    )

    private fun ChecklistItemEntity.toDto() = ChecklistItemSyncDto(
        id = id,
        noteId = noteId,
        text = text,
        isChecked = isChecked,
        sortOrder = sortOrder,
        updatedAt = updatedAt,
        deletedAt = deletedAt,
        serverVersion = serverVersion
    )

    private fun LabelEntity.toDto() = LabelSyncDto(
        id = id,
        name = name,
        updatedAt = updatedAt,
        deletedAt = deletedAt,
        serverVersion = serverVersion
    )

    private fun NoteLabelCrossRef.toDto() = NoteLabelCrossRefSyncDto(
        noteId = noteId,
        labelId = labelId,
        updatedAt = updatedAt,
        deletedAt = deletedAt,
        serverVersion = serverVersion
    )
}
