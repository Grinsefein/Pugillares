package com.example.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Fts4
import androidx.room.Index
import androidx.room.Junction
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(
    tableName = "notes",
    indices = [
        Index(value = ["trashedAt", "deletedAt"]),
        Index(value = ["isPinned", "sortOrder"]),
        Index(value = ["localRevision", "syncedRevision"]),
        Index(value = ["serverVersion"])
    ]
)
data class NoteEntity(
    @PrimaryKey val id: String,
    val title: String,
    val content: String,
    val noteType: String,
    val colorKey: String,
    val isPinned: Boolean,
    val sortOrder: Double,
    val createdAt: Long,
    val updatedAt: Long,
    val trashedAt: Long? = null,
    val deletedAt: Long? = null,
    val localRevision: Long = 1L,
    val syncedRevision: Long = 0L,
    val serverVersion: Long = 0L,
    val syncState: String = "PENDING"
)

@Entity(
    tableName = "checklist_items",
    foreignKeys = [
        ForeignKey(
            entity = NoteEntity::class,
            parentColumns = ["id"],
            childColumns = ["noteId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["noteId", "deletedAt"]),
        Index(value = ["sortOrder"]),
        Index(value = ["localRevision", "syncedRevision"])
    ]
)
data class ChecklistItemEntity(
    @PrimaryKey val id: String,
    val noteId: String,
    val text: String,
    val isChecked: Boolean,
    val sortOrder: Double,
    val updatedAt: Long,
    val deletedAt: Long? = null,
    val localRevision: Long = 1L,
    val syncedRevision: Long = 0L,
    val serverVersion: Long = 0L,
    val syncState: String = "PENDING"
)

@Entity(
    tableName = "labels",
    indices = [
        Index(value = ["deletedAt"]),
        Index(value = ["localRevision", "syncedRevision"])
    ]
)
data class LabelEntity(
    @PrimaryKey val id: String,
    val name: String,
    val updatedAt: Long,
    val deletedAt: Long? = null,
    val localRevision: Long = 1L,
    val syncedRevision: Long = 0L,
    val serverVersion: Long = 0L,
    val syncState: String = "PENDING"
)

@Entity(
    tableName = "note_label_cross_ref",
    primaryKeys = ["noteId", "labelId"],
    indices = [
        Index(value = ["noteId"]),
        Index(value = ["labelId"]),
        Index(value = ["localRevision", "syncedRevision"])
    ]
)
data class NoteLabelCrossRef(
    val noteId: String,
    val labelId: String,
    val updatedAt: Long,
    val deletedAt: Long? = null,
    val localRevision: Long = 1L,
    val syncedRevision: Long = 0L,
    val serverVersion: Long = 0L,
    val syncState: String = "PENDING"
)

/**
 * Standalone FTS4 index shadow table storing note title, body text, and aggregated
 * checklist item texts so searches like "Milch" immediately match checklists offline.
 */
@Fts4
@Entity(tableName = "note_search_fts")
data class NoteSearchFts(
    val noteId: String,
    val title: String,
    val bodyText: String,
    val checklistText: String
)

data class NoteWithRelations(
    @Embedded val note: NoteEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "noteId"
    )
    val checklistItems: List<ChecklistItemEntity>,
    @Relation(
        parentColumn = "id",
        entityColumn = "labelId"
    )
    val labelCrossRefs: List<NoteLabelCrossRef> = emptyList()
)
