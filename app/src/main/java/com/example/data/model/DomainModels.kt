package com.example.data.model

data class ChecklistItem(
    val id: String,
    val noteId: String,
    val text: String,
    val isChecked: Boolean,
    val sortOrder: Double,
    val updatedAt: Long,
    val localRevision: Long,
    val syncedRevision: Long,
    val syncState: SyncState
)

data class LabelItem(
    val id: String,
    val name: String,
    val updatedAt: Long,
    val localRevision: Long,
    val syncedRevision: Long,
    val syncState: SyncState
)

data class NoteItem(
    val id: String,
    val title: String,
    val content: String,
    val noteType: NoteType,
    val colorKey: NoteColorKey,
    val isPinned: Boolean,
    val sortOrder: Double,
    val createdAt: Long,
    val updatedAt: Long,
    val trashedAt: Long?,
    val localRevision: Long,
    val syncedRevision: Long,
    val serverVersion: Long,
    val syncState: SyncState,
    val checklistItems: List<ChecklistItem> = emptyList(),
    val labels: List<LabelItem> = emptyList()
) {
    val isDirty: Boolean
        get() = localRevision > syncedRevision ||
            checklistItems.any { it.localRevision > it.syncedRevision }

    val isTrashed: Boolean
        get() = trashedAt != null
}

data class SyncDashboardStats(
    val pendingNotesCount: Int = 0,
    val pendingChecklistCount: Int = 0,
    val pendingLabelsCount: Int = 0,
    val pendingCrossRefCount: Int = 0,
    val activeTombstonesCount: Int = 0
) {
    val totalPending: Int
        get() = pendingNotesCount + pendingChecklistCount + pendingLabelsCount + pendingCrossRefCount
}
