package com.example.data.model

enum class NoteType {
    TEXT,
    CHECKLIST;

    companion object {
        fun fromString(value: String): NoteType =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: TEXT
    }
}

enum class SyncState {
    PENDING,
    SYNCING,
    SYNCED,
    ERROR;

    companion object {
        fun fromString(value: String): SyncState =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: PENDING
    }
}

enum class NoteColorKey(val key: String) {
    PARCHMENT("parchment"),
    HONEY("honey"),
    TERRACOTTA("terracotta"),
    SAGE("sage"),
    SLATE("slate"),
    LAVENDER("lavender"),
    SAND("sand"),
    ROSE("rose");

    companion object {
        fun fromKey(key: String?): NoteColorKey =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: PARCHMENT
    }
}

enum class ViewMode {
    GRID,
    LIST;

    companion object {
        fun fromString(value: String?): ViewMode =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: GRID
    }
}

enum class NoteFilter {
    ALL,
    PINNED,
    CHECKLISTS
}
