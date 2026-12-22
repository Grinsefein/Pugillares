package com.example.data.repository

import android.content.Context
import com.example.data.local.ChecklistItemEntity
import com.example.data.local.LabelEntity
import com.example.data.local.NoteEntity
import com.example.data.local.NoteLabelCrossRef
import com.example.data.local.PugillaresDao
import com.example.data.model.ChecklistItem
import com.example.data.model.LabelItem
import com.example.data.model.NoteColorKey
import com.example.data.model.NoteItem
import com.example.data.model.NoteType
import com.example.data.model.SyncDashboardStats
import com.example.data.model.SyncState
import com.example.data.prefs.SyncPreferences
import com.example.data.sync.SyncEngine
import com.example.data.sync.SyncScheduler
import com.example.util.SortOrderHelper
import com.example.util.UuidV7
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

@OptIn(FlowPreview::class)
class NotesRepository(
    private val dao: PugillaresDao,
    private val preferences: SyncPreferences,
    private val syncEngine: SyncEngine,
    private val appContext: Context? = null
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val mutationPulse = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    init {
        if (appContext != null) {
            scope.launch {
                mutationPulse
                    .debounce(1500L)
                    .collect {
                        val settings = preferences.getSettings()
                        if (settings.isServerConfigured && settings.autoSyncEnabled) {
                            syncEngine.syncOnce()
                        }
                    }
            }
        }
    }

    private fun onLocalMutation() {
        mutationPulse.tryEmit(Unit)
        if (appContext != null) {
            scope.launch {
                val settings = preferences.getSettings()
                if (settings.isServerConfigured && settings.autoSyncEnabled) {
                    SyncScheduler.enqueueImmediate(appContext)
                }
            }
        }
    }

    val activeNotesFlow: Flow<List<NoteItem>> = combine(
        dao.observeActiveNotes(),
        dao.observeAllActiveChecklistItems(),
        dao.observeActiveLabels(),
        dao.observeActiveCrossRefs()
    ) { notes, items, labels, refs ->
        mapNotes(notes, items, labels, refs)
    }

    val trashedNotesFlow: Flow<List<NoteItem>> = combine(
        dao.observeTrashedNotes(),
        dao.observeAllActiveChecklistItems(),
        dao.observeActiveLabels(),
        dao.observeActiveCrossRefs()
    ) { notes, items, labels, refs ->
        mapNotes(notes, items, labels, refs)
    }

    val labelsFlow: Flow<List<LabelItem>> = dao.observeActiveLabels().map { list ->
        list.map { it.toDomain() }
    }

    val syncStatsFlow: Flow<SyncDashboardStats> = combine(
        dao.observePendingNotesCount(),
        dao.observePendingChecklistCount(),
        dao.observePendingLabelsCount(),
        dao.observePendingCrossRefsCount(),
        dao.observeActiveTombstonesCount()
    ) { notes, items, labels, refs, tombstones ->
        SyncDashboardStats(
            pendingNotesCount = notes,
            pendingChecklistCount = items,
            pendingLabelsCount = labels,
            pendingCrossRefCount = refs,
            activeTombstonesCount = tombstones
        )
    }

    fun observeNoteDetail(noteId: String): Flow<NoteItem?> = combine(
        dao.observeNoteById(noteId),
        dao.observeChecklistItemsForNote(noteId),
        dao.observeActiveLabels(),
        dao.observeActiveCrossRefs()
    ) { note, items, labels, refs ->
        note?.let { mapNotes(listOf(it), items, labels, refs).firstOrNull() }
    }

    fun observeSearchNoteIds(rawQuery: String): Flow<Set<String>> {
        val ftsQuery = buildFtsPrefixQuery(rawQuery) ?: return flowOf(emptySet())
        return dao.searchNoteIdsFts(ftsQuery).map { it.toSet() }
    }

    suspend fun searchNoteIdsOnce(rawQuery: String): Set<String> {
        val ftsQuery = buildFtsPrefixQuery(rawQuery) ?: return emptySet()
        return dao.searchNoteIdsFtsOnce(ftsQuery).toSet()
    }

    // ----- Note CRUD -----

    suspend fun createNote(
        type: NoteType,
        title: String = "",
        content: String = "",
        colorKey: NoteColorKey = NoteColorKey.PARCHMENT,
        isPinned: Boolean = false
    ): String {
        val now = System.currentTimeMillis()
        val id = UuidV7.generate(now)
        val minOrder = dao.getMinNoteSortOrder(isPinned)
        val newOrder = SortOrderHelper.between(null, minOrder) ?: SortOrderHelper.STEP
        val entity = NoteEntity(
            id = id,
            title = title,
            content = content,
            noteType = type.name,
            colorKey = colorKey.key,
            isPinned = isPinned,
            sortOrder = newOrder,
            createdAt = now,
            updatedAt = now,
            localRevision = 1L,
            syncedRevision = 0L,
            serverVersion = 0L,
            syncState = SyncState.PENDING.name
        )
        dao.upsertNote(entity)
        dao.refreshFtsForNote(id)
        onLocalMutation()
        return id
    }

    suspend fun updateNoteText(noteId: String, title: String, content: String) {
        val existing = dao.getNoteById(noteId) ?: return
        if (existing.title == title && existing.content == content) return
        val updated = existing.copy(
            title = title,
            content = content,
            updatedAt = System.currentTimeMillis(),
            localRevision = existing.localRevision + 1L,
            syncState = SyncState.PENDING.name
        )
        dao.upsertNote(updated)
        dao.refreshFtsForNote(noteId)
        onLocalMutation()
    }

    suspend fun updateNoteColor(noteIds: Collection<String>, colorKey: NoteColorKey) {
        val now = System.currentTimeMillis()
        noteIds.forEach { id ->
            val existing = dao.getNoteById(id) ?: return@forEach
            if (existing.colorKey == colorKey.key) return@forEach
            dao.upsertNote(
                existing.copy(
                    colorKey = colorKey.key,
                    updatedAt = now,
                    localRevision = existing.localRevision + 1L,
                    syncState = SyncState.PENDING.name
                )
            )
        }
        onLocalMutation()
    }

    suspend fun setNotesPinned(noteIds: Collection<String>, pinned: Boolean) {
        val now = System.currentTimeMillis()
        var minOrder = dao.getMinNoteSortOrder(pinned)
        noteIds.forEach { id ->
            val existing = dao.getNoteById(id) ?: return@forEach
            if (existing.isPinned == pinned) return@forEach
            val newOrder = SortOrderHelper.between(null, minOrder) ?: SortOrderHelper.STEP
            minOrder = newOrder
            dao.upsertNote(
                existing.copy(
                    isPinned = pinned,
                    sortOrder = newOrder,
                    updatedAt = now,
                    localRevision = existing.localRevision + 1L,
                    syncState = SyncState.PENDING.name
                )
            )
        }
        onLocalMutation()
    }

    suspend fun toggleNoteType(noteId: String) {
        val existing = dao.getNoteById(noteId) ?: return
        val now = System.currentTimeMillis()
        if (NoteType.fromString(existing.noteType) == NoteType.TEXT) {
            val lines = existing.content
                .lines()
                .map { it.trim() }
                .filter { it.isNotEmpty() }
            lines.forEachIndexed { index, line ->
                val itemId = UuidV7.generate(now + index)
                dao.upsertChecklistItem(
                    ChecklistItemEntity(
                        id = itemId,
                        noteId = noteId,
                        text = line,
                        isChecked = false,
                        sortOrder = (index + 1) * SortOrderHelper.STEP,
                        updatedAt = now,
                        localRevision = 1L,
                        syncedRevision = 0L,
                        syncState = SyncState.PENDING.name
                    )
                )
            }
            dao.upsertNote(
                existing.copy(
                    content = "",
                    noteType = NoteType.CHECKLIST.name,
                    updatedAt = now,
                    localRevision = existing.localRevision + 1L,
                    syncState = SyncState.PENDING.name
                )
            )
        } else {
            val activeItems = dao.getActiveChecklistItems(noteId)
            val combinedText = activeItems.joinToString("\n") { it.text }
            activeItems.forEach { item ->
                dao.upsertChecklistItem(
                    item.copy(
                        deletedAt = now,
                        updatedAt = now,
                        localRevision = item.localRevision + 1L,
                        syncState = SyncState.PENDING.name
                    )
                )
            }
            dao.upsertNote(
                existing.copy(
                    content = combinedText,
                    noteType = NoteType.TEXT.name,
                    updatedAt = now,
                    localRevision = existing.localRevision + 1L,
                    syncState = SyncState.PENDING.name
                )
            )
        }
        dao.refreshFtsForNote(noteId)
        onLocalMutation()
    }

    suspend fun duplicateNote(noteId: String): String? {
        val source = dao.getNoteById(noteId) ?: return null
        val now = System.currentTimeMillis()
        val newId = UuidV7.generate(now)
        val minOrder = dao.getMinNoteSortOrder(source.isPinned)
        val newOrder = SortOrderHelper.between(null, minOrder) ?: SortOrderHelper.STEP
        dao.upsertNote(
            NoteEntity(
                id = newId,
                title = source.title,
                content = source.content,
                noteType = source.noteType,
                colorKey = source.colorKey,
                isPinned = source.isPinned,
                sortOrder = newOrder,
                createdAt = now,
                updatedAt = now,
                localRevision = 1L,
                syncedRevision = 0L,
                syncState = SyncState.PENDING.name
            )
        )
        dao.getActiveChecklistItems(noteId).forEachIndexed { idx, item ->
            dao.upsertChecklistItem(
                ChecklistItemEntity(
                    id = UuidV7.generate(now + idx + 1),
                    noteId = newId,
                    text = item.text,
                    isChecked = item.isChecked,
                    sortOrder = (idx + 1) * SortOrderHelper.STEP,
                    updatedAt = now,
                    localRevision = 1L,
                    syncedRevision = 0L,
                    syncState = SyncState.PENDING.name
                )
            )
        }
        dao.getActiveCrossRefsForNote(noteId).forEach { ref ->
            dao.upsertCrossRef(
                NoteLabelCrossRef(
                    noteId = newId,
                    labelId = ref.labelId,
                    updatedAt = now,
                    localRevision = 1L,
                    syncedRevision = 0L,
                    syncState = SyncState.PENDING.name
                )
            )
        }
        dao.refreshFtsForNote(newId)
        onLocalMutation()
        return newId
    }

    // ----- Trash vs Tombstone -----

    suspend fun moveToTrash(noteIds: Collection<String>) {
        val now = System.currentTimeMillis()
        noteIds.forEach { id ->
            val existing = dao.getNoteById(id) ?: return@forEach
            dao.upsertNote(
                existing.copy(
                    isPinned = false,
                    trashedAt = now,
                    updatedAt = now,
                    localRevision = existing.localRevision + 1L,
                    syncState = SyncState.PENDING.name
                )
            )
            dao.refreshFtsForNote(id)
        }
        onLocalMutation()
    }

    suspend fun restoreFromTrash(noteIds: Collection<String>) {
        val now = System.currentTimeMillis()
        noteIds.forEach { id ->
            val existing = dao.getNoteById(id) ?: return@forEach
            dao.upsertNote(
                existing.copy(
                    trashedAt = null,
                    updatedAt = now,
                    localRevision = existing.localRevision + 1L,
                    syncState = SyncState.PENDING.name
                )
            )
            dao.refreshFtsForNote(id)
        }
        onLocalMutation()
    }

    suspend fun deleteForever(noteIds: Collection<String>) {
        val now = System.currentTimeMillis()
        noteIds.forEach { id ->
            val existing = dao.getNoteById(id) ?: return@forEach
            // Tombstone (deletedAt != null) stays in DB for POST /sync so other offline devices delete it
            dao.upsertNote(
                existing.copy(
                    deletedAt = now,
                    updatedAt = now,
                    localRevision = existing.localRevision + 1L,
                    syncState = SyncState.PENDING.name
                )
            )
            dao.getActiveChecklistItems(id).forEach { item ->
                dao.upsertChecklistItem(
                    item.copy(
                        deletedAt = now,
                        updatedAt = now,
                        localRevision = item.localRevision + 1L,
                        syncState = SyncState.PENDING.name
                    )
                )
            }
            dao.getActiveCrossRefsForNote(id).forEach { ref ->
                dao.upsertCrossRef(
                    ref.copy(
                        deletedAt = now,
                        updatedAt = now,
                        localRevision = ref.localRevision + 1L,
                        syncState = SyncState.PENDING.name
                    )
                )
            }
            dao.deleteFtsForNote(id)
        }
        onLocalMutation()
    }

    suspend fun emptyTrash() {
        val trashedIds = dao.getTrashedNotesOnce().map { it.id }
        if (trashedIds.isNotEmpty()) {
            deleteForever(trashedIds)
        }
    }

    // ----- Checklist Item Operations (Item-level Sync & Double SortOrder) -----

    suspend fun addChecklistItem(noteId: String, text: String): String {
        val now = System.currentTimeMillis()
        val id = UuidV7.generate(now)
        val maxOrder = dao.getMaxChecklistSortOrder(noteId)
        val newOrder = SortOrderHelper.between(maxOrder, null) ?: SortOrderHelper.STEP
        dao.upsertChecklistItem(
            ChecklistItemEntity(
                id = id,
                noteId = noteId,
                text = text,
                isChecked = false,
                sortOrder = newOrder,
                updatedAt = now,
                localRevision = 1L,
                syncedRevision = 0L,
                syncState = SyncState.PENDING.name
            )
        )
        dao.refreshFtsForNote(noteId)
        onLocalMutation()
        return id
    }

    suspend fun updateChecklistItemText(itemId: String, text: String) {
        val existing = dao.getChecklistItemById(itemId) ?: return
        if (existing.text == text) return
        dao.upsertChecklistItem(
            existing.copy(
                text = text,
                updatedAt = System.currentTimeMillis(),
                localRevision = existing.localRevision + 1L,
                syncState = SyncState.PENDING.name
            )
        )
        dao.refreshFtsForNote(existing.noteId)
        onLocalMutation()
    }

    suspend fun setChecklistItemChecked(itemId: String, checked: Boolean) {
        val existing = dao.getChecklistItemById(itemId) ?: return
        if (existing.isChecked == checked) return
        dao.upsertChecklistItem(
            existing.copy(
                isChecked = checked,
                updatedAt = System.currentTimeMillis(),
                localRevision = existing.localRevision + 1L,
                syncState = SyncState.PENDING.name
            )
        )
        onLocalMutation()
    }

    suspend fun deleteChecklistItem(itemId: String) {
        val existing = dao.getChecklistItemById(itemId) ?: return
        val now = System.currentTimeMillis()
        // Tombstone at item level so offline deletion syncs cleanly
        dao.upsertChecklistItem(
            existing.copy(
                deletedAt = now,
                updatedAt = now,
                localRevision = existing.localRevision + 1L,
                syncState = SyncState.PENDING.name
            )
        )
        dao.refreshFtsForNote(existing.noteId)
        onLocalMutation()
    }

    suspend fun moveChecklistItem(noteId: String, itemId: String, direction: Int) {
        val items = dao.getActiveChecklistItems(noteId)
        val item = items.firstOrNull { it.id == itemId } ?: return
        val sameBucket = items.filter { it.isChecked == item.isChecked }
        val fromIdx = sameBucket.indexOfFirst { it.id == itemId }
        val toIdx = fromIdx + direction
        if (fromIdx == -1 || toIdx !in sameBucket.indices) return

        val updates = SortOrderHelper.computeMove(
            items = sameBucket,
            fromIndex = fromIdx,
            toIndex = toIdx,
            orderOf = { it.sortOrder }
        )
        val now = System.currentTimeMillis()
        updates.forEach { (target, newOrder) ->
            dao.upsertChecklistItem(
                target.copy(
                    sortOrder = newOrder,
                    updatedAt = now,
                    localRevision = target.localRevision + 1L,
                    syncState = SyncState.PENDING.name
                )
            )
        }
        onLocalMutation()
    }

    // ----- Labels & Cross-Refs -----

    suspend fun createLabel(name: String): String? {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return null
        val existing = dao.findActiveLabelByName(trimmed)
        if (existing != null) return existing.id

        val now = System.currentTimeMillis()
        val id = UuidV7.generate(now)
        dao.upsertLabel(
            LabelEntity(
                id = id,
                name = trimmed,
                updatedAt = now,
                localRevision = 1L,
                syncedRevision = 0L,
                syncState = SyncState.PENDING.name
            )
        )
        onLocalMutation()
        return id
    }

    suspend fun renameLabel(labelId: String, newName: String) {
        val trimmed = newName.trim()
        if (trimmed.isEmpty()) return
        val existing = dao.getLabelById(labelId) ?: return
        if (existing.name == trimmed) return
        dao.upsertLabel(
            existing.copy(
                name = trimmed,
                updatedAt = System.currentTimeMillis(),
                localRevision = existing.localRevision + 1L,
                syncState = SyncState.PENDING.name
            )
        )
        onLocalMutation()
    }

    suspend fun deleteLabel(labelId: String) {
        val existing = dao.getLabelById(labelId) ?: return
        val now = System.currentTimeMillis()
        dao.upsertLabel(
            existing.copy(
                deletedAt = now,
                updatedAt = now,
                localRevision = existing.localRevision + 1L,
                syncState = SyncState.PENDING.name
            )
        )
        dao.getActiveCrossRefsForLabel(labelId).forEach { ref ->
            dao.upsertCrossRef(
                ref.copy(
                    deletedAt = now,
                    updatedAt = now,
                    localRevision = ref.localRevision + 1L,
                    syncState = SyncState.PENDING.name
                )
            )
        }
        onLocalMutation()
    }

    suspend fun toggleNoteLabel(noteId: String, labelId: String) {
        val now = System.currentTimeMillis()
        val existing = dao.getCrossRef(noteId, labelId)
        val updated = if (existing == null) {
            NoteLabelCrossRef(
                noteId = noteId,
                labelId = labelId,
                updatedAt = now,
                deletedAt = null,
                localRevision = 1L,
                syncedRevision = 0L,
                syncState = SyncState.PENDING.name
            )
        } else if (existing.deletedAt == null) {
            existing.copy(
                deletedAt = now,
                updatedAt = now,
                localRevision = existing.localRevision + 1L,
                syncState = SyncState.PENDING.name
            )
        } else {
            existing.copy(
                deletedAt = null,
                updatedAt = now,
                localRevision = existing.localRevision + 1L,
                syncState = SyncState.PENDING.name
            )
        }
        dao.upsertCrossRef(updated)
        onLocalMutation()
    }

    suspend fun applyLabelToNotes(noteIds: Collection<String>, labelId: String) {
        val now = System.currentTimeMillis()
        noteIds.forEach { noteId ->
            val existing = dao.getCrossRef(noteId, labelId)
            if (existing == null) {
                dao.upsertCrossRef(
                    NoteLabelCrossRef(
                        noteId = noteId,
                        labelId = labelId,
                        updatedAt = now,
                        deletedAt = null,
                        localRevision = 1L,
                        syncedRevision = 0L,
                        syncState = SyncState.PENDING.name
                    )
                )
            } else if (existing.deletedAt != null) {
                dao.upsertCrossRef(
                    existing.copy(
                        deletedAt = null,
                        updatedAt = now,
                        localRevision = existing.localRevision + 1L,
                        syncState = SyncState.PENDING.name
                    )
                )
            }
        }
        onLocalMutation()
    }

    // ----- Seed Demo Notes -----

    suspend fun seedDemoNotesIfNeeded() {
        val settings = preferences.getSettings()
        if (settings.hasSeededDemo) return
        if (dao.countNonDeletedNotes() > 0) {
            preferences.markDemoSeeded()
            return
        }
        insertDemoNotes()
        preferences.markDemoSeeded()
    }

    suspend fun insertDemoNotes() {
        val ideeLabel = createLabel("Ideen")
        val einkaufLabel = createLabel("Einkauf")
        val projektLabel = createLabel("Projekt")

        val note1 = createNote(
            type = NoteType.CHECKLIST,
            title = "Wochenmarkt & Einkauf",
            colorKey = NoteColorKey.SAGE,
            isPinned = true
        )
        addChecklistItem(note1, "Frische Milch (1,5 L)")
        addChecklistItem(note1, "Sauerteigbrot vom Bäcker")
        addChecklistItem(note1, "Olivenöl & Rosmarin")
        val checkedTomatoes = addChecklistItem(note1, "Strauchtomaten")
        setChecklistItemChecked(checkedTomatoes, true)
        einkaufLabel?.let { toggleNoteLabel(note1, it) }

        val note2 = createNote(
            type = NoteType.TEXT,
            title = "Willkommen bei Pugillares",
            content = "Deine digitale Wachstafel arbeitet 100 % offline-first.\n\n" +
                "• Jede Änderung erhöht localRevision – kein verlorener Text beim Sync.\n" +
                "• Papierkorb (trashedAt) und Tombstone (deletedAt) sind sauber getrennt.\n" +
                "• Tippe in der Suche auf „Milch“ — auch Checklisten werden über FTS durchsucht.",
            colorKey = NoteColorKey.HONEY,
            isPinned = true
        )
        projektLabel?.let { toggleNoteLabel(note2, it) }

        val note3 = createNote(
            type = NoteType.CHECKLIST,
            title = "Self-Hosted Sync Checkliste",
            colorKey = NoteColorKey.SLATE,
            isPinned = false
        )
        addChecklistItem(note3, "Ktor + Postgres 18/19 Container starten")
        addChecklistItem(note3, "POST /sync mit serverVersion-Cursor testen")
        addChecklistItem(note3, "Server-URL in Sync & Server hinterlegen")
        projektLabel?.let { toggleNoteLabel(note3, it) }

        val note4 = createNote(
            type = NoteType.TEXT,
            title = "Buchidee: Stille Werkzeuge",
            content = "Warum ruhige, fokussierte Software länger lebt als überladene Cloud-Suiten.\n" +
                "Kapitel 1: Die Tugend der Wachstafel — schreiben, ordnen, weiterziehen.",
            colorKey = NoteColorKey.TERRACOTTA,
            isPinned = false
        )
        ideeLabel?.let { toggleNoteLabel(note4, it) }
    }

    // ----- Mapping & FTS Helper -----

    private fun mapNotes(
        notes: List<NoteEntity>,
        allItems: List<ChecklistItemEntity>,
        allLabels: List<LabelEntity>,
        allRefs: List<NoteLabelCrossRef>
    ): List<NoteItem> {
        val itemsByNote = allItems.groupBy { it.noteId }
        val labelsById = allLabels.associateBy { it.id }
        val refsByNote = allRefs.groupBy { it.noteId }

        return notes.map { note ->
            val items = itemsByNote[note.id]
                .orEmpty()
                .sortedWith(compareBy<ChecklistItemEntity> { it.isChecked }.thenBy { it.sortOrder }.thenBy { it.updatedAt })
                .map { it.toDomain() }
            val noteLabels = refsByNote[note.id]
                .orEmpty()
                .mapNotNull { labelsById[it.labelId]?.toDomain() }
                .sortedBy { it.name.lowercase() }

            NoteItem(
                id = note.id,
                title = note.title,
                content = note.content,
                noteType = NoteType.fromString(note.noteType),
                colorKey = NoteColorKey.fromKey(note.colorKey),
                isPinned = note.isPinned,
                sortOrder = note.sortOrder,
                createdAt = note.createdAt,
                updatedAt = note.updatedAt,
                trashedAt = note.trashedAt,
                localRevision = note.localRevision,
                syncedRevision = note.syncedRevision,
                serverVersion = note.serverVersion,
                syncState = SyncState.fromString(note.syncState),
                checklistItems = items,
                labels = noteLabels
            )
        }
    }

    private fun ChecklistItemEntity.toDomain() = ChecklistItem(
        id = id,
        noteId = noteId,
        text = text,
        isChecked = isChecked,
        sortOrder = sortOrder,
        updatedAt = updatedAt,
        localRevision = localRevision,
        syncedRevision = syncedRevision,
        syncState = SyncState.fromString(syncState)
    )

    private fun LabelEntity.toDomain() = LabelItem(
        id = id,
        name = name,
        updatedAt = updatedAt,
        localRevision = localRevision,
        syncedRevision = syncedRevision,
        syncState = SyncState.fromString(syncState)
    )

    companion object {
        /**
         * Sanitizes free-text user queries into safe SQLite FTS4 prefix match queries.
         */
        fun buildFtsPrefixQuery(raw: String): String? {
            val tokens = raw
                .trim()
                .split(Regex("\\s+"))
                .map { token -> token.replace(Regex("[^\\p{L}\\p{N}]"), "") }
                .filter { it.isNotEmpty() }
            if (tokens.isEmpty()) return null
            return tokens.joinToString(" ") { "$it*" }
        }
    }
}
