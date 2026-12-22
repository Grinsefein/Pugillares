package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface PugillaresDao {

    // ----- Reactive Reads (UI) -----

    @Query("SELECT * FROM notes WHERE trashedAt IS NULL AND deletedAt IS NULL ORDER BY isPinned DESC, sortOrder ASC, updatedAt DESC")
    fun observeActiveNotes(): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE trashedAt IS NOT NULL AND deletedAt IS NULL ORDER BY trashedAt DESC")
    fun observeTrashedNotes(): Flow<List<NoteEntity>>

    @Query("SELECT * FROM checklist_items WHERE deletedAt IS NULL ORDER BY sortOrder ASC, updatedAt ASC")
    fun observeAllActiveChecklistItems(): Flow<List<ChecklistItemEntity>>

    @Query("SELECT * FROM checklist_items WHERE noteId = :noteId AND deletedAt IS NULL ORDER BY sortOrder ASC, updatedAt ASC")
    fun observeChecklistItemsForNote(noteId: String): Flow<List<ChecklistItemEntity>>

    @Query("SELECT * FROM labels WHERE deletedAt IS NULL ORDER BY name COLLATE NOCASE ASC")
    fun observeActiveLabels(): Flow<List<LabelEntity>>

    @Query("SELECT * FROM note_label_cross_ref WHERE deletedAt IS NULL")
    fun observeActiveCrossRefs(): Flow<List<NoteLabelCrossRef>>

    @Query("SELECT * FROM notes WHERE id = :noteId AND deletedAt IS NULL LIMIT 1")
    fun observeNoteById(noteId: String): Flow<NoteEntity?>

    @Query("SELECT noteId FROM note_search_fts WHERE note_search_fts MATCH :ftsQuery")
    fun searchNoteIdsFts(ftsQuery: String): Flow<List<String>>

    @Query("SELECT noteId FROM note_search_fts WHERE note_search_fts MATCH :ftsQuery")
    suspend fun searchNoteIdsFtsOnce(ftsQuery: String): List<String>

    // ----- Sync Dashboard Counters -----

    @Query("SELECT COUNT(*) FROM notes WHERE localRevision > syncedRevision")
    fun observePendingNotesCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM checklist_items WHERE localRevision > syncedRevision")
    fun observePendingChecklistCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM labels WHERE localRevision > syncedRevision")
    fun observePendingLabelsCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM note_label_cross_ref WHERE localRevision > syncedRevision")
    fun observePendingCrossRefsCount(): Flow<Int>

    @Query(
        "SELECT " +
            "(SELECT COUNT(*) FROM notes WHERE deletedAt IS NOT NULL) + " +
            "(SELECT COUNT(*) FROM checklist_items WHERE deletedAt IS NOT NULL) + " +
            "(SELECT COUNT(*) FROM labels WHERE deletedAt IS NOT NULL)"
    )
    fun observeActiveTombstonesCount(): Flow<Int>

    // ----- Direct Lookups -----

    @Query("SELECT * FROM notes WHERE id = :noteId LIMIT 1")
    suspend fun getNoteById(noteId: String): NoteEntity?

    @Query("SELECT * FROM checklist_items WHERE id = :itemId LIMIT 1")
    suspend fun getChecklistItemById(itemId: String): ChecklistItemEntity?

    @Query("SELECT * FROM checklist_items WHERE noteId = :noteId AND deletedAt IS NULL ORDER BY sortOrder ASC, updatedAt ASC")
    suspend fun getActiveChecklistItems(noteId: String): List<ChecklistItemEntity>

    @Query("SELECT * FROM labels WHERE id = :labelId LIMIT 1")
    suspend fun getLabelById(labelId: String): LabelEntity?

    @Query("SELECT * FROM labels WHERE LOWER(name) = LOWER(:name) AND deletedAt IS NULL LIMIT 1")
    suspend fun findActiveLabelByName(name: String): LabelEntity?

    @Query("SELECT * FROM note_label_cross_ref WHERE noteId = :noteId AND labelId = :labelId LIMIT 1")
    suspend fun getCrossRef(noteId: String, labelId: String): NoteLabelCrossRef?

    @Query("SELECT * FROM note_label_cross_ref WHERE noteId = :noteId AND deletedAt IS NULL")
    suspend fun getActiveCrossRefsForNote(noteId: String): List<NoteLabelCrossRef>

    @Query("SELECT * FROM note_label_cross_ref WHERE labelId = :labelId AND deletedAt IS NULL")
    suspend fun getActiveCrossRefsForLabel(labelId: String): List<NoteLabelCrossRef>

    @Query("SELECT MIN(sortOrder) FROM notes WHERE isPinned = :isPinned AND trashedAt IS NULL AND deletedAt IS NULL")
    suspend fun getMinNoteSortOrder(isPinned: Boolean): Double?

    @Query("SELECT MAX(sortOrder) FROM checklist_items WHERE noteId = :noteId AND deletedAt IS NULL")
    suspend fun getMaxChecklistSortOrder(noteId: String): Double?

    @Query("SELECT COUNT(*) FROM notes WHERE deletedAt IS NULL")
    suspend fun countNonDeletedNotes(): Int

    // ----- Pending Outbox Queries (Sync) -----

    @Query("SELECT * FROM notes WHERE localRevision > syncedRevision")
    suspend fun getPendingNotes(): List<NoteEntity>

    @Query("SELECT * FROM checklist_items WHERE localRevision > syncedRevision")
    suspend fun getPendingChecklistItems(): List<ChecklistItemEntity>

    @Query("SELECT * FROM labels WHERE localRevision > syncedRevision")
    suspend fun getPendingLabels(): List<LabelEntity>

    @Query("SELECT * FROM note_label_cross_ref WHERE localRevision > syncedRevision")
    suspend fun getPendingCrossRefs(): List<NoteLabelCrossRef>

    // ----- Writes (@Upsert avoids DELETE+INSERT cascade wipe on foreign keys!) -----

    @Upsert
    suspend fun upsertNote(note: NoteEntity)

    @Upsert
    suspend fun upsertChecklistItem(item: ChecklistItemEntity)

    @Upsert
    suspend fun upsertChecklistItems(items: List<ChecklistItemEntity>)

    @Upsert
    suspend fun upsertLabel(label: LabelEntity)

    @Upsert
    suspend fun upsertCrossRef(crossRef: NoteLabelCrossRef)

    // ----- FTS4 Index Management -----

    @Query("DELETE FROM note_search_fts WHERE noteId = :noteId")
    suspend fun deleteFtsForNote(noteId: String)

    @Insert
    suspend fun insertFts(entry: NoteSearchFts)

    @Query("DELETE FROM note_search_fts")
    suspend fun clearFts()

    @Transaction
    suspend fun refreshFtsForNote(noteId: String) {
        deleteFtsForNote(noteId)
        val note = getNoteById(noteId) ?: return
        if (note.deletedAt != null || note.trashedAt != null) return
        val checklistText = getActiveChecklistItems(noteId).joinToString(" ") { it.text }
        insertFts(
            NoteSearchFts(
                noteId = note.id,
                title = note.title,
                bodyText = note.content,
                checklistText = checklistText
            )
        )
    }

    // ----- Revision-Guarded Sync State Updates (Race-Condition Fix!) -----

    @Query("UPDATE notes SET syncState = :state WHERE id = :id AND localRevision = :sentRevision")
    suspend fun updateNoteSyncStateIfMatches(id: String, sentRevision: Long, state: String)

    @Query(
        "UPDATE notes SET syncedRevision = :sentRevision, serverVersion = :serverVersion, syncState = 'SYNCED' " +
            "WHERE id = :id AND localRevision = :sentRevision"
    )
    suspend fun markNoteSyncedIfRevisionMatches(id: String, sentRevision: Long, serverVersion: Long): Int

    @Query(
        "UPDATE checklist_items SET syncedRevision = :sentRevision, serverVersion = :serverVersion, syncState = 'SYNCED' " +
            "WHERE id = :id AND localRevision = :sentRevision"
    )
    suspend fun markChecklistSyncedIfRevisionMatches(id: String, sentRevision: Long, serverVersion: Long): Int

    @Query(
        "UPDATE labels SET syncedRevision = :sentRevision, serverVersion = :serverVersion, syncState = 'SYNCED' " +
            "WHERE id = :id AND localRevision = :sentRevision"
    )
    suspend fun markLabelSyncedIfRevisionMatches(id: String, sentRevision: Long, serverVersion: Long): Int

    @Query(
        "UPDATE note_label_cross_ref SET syncedRevision = :sentRevision, serverVersion = :serverVersion, syncState = 'SYNCED' " +
            "WHERE noteId = :noteId AND labelId = :labelId AND localRevision = :sentRevision"
    )
    suspend fun markCrossRefSyncedIfRevisionMatches(
        noteId: String,
        labelId: String,
        sentRevision: Long,
        serverVersion: Long
    ): Int

    @Query("UPDATE notes SET syncState = 'ERROR' WHERE id = :id AND localRevision = :sentRevision")
    suspend fun markNoteErrorIfMatches(id: String, sentRevision: Long)

    @Query("UPDATE checklist_items SET syncState = 'ERROR' WHERE id = :id AND localRevision = :sentRevision")
    suspend fun markChecklistErrorIfMatches(id: String, sentRevision: Long)

    @Query("UPDATE labels SET syncState = 'ERROR' WHERE id = :id AND localRevision = :sentRevision")
    suspend fun markLabelErrorIfMatches(id: String, sentRevision: Long)

    @Query("UPDATE note_label_cross_ref SET syncState = 'ERROR' WHERE noteId = :noteId AND labelId = :labelId AND localRevision = :sentRevision")
    suspend fun markCrossRefErrorIfMatches(noteId: String, labelId: String, sentRevision: Long)

    @Query("SELECT * FROM notes WHERE trashedAt IS NOT NULL AND deletedAt IS NULL")
    suspend fun getTrashedNotesOnce(): List<NoteEntity>
}
