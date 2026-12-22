package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.LabelItem
import com.example.data.model.NoteColorKey
import com.example.data.model.NoteFilter
import com.example.data.model.NoteItem
import com.example.data.model.NoteType
import com.example.data.model.SyncDashboardStats
import com.example.data.model.ViewMode
import com.example.data.prefs.SyncPreferences
import com.example.data.prefs.SyncSettings
import com.example.data.repository.NotesRepository
import com.example.data.sync.SyncEngine
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class NotesUiState(
    val notes: List<NoteItem> = emptyList(),
    val trashedNotes: List<NoteItem> = emptyList(),
    val labels: List<LabelItem> = emptyList(),
    val searchQuery: String = "",
    val activeFilter: NoteFilter = NoteFilter.ALL,
    val selectedLabelId: String? = null,
    val selectedNoteIds: Set<String> = emptySet(),
    val viewMode: ViewMode = ViewMode.GRID,
    val syncSettings: SyncSettings = SyncSettings(),
    val syncStats: SyncDashboardStats = SyncDashboardStats(),
    val isSyncing: Boolean = false
) {
    val isSelectionMode: Boolean
        get() = selectedNoteIds.isNotEmpty()

    val pinnedNotes: List<NoteItem>
        get() = notes.filter { it.isPinned }

    val otherNotes: List<NoteItem>
        get() = notes.filterNot { it.isPinned }
}

@OptIn(ExperimentalCoroutinesApi::class)
class NotesViewModel(
    private val repository: NotesRepository,
    private val preferences: SyncPreferences,
    private val syncEngine: SyncEngine
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _activeFilter = MutableStateFlow(NoteFilter.ALL)
    private val _selectedLabelId = MutableStateFlow<String?>(null)
    private val _selectedNoteIds = MutableStateFlow<Set<String>>(emptySet())

    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val ftsMatchIds = _searchQuery.flatMapLatest { query ->
        if (query.isBlank()) flowOf(null)
        else repository.observeSearchNoteIds(query)
    }

    private val filterGroup = combine(
        _searchQuery,
        _activeFilter,
        _selectedLabelId,
        _selectedNoteIds,
        ftsMatchIds
    ) { query, filter, labelId, selectedIds, matchedIds ->
        FilterParams(query, filter, labelId, selectedIds, matchedIds)
    }

    private val dataGroup = combine(
        repository.activeNotesFlow,
        repository.trashedNotesFlow,
        repository.labelsFlow,
        repository.syncStatsFlow,
        preferences.settingsFlow
    ) { active, trashed, labels, stats, settings ->
        DataBundle(active, trashed, labels, stats, settings)
    }

    val uiState: StateFlow<NotesUiState> = combine(
        dataGroup,
        filterGroup,
        syncEngine.isSyncing
    ) { data, filter, isSyncing ->
        val filtered = data.active.filter { note ->
            val matchesQuery = if (filter.query.isBlank()) {
                true
            } else {
                val ids = filter.matchedIds.orEmpty()
                ids.contains(note.id) || fallbackMatches(note, filter.query)
            }
            val matchesLabel = filter.labelId == null || note.labels.any { it.id == filter.labelId }
            val matchesFilter = when {
                filter.labelId != null -> true
                filter.filter == NoteFilter.ALL -> true
                filter.filter == NoteFilter.PINNED -> note.isPinned
                filter.filter == NoteFilter.CHECKLISTS -> note.noteType == NoteType.CHECKLIST
                else -> true
            }
            matchesQuery && matchesLabel && matchesFilter
        }

        NotesUiState(
            notes = filtered,
            trashedNotes = data.trashed,
            labels = data.labels,
            searchQuery = filter.query,
            activeFilter = filter.filter,
            selectedLabelId = filter.labelId,
            selectedNoteIds = filter.selectedIds.filter { id -> filtered.any { it.id == id } }.toSet(),
            viewMode = data.settings.viewMode,
            syncSettings = data.settings,
            syncStats = data.stats,
            isSyncing = isSyncing
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = NotesUiState()
    )

    private fun fallbackMatches(note: NoteItem, rawQuery: String): Boolean {
        val q = rawQuery.trim().lowercase()
        if (q.isEmpty()) return true
        return note.title.lowercase().contains(q) ||
            note.content.lowercase().contains(q) ||
            note.checklistItems.any { it.text.lowercase().contains(q) }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun selectFilter(filter: NoteFilter) {
        _selectedLabelId.value = null
        _activeFilter.value = filter
    }

    fun selectLabel(labelId: String?) {
        _selectedLabelId.value = labelId
        if (labelId != null) {
            _activeFilter.value = NoteFilter.ALL
        }
    }

    fun toggleViewMode() {
        val next = if (uiState.value.viewMode == ViewMode.GRID) ViewMode.LIST else ViewMode.GRID
        viewModelScope.launch {
            preferences.updateViewMode(next)
        }
    }

    fun toggleSelection(noteId: String) {
        val current = _selectedNoteIds.value
        _selectedNoteIds.value = if (noteId in current) current - noteId else current + noteId
    }

    fun clearSelection() {
        _selectedNoteIds.value = emptySet()
    }

    fun createNote(type: NoteType, onCreated: (String) -> Unit) {
        val activeLabelId = _selectedLabelId.value
        viewModelScope.launch {
            val id = repository.createNote(type = type)
            if (activeLabelId != null) {
                repository.toggleNoteLabel(id, activeLabelId)
            }
            onCreated(id)
        }
    }

    fun toggleSelectedPinned() {
        val ids = _selectedNoteIds.value
        if (ids.isEmpty()) return
        val anyUnpinned = uiState.value.notes.any { it.id in ids && !it.isPinned }
        viewModelScope.launch {
            repository.setNotesPinned(ids, anyUnpinned)
            clearSelection()
        }
    }

    fun updateSelectedColor(colorKey: NoteColorKey) {
        val ids = _selectedNoteIds.value
        if (ids.isEmpty()) return
        viewModelScope.launch {
            repository.updateNoteColor(ids, colorKey)
            clearSelection()
        }
    }

    fun applyLabelToSelected(labelId: String) {
        val ids = _selectedNoteIds.value
        if (ids.isEmpty()) return
        viewModelScope.launch {
            repository.applyLabelToNotes(ids, labelId)
            clearSelection()
        }
    }

    fun moveSelectedToTrash(onDone: (List<String>) -> Unit) {
        val ids = _selectedNoteIds.value.toList()
        if (ids.isEmpty()) return
        viewModelScope.launch {
            repository.moveToTrash(ids)
            clearSelection()
            onDone(ids)
        }
    }

    fun toggleChecklistItemFromCard(itemId: String, checked: Boolean) {
        viewModelScope.launch {
            repository.setChecklistItemChecked(itemId, checked)
        }
    }

    fun restoreNotes(ids: List<String>) {
        viewModelScope.launch { repository.restoreFromTrash(ids) }
    }

    fun deleteNotesForever(ids: List<String>) {
        viewModelScope.launch { repository.deleteForever(ids) }
    }

    fun emptyTrash() {
        viewModelScope.launch { repository.emptyTrash() }
    }

    fun createLabel(name: String, onCreated: (String?) -> Unit = {}) {
        viewModelScope.launch {
            val id = repository.createLabel(name)
            onCreated(id)
        }
    }

    fun renameLabel(labelId: String, newName: String) {
        viewModelScope.launch { repository.renameLabel(labelId, newName) }
    }

    fun deleteLabel(labelId: String) {
        viewModelScope.launch {
            if (_selectedLabelId.value == labelId) {
                _selectedLabelId.value = null
            }
            repository.deleteLabel(labelId)
        }
    }

    private data class FilterParams(
        val query: String,
        val filter: NoteFilter,
        val labelId: String?,
        val selectedIds: Set<String>,
        val matchedIds: Set<String>?
    )

    private data class DataBundle(
        val active: List<NoteItem>,
        val trashed: List<NoteItem>,
        val labels: List<LabelItem>,
        val stats: SyncDashboardStats,
        val settings: SyncSettings
    )

    class Factory(
        private val repository: NotesRepository,
        private val preferences: SyncPreferences,
        private val syncEngine: SyncEngine
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return NotesViewModel(repository, preferences, syncEngine) as T
        }
    }
}
