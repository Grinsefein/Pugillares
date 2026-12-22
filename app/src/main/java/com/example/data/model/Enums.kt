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

enum class SortMode {
    MANUAL,
    UPDATED_DESC
}

enum class NotePalettePreset(val key: String) {
    CLASSIC("classic"),
    BOTANICAL("botanical"),
    WARM_PAPER("warm_paper"),
    COASTAL("coastal"),
    MONO("mono");

    companion object {
        fun fromKey(key: String?): NotePalettePreset =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: CLASSIC
    }
}
