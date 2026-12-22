package com.example.data.remote

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class HealthResponse(
    val status: String,
    val protocolVersion: Int = 1
)

@JsonClass(generateAdapter = true)
data class NoteSyncDto(
    val id: String,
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
    val serverVersion: Long = 0L
)

@JsonClass(generateAdapter = true)
data class ChecklistItemSyncDto(
    val id: String,
    val noteId: String,
    val text: String,
    val isChecked: Boolean,
    val sortOrder: Double,
    val updatedAt: Long,
    val deletedAt: Long? = null,
    val serverVersion: Long = 0L
)

@JsonClass(generateAdapter = true)
data class LabelSyncDto(
    val id: String,
    val name: String,
    val updatedAt: Long,
    val deletedAt: Long? = null,
    val serverVersion: Long = 0L
)

@JsonClass(generateAdapter = true)
data class NoteLabelCrossRefSyncDto(
    val noteId: String,
    val labelId: String,
    val updatedAt: Long,
    val deletedAt: Long? = null,
    val serverVersion: Long = 0L
)

@JsonClass(generateAdapter = true)
data class SyncPayloadDto(
    val notes: List<NoteSyncDto> = emptyList(),
    val checklistItems: List<ChecklistItemSyncDto> = emptyList(),
    val labels: List<LabelSyncDto> = emptyList(),
    val noteLabels: List<NoteLabelCrossRefSyncDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class SyncRequestDto(
    val cursor: Long,
    val changes: SyncPayloadDto
)

@JsonClass(generateAdapter = true)
data class SyncResponseDto(
    val newCursor: Long,
    val appliedIds: List<String> = emptyList(),
    val changes: SyncPayloadDto = SyncPayloadDto()
)
