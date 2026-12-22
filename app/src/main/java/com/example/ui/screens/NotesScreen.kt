package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.items as staggeredItems
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.CloudQueue
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Label
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material.icons.outlined.SyncProblem
import androidx.compose.material.icons.outlined.ViewAgenda
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.NoteFilter
import com.example.data.model.NoteItem
import com.example.data.model.NoteType
import com.example.data.model.ViewMode
import com.example.ui.components.ColorPickerSheet
import com.example.ui.components.LabelAssignSheet
import com.example.ui.components.NoteCard
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.viewmodel.NotesUiState

@Composable
fun NotesScreen(
    uiState: NotesUiState,
    onOpenDrawer: () -> Unit,
    onOpenSync: () -> Unit,
    onOpenNote: (String) -> Unit,
    onCreateNote: (NoteType) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSelectFilter: (NoteFilter) -> Unit,
    onSelectLabel: (String?) -> Unit,
    onToggleViewMode: () -> Unit,
    onToggleSelection: (String) -> Unit,
    onClearSelection: () -> Unit,
    onToggleSelectedPinned: () -> Unit,
    onColorSelected: (com.example.data.model.NoteColorKey) -> Unit,
    onApplyLabelToSelected: (String) -> Unit,
    onCreateLabelAndApply: (String) -> Unit,
    onTrashSelected: () -> Unit,
    onToggleChecklistItem: (itemId: String, checked: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var fabMenuExpanded by remember { mutableStateOf(false) }
    var showColorSheet by remember { mutableStateOf(false) }
    var showLabelSheet by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar: Contextual Selection Bar OR Floating Search Pill + Brand header
            if (uiState.isSelectionMode) {
                SelectionTopBar(
                    selectedCount = uiState.selectedNoteIds.size,
                    onClear = onClearSelection,
                    onPin = onToggleSelectedPinned,
                    onColor = { showColorSheet = true },
                    onLabel = { showLabelSheet = true },
                    onTrash = onTrashSelected
                )
            } else {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 840.dp)
                        .padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    SyncStatusPill(
                        uiState = uiState,
                        onClick = onOpenSync
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                SearchBarPill(
                    query = uiState.searchQuery,
                    viewMode = uiState.viewMode,
                    onOpenDrawer = onOpenDrawer,
                    onQueryChange = onSearchQueryChange,
                    onToggleViewMode = onToggleViewMode,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 840.dp)
                        .padding(horizontal = 16.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                FilterChipsRow(
                    uiState = uiState,
                    onSelectFilter = onSelectFilter,
                    onSelectLabel = onSelectLabel,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 840.dp)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Main content area
            if (uiState.notes.isEmpty()) {
                EmptyNotesState(
                    hasQuery = uiState.searchQuery.isNotBlank(),
                    hasLabelFilter = uiState.selectedLabelId != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
            } else if (uiState.viewMode == ViewMode.GRID) {
                NotesStaggeredGrid(
                    pinned = uiState.pinnedNotes,
                    others = uiState.otherNotes,
                    selectedIds = uiState.selectedNoteIds,
                    isSelectionMode = uiState.isSelectionMode,
                    onOpenNote = onOpenNote,
                    onToggleSelection = onToggleSelection,
                    onToggleChecklistItem = onToggleChecklistItem,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
            } else {
                NotesLinearList(
                    pinned = uiState.pinnedNotes,
                    others = uiState.otherNotes,
                    selectedIds = uiState.selectedNoteIds,
                    isSelectionMode = uiState.isSelectionMode,
                    onOpenNote = onOpenNote,
                    onToggleSelection = onToggleSelection,
                    onToggleChecklistItem = onToggleChecklistItem,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
            }
        }

        // Scrim when FAB menu is open
        AnimatedVisibility(
            visible = fabMenuExpanded && !uiState.isSelectionMode,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.25f))
                    .clickable { fabMenuExpanded = false }
            )
        }

        // Expressive Expandable FAB Menu (Checklist / Text Note)
        if (!uiState.isSelectionMode) {
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(end = 20.dp, bottom = 20.dp)
            ) {
                AnimatedVisibility(
                    visible = fabMenuExpanded,
                    enter = fadeIn(spring()) + expandVertically(spring(), expandFrom = Alignment.Bottom),
                    exit = fadeOut(spring()) + shrinkVertically(spring(), shrinkTowards = Alignment.Bottom)
                ) {
                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FabMenuOption(
                            label = stringResource(R.string.fab_new_checklist),
                            icon = Icons.Outlined.CheckBox,
                            tag = "fab_create_checklist",
                            onClick = {
                                fabMenuExpanded = false
                                onCreateNote(NoteType.CHECKLIST)
                            }
                        )
                        FabMenuOption(
                            label = stringResource(R.string.fab_new_note),
                            icon = Icons.Outlined.EditNote,
                            tag = "fab_create_note",
                            onClick = {
                                fabMenuExpanded = false
                                onCreateNote(NoteType.TEXT)
                            }
                        )
                    }
                }

                if (fabMenuExpanded) {
                    FloatingActionButton(
                        onClick = { fabMenuExpanded = false },
                        shape = RoundedCornerShape(20.dp),
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.testTag("fab_close_menu")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.fab_close)
                        )
                    }
                } else {
                    ExtendedFloatingActionButton(
                        onClick = { fabMenuExpanded = true },
                        shape = RoundedCornerShape(20.dp),
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        icon = {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null
                            )
                        },
                        text = {
                            Text(
                                text = stringResource(R.string.fab_new),
                                style = MaterialTheme.typography.labelLarge
                            )
                        },
                        modifier = Modifier.testTag("fab_new_menu")
                    )
                }
            }
        }
    }

    if (showColorSheet) {
        ColorPickerSheet(
            selectedColor = null,
            onSelect = onColorSelected,
            onDismiss = { showColorSheet = false }
        )
    }

    if (showLabelSheet) {
        LabelAssignSheet(
            allLabels = uiState.labels,
            attachedLabelIds = emptySet(),
            onToggleLabel = { onApplyLabelToSelected(it); showLabelSheet = false },
            onCreateAndAttach = { onCreateLabelAndApply(it); showLabelSheet = false },
            onDismiss = { showLabelSheet = false }
        )
    }
}

@Composable
private fun FabMenuOption(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tag: String,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .testTag(tag)
            .clickable(onClick = onClick)
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 2.dp
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
            )
        }
        SmallFloatingActionButton(
            onClick = onClick,
            shape = RoundedCornerShape(16.dp),
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label
            )
        }
    }
}

@Composable
private fun SyncStatusPill(
    uiState: NotesUiState,
    onClick: () -> Unit
) {
    val (label, icon, container, content) = when {
        uiState.isSyncing -> Quad(
            stringResource(R.string.sync_status_syncing),
            Icons.Outlined.Sync,
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.onPrimaryContainer
        )
        !uiState.syncSettings.isServerConfigured -> Quad(
            if (uiState.syncStats.totalPending > 0)
                stringResource(R.string.sync_status_pending, uiState.syncStats.totalPending)
            else stringResource(R.string.sync_status_offline),
            Icons.Outlined.CloudOff,
            MaterialTheme.colorScheme.surfaceContainerHigh,
            MaterialTheme.colorScheme.onSurfaceVariant
        )
        uiState.syncSettings.lastSyncError != null -> Quad(
            stringResource(R.string.sync_status_error),
            Icons.Outlined.SyncProblem,
            MaterialTheme.colorScheme.errorContainer,
            MaterialTheme.colorScheme.error
        )
        uiState.syncStats.totalPending > 0 -> Quad(
            stringResource(R.string.sync_status_pending, uiState.syncStats.totalPending),
            Icons.Outlined.CloudQueue,
            MaterialTheme.colorScheme.secondaryContainer,
            MaterialTheme.colorScheme.onSecondaryContainer
        )
        else -> Quad(
            stringResource(R.string.sync_status_synced),
            Icons.Outlined.CloudDone,
            MaterialTheme.colorScheme.tertiaryContainer,
            MaterialTheme.colorScheme.onTertiaryContainer
        )
    }

    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = container,
        modifier = Modifier
            .testTag("sync_status_pill")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = content,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = content,
                maxLines = 1
            )
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@Composable
private fun SearchBarPill(
    query: String,
    viewMode: ViewMode,
    onOpenDrawer: () -> Unit,
    onQueryChange: (String) -> Unit,
    onToggleViewMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.height(54.dp),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onOpenDrawer,
                modifier = Modifier.testTag("drawer_menu_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Menu,
                    contentDescription = stringResource(R.string.open_menu),
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }

            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))

            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (query.isEmpty()) {
                    Text(
                        text = stringResource(R.string.search_placeholder),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_input")
                )
            }

            if (query.isNotEmpty()) {
                IconButton(
                    onClick = { onQueryChange("") },
                    modifier = Modifier.testTag("search_clear_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.search_clear),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            IconButton(
                onClick = onToggleViewMode,
                modifier = Modifier.testTag("view_mode_toggle")
            ) {
                Icon(
                    imageVector = if (viewMode == ViewMode.GRID) Icons.Outlined.ViewAgenda
                    else Icons.Outlined.GridView,
                    contentDescription = stringResource(
                        if (viewMode == ViewMode.GRID) R.string.view_toggle_list
                        else R.string.view_toggle_grid
                    ),
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun SelectionTopBar(
    selectedCount: Int,
    onClear: () -> Unit,
    onPin: () -> Unit,
    onColor: () -> Unit,
    onLabel: () -> Unit,
    onTrash: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.primaryContainer,
        tonalElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onClear,
                modifier = Modifier.testTag("selection_clear_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.selection_clear),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Text(
                text = stringResource(R.string.selection_count, selectedCount),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onPin, modifier = Modifier.testTag("selection_pin_button")) {
                Icon(Icons.Outlined.PushPin, contentDescription = stringResource(R.string.editor_pin))
            }
            IconButton(onClick = onColor, modifier = Modifier.testTag("selection_color_button")) {
                Icon(Icons.Outlined.Palette, contentDescription = stringResource(R.string.editor_color))
            }
            IconButton(onClick = onLabel, modifier = Modifier.testTag("selection_label_button")) {
                Icon(Icons.Outlined.Label, contentDescription = stringResource(R.string.editor_labels))
            }
            IconButton(onClick = onTrash, modifier = Modifier.testTag("selection_trash_button")) {
                Icon(Icons.Outlined.Delete, contentDescription = stringResource(R.string.selection_trash))
            }
        }
    }
}

@Composable
private fun FilterChipsRow(
    uiState: NotesUiState,
    onSelectFilter: (NoteFilter) -> Unit,
    onSelectLabel: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item(key = "filter_all") {
            FilterChip(
                selected = uiState.selectedLabelId == null && uiState.activeFilter == NoteFilter.ALL,
                onClick = { onSelectFilter(NoteFilter.ALL) },
                label = { Text(stringResource(R.string.filter_all)) },
                shape = RoundedCornerShape(14.dp),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                modifier = Modifier.testTag("chip_filter_all")
            )
        }
        item(key = "filter_pinned") {
            FilterChip(
                selected = uiState.selectedLabelId == null && uiState.activeFilter == NoteFilter.PINNED,
                onClick = { onSelectFilter(NoteFilter.PINNED) },
                label = { Text(stringResource(R.string.filter_pinned)) },
                shape = RoundedCornerShape(14.dp),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                modifier = Modifier.testTag("chip_filter_pinned")
            )
        }
        item(key = "filter_checklists") {
            FilterChip(
                selected = uiState.selectedLabelId == null && uiState.activeFilter == NoteFilter.CHECKLISTS,
                onClick = { onSelectFilter(NoteFilter.CHECKLISTS) },
                label = { Text(stringResource(R.string.filter_checklists)) },
                shape = RoundedCornerShape(14.dp),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                modifier = Modifier.testTag("chip_filter_checklists")
            )
        }
        items(uiState.labels, key = { "label_${it.id}" }) { label ->
            FilterChip(
                selected = uiState.selectedLabelId == label.id,
                onClick = {
                    if (uiState.selectedLabelId == label.id) onSelectLabel(null)
                    else onSelectLabel(label.id)
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Label,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                },
                label = { Text(label.name) },
                shape = RoundedCornerShape(14.dp),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                ),
                modifier = Modifier.testTag("chip_label_${label.id}")
            )
        }
    }
}

@Composable
private fun NotesStaggeredGrid(
    pinned: List<NoteItem>,
    others: List<NoteItem>,
    selectedIds: Set<String>,
    isSelectionMode: Boolean,
    onOpenNote: (String) -> Unit,
    onToggleSelection: (String) -> Unit,
    onToggleChecklistItem: (itemId: String, checked: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyVerticalStaggeredGrid(
        columns = StaggeredGridCells.Adaptive(minSize = 165.dp),
        modifier = modifier,
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 112.dp),
        verticalItemSpacing = 12.dp,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (pinned.isNotEmpty()) {
            item(span = StaggeredGridItemSpan.FullLine, key = "header_pinned") {
                SectionHeader(title = stringResource(R.string.section_pinned))
            }
            staggeredItems(
                items = pinned,
                key = { it.id },
                contentType = { it.noteType }
            ) { note ->
                NoteCard(
                    note = note,
                    isSelected = note.id in selectedIds,
                    isSelectionMode = isSelectionMode,
                    onClick = { if (isSelectionMode) onToggleSelection(note.id) else onOpenNote(note.id) },
                    onLongClick = { onToggleSelection(note.id) },
                    onToggleChecklistItem = onToggleChecklistItem
                )
            }
        }

        if (others.isNotEmpty()) {
            if (pinned.isNotEmpty()) {
                item(span = StaggeredGridItemSpan.FullLine, key = "header_others") {
                    SectionHeader(
                        title = stringResource(R.string.section_others),
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
            staggeredItems(
                items = others,
                key = { it.id },
                contentType = { it.noteType }
            ) { note ->
                NoteCard(
                    note = note,
                    isSelected = note.id in selectedIds,
                    isSelectionMode = isSelectionMode,
                    onClick = { if (isSelectionMode) onToggleSelection(note.id) else onOpenNote(note.id) },
                    onLongClick = { onToggleSelection(note.id) },
                    onToggleChecklistItem = onToggleChecklistItem
                )
            }
        }
    }
}

@Composable
private fun NotesLinearList(
    pinned: List<NoteItem>,
    others: List<NoteItem>,
    selectedIds: Set<String>,
    isSelectionMode: Boolean,
    onOpenNote: (String) -> Unit,
    onToggleSelection: (String) -> Unit,
    onToggleChecklistItem: (itemId: String, checked: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (pinned.isNotEmpty()) {
            item(key = "list_header_pinned") {
                SectionHeader(
                    title = stringResource(R.string.section_pinned),
                    modifier = Modifier.widthIn(max = 700.dp)
                )
            }
            items(
                items = pinned,
                key = { it.id },
                contentType = { it.noteType }
            ) { note ->
                NoteCard(
                    note = note,
                    isSelected = note.id in selectedIds,
                    isSelectionMode = isSelectionMode,
                    onClick = { if (isSelectionMode) onToggleSelection(note.id) else onOpenNote(note.id) },
                    onLongClick = { onToggleSelection(note.id) },
                    onToggleChecklistItem = onToggleChecklistItem,
                    modifier = Modifier.widthIn(max = 700.dp)
                )
            }
        }

        if (others.isNotEmpty()) {
            if (pinned.isNotEmpty()) {
                item(key = "list_header_others") {
                    SectionHeader(
                        title = stringResource(R.string.section_others),
                        modifier = Modifier
                            .widthIn(max = 700.dp)
                            .padding(top = 8.dp)
                    )
                }
            }
            items(
                items = others,
                key = { it.id },
                contentType = { it.noteType }
            ) { note ->
                NoteCard(
                    note = note,
                    isSelected = note.id in selectedIds,
                    isSelectionMode = isSelectionMode,
                    onClick = { if (isSelectionMode) onToggleSelection(note.id) else onOpenNote(note.id) },
                    onLongClick = { onToggleSelection(note.id) },
                    onToggleChecklistItem = onToggleChecklistItem,
                    modifier = Modifier.widthIn(max = 700.dp)
                )
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String, modifier: Modifier = Modifier) {
    Text(
        text = title.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 2.dp)
    )
}

@Composable
private fun EmptyNotesState(
    hasQuery: Boolean,
    hasLabelFilter: Boolean,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    Column(
        modifier = modifier.padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (!hasQuery && !hasLabelFilter) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = if (isDark) MaterialTheme.colorScheme.surfaceContainer else MaterialTheme.colorScheme.background,
                modifier = Modifier.size(width = 240.dp, height = 180.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_empty_notes_1797971471141),
                    contentDescription = stringResource(R.string.cd_empty_notes),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
        val title = when {
            hasQuery -> stringResource(R.string.empty_search_title)
            hasLabelFilter -> stringResource(R.string.empty_label_title)
            else -> stringResource(R.string.empty_notes_title)
        }
        val subtitle = when {
            hasQuery -> stringResource(R.string.empty_search_subtitle)
            hasLabelFilter -> stringResource(R.string.empty_label_subtitle)
            else -> stringResource(R.string.empty_notes_subtitle)
        }
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}
