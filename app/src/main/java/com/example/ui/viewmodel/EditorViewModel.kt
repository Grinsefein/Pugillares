package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.LabelItem
import com.example.data.model.NoteColorKey
import com.example.data.model.NoteItem
import com.example.data.repository.NotesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class EditorUiState(
    val note: NoteItem? = null,
    val allLabels: List<LabelItem> = emptyList(),
    val titleDraft: String = "",
    val contentDraft: String = "",
    val newItemDraft: String = "",
    val checkedExpanded: Boolean = true,
    val isLoading: Boolean = true
)

class EditorViewModel(
    private val noteId: String,
    private val repository: NotesRepository
) : ViewModel() {

    private val titleDraft = MutableStateFlow<String?>(null)
    private val contentDraft = MutableStateFlow<String?>(null)
    private val newItemDraft = MutableStateFlow("")
    private val checkedExpanded = MutableStateFlow(true)

    val uiState: StateFlow<EditorUiState> = combine(
        repository.observeNoteDetail(noteId),
        repository.labelsFlow,
        titleDraft,
        contentDraft,
        combine(newItemDraft, checkedExpanded) { a, b -> a to b }
    ) { note, labels, tDraft, cDraft, pair ->
        EditorUiState(
            note = note,
            allLabels = labels,
            titleDraft = tDraft ?: note?.title.orEmpty(),
            contentDraft = cDraft ?: note?.content.orEmpty(),
            newItemDraft = pair.first,
            checkedExpanded = pair.second,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = EditorUiState()
    )

    fun onTitleChange(newTitle: String) {
        titleDraft.value = newTitle
        val currentContent = contentDraft.value ?: uiState.value.note?.content.orEmpty()
        viewModelScope.launch {
            repository.updateNoteText(noteId, newTitle, currentContent)
        }
    }

    fun onContentChange(newContent: String) {
        contentDraft.value = newContent
        val currentTitle = titleDraft.value ?: uiState.value.note?.title.orEmpty()
        viewModelScope.launch {
            repository.updateNoteText(noteId, currentTitle, newContent)
        }
    }

    fun onNewChecklistDraftChange(text: String) {
        newItemDraft.value = text
    }

    fun submitNewChecklistItem() {
        val text = newItemDraft.value.trim()
        if (text.isEmpty()) return
        newItemDraft.value = ""
        viewModelScope.launch {
            repository.addChecklistItem(noteId, text)
        }
    }

    fun updateChecklistItemText(itemId: String, text: String) {
        viewModelScope.launch {
            repository.updateChecklistItemText(itemId, text)
        }
    }

    fun toggleChecklistItemChecked(itemId: String, checked: Boolean) {
        viewModelScope.launch {
            repository.setChecklistItemChecked(itemId, checked)
        }
    }

    fun deleteChecklistItem(itemId: String) {
        viewModelScope.launch {
            repository.deleteChecklistItem(itemId)
        }
    }

    fun moveChecklistItem(itemId: String, direction: Int) {
        viewModelScope.launch {
            repository.moveChecklistItem(noteId, itemId, direction)
        }
    }

    fun toggleCheckedSection() {
        checkedExpanded.value = !checkedExpanded.value
    }

    fun togglePin() {
        val current = uiState.value.note?.isPinned ?: return
        viewModelScope.launch {
            repository.setNotesPinned(listOf(noteId), !current)
        }
    }

    fun selectColor(colorKey: NoteColorKey) {
        viewModelScope.launch {
            repository.updateNoteColor(listOf(noteId), colorKey)
        }
    }

    fun toggleLabel(labelId: String) {
        viewModelScope.launch {
            repository.toggleNoteLabel(noteId, labelId)
        }
    }

    fun createAndAttachLabel(name: String) {
        viewModelScope.launch {
            val id = repository.createLabel(name) ?: return@launch
            repository.toggleNoteLabel(noteId, id)
        }
    }

    fun toggleNoteType() {
        viewModelScope.launch {
            // Reset drafts so converted text/checklist renders immediately from Room
            contentDraft.value = null
            repository.toggleNoteType(noteId)
        }
    }

    fun duplicateNote(onDuplicated: (String) -> Unit) {
        viewModelScope.launch {
            val newId = repository.duplicateNote(noteId) ?: return@launch
            onDuplicated(newId)
        }
    }

    fun moveToTrash(onDone: () -> Unit) {
        viewModelScope.launch {
            repository.moveToTrash(listOf(noteId))
            onDone()
        }
    }

    fun restoreFromTrash() {
        viewModelScope.launch {
            repository.restoreFromTrash(listOf(noteId))
        }
    }

    fun deleteForever(onDone: () -> Unit) {
        viewModelScope.launch {
            repository.deleteForever(listOf(noteId))
            onDone()
        }
    }

    class Factory(
        private val noteId: String,
        private val repository: NotesRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return EditorViewModel(noteId, repository) as T
        }
    }
}
