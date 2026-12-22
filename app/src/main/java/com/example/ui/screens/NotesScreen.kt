package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.items as staggeredItems
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.CloudQueue
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Label
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material.icons.outlined.SyncProblem
import androidx.compose.material.icons.outlined.ViewAgenda
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.delay
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.NoteColorKey
import com.example.data.model.NoteItem
import com.example.data.model.NoteType
import com.example.data.model.SortMode
import com.example.data.model.ViewMode
import com.example.ui.components.ColorPickerSheet
import com.example.ui.components.ExpressiveWavyCircularIndicator
import com.example.ui.components.LabelAssignSheet
import com.example.ui.components.NoteCard
import com.example.ui.components.WavySyncBar
import com.example.ui.components.expressivePressScale
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.PugillaresMotion
import com.example.ui.viewmodel.NotesUiState

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun NotesScreen(
    uiState: NotesUiState,
    onOpenDrawer: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenSync: () -> Unit,
    onOpenNote: (String) -> Unit,
    onCreateNote: (NoteType) -> Unit,
    onClearLabelFilter: () -> Unit,
    onToggleViewMode: () -> Unit,
    onToggleSortMode: () -> Unit,
    onToggleSelection: (String) -> Unit,
    onClearSelection: () -> Unit,
    onToggleSelectedPinned: () -> Unit,
    onColorSelected: (NoteColorKey) -> Unit,
    onApplyLabelToSelected: (String) -> Unit,
    onCreateLabelAndApply: (String) -> Unit,
    onTrashSelected: () -> Unit,
    onSwipeTrashNote: (String) -> Unit,
    onToggleChecklistItem: (itemId: String, checked: Boolean) -> Unit,
    onOpenPalettePicker: () -> Unit = {},
    modifier: Modifier = Modifier,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
    boundsTransform: BoundsTransform? = null
) {
    var showColorSheet by remember { mutableStateOf(false) }
    var showLabelSheet by remember { mutableStateOf(false) }

    val activeLabelName = uiState.selectedLabelId?.let { id ->
        uiState.labels.firstOrNull { it.id == id }?.name
    }
    val bg = MaterialTheme.colorScheme.background
    // Only show sync spinners/bars when a sync genuinely takes longer than 400ms.
    var showSyncProgress by remember { mutableStateOf(false) }
    LaunchedEffect(uiState.isSyncing) {
        if (uiState.isSyncing) {
            delay(400L)
            showSyncProgress = true
        } else {
            showSyncProgress = false
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(bg)
        ) {
            // Solid opaque top chrome (Search Pill <-> Selection Action Bar via AnimatedContent)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(bg)
                    .windowInsetsPadding(WindowInsets.statusBars),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
            AnimatedContent(
                targetState = uiState.isSelectionMode,
                transitionSpec = {
                    (fadeIn(PugillaresMotion.fastEffects()) +
                        slideInVertically(PugillaresMotion.fastSpatialOffset()) { -it / 2 }) togetherWith
                        (fadeOut(PugillaresMotion.fastEffects()) +
                            slideOutVertically(PugillaresMotion.fastSpatialOffset()) { -it / 2 })
                },
                label = "top_chrome_switch"
            ) { selecting ->
                if (selecting) {
                    SelectionTopBar(
                        selectedCount = uiState.selectedNoteIds.size,
                        onClear = onClearSelection,
                        onPin = onToggleSelectedPinned,
                        onColor = { showColorSheet = true },
                        onLabel = { showLabelSheet = true },
                        onTrash = onTrashSelected
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        KeepTopSearchBar(
                            uiState = uiState,
                            showSyncProgress = showSyncProgress,
                            onOpenDrawer = onOpenDrawer,
                            onOpenSearch = onOpenSearch,
                            onToggleViewMode = onToggleViewMode,
                            onToggleSortMode = onToggleSortMode,
                            onOpenSync = onOpenSync,
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 960.dp)
                                .padding(horizontal = 8.dp, vertical = 8.dp)
                        )

                        // Subtle M3E wavy progress line only when background sync exceeds 400ms
                        AnimatedVisibility(
                            visible = showSyncProgress,
                            enter = fadeIn(PugillaresMotion.fastEffects()) + expandVertically(),
                            exit = fadeOut(PugillaresMotion.fastEffects()) + shrinkVertically()
                        ) {
                            WavySyncBar(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = 900.dp)
                                    .padding(horizontal = 24.dp)
                            )
                        }

                        AnimatedVisibility(
                            visible = activeLabelName != null,
                            enter = fadeIn(PugillaresMotion.fastEffectsFloat) +
                                expandVertically(PugillaresMotion.fastSpatialIntSize),
                            exit = fadeOut(PugillaresMotion.fastEffectsFloat) +
                                shrinkVertically(PugillaresMotion.fastSpatialIntSize)
                        ) {
                            if (activeLabelName != null) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .widthIn(max = 960.dp)
                                        .padding(horizontal = 12.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    InputChip(
                                        selected = true,
                                        onClick = onClearLabelFilter,
                                        label = { Text(activeLabelName) },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Outlined.Label,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        },
                                        trailingIcon = {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = stringResource(R.string.search_clear),
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
            }

            // Detect label switches synchronously so the grid updates in place in 1 frame
            // with zero teardown, zero alpha delay, and zero flying/bouncing cards.
            var lastLabelId by remember { mutableStateOf(uiState.selectedLabelId) }
            val isLabelSwitch = lastLabelId != uiState.selectedLabelId
            SideEffect { lastLabelId = uiState.selectedLabelId }

            if (uiState.notes.isEmpty()) {
                CleanEmptyNotesState(
                    hasLabelFilter = activeLabelName != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
            } else {
                NotesStaggeredGrid(
                    pinned = uiState.pinnedNotes,
                    others = uiState.otherNotes,
                    viewMode = uiState.viewMode,
                    selectedIds = uiState.selectedNoteIds,
                    isSelectionMode = uiState.isSelectionMode,
                    enableSwipeToTrash = uiState.viewMode == ViewMode.LIST && !uiState.isSelectionMode,
                    applyStatusBarInsets = false,
                    animateItems = !isLabelSwitch,
                    topExtraPadding = 6.dp,
                    onOpenNote = onOpenNote,
                    onToggleSelection = onToggleSelection,
                    onSwipeTrashNote = onSwipeTrashNote,
                    onToggleChecklistItem = onToggleChecklistItem,
                    sharedTransitionScope = sharedTransitionScope,
                    animatedVisibilityScope = animatedVisibilityScope,
                    boundsTransform = boundsTransform,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
            }
        }

        // Isolated FAB Menu composable so toggling/animating never recomposes the grid underneath
        if (!uiState.isSelectionMode) {
            MorphingFabMenu(
                onCreateNote = onCreateNote,
                modifier = Modifier.fillMaxSize()
            )
        }
    }

    if (showColorSheet) {
        ColorPickerSheet(
            selectedColor = null,
            onSelect = onColorSelected,
            onDismiss = { showColorSheet = false },
            onOpenPalettePicker = onOpenPalettePicker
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
private fun MorphingFabMenu(
    onCreateNote: (NoteType) -> Unit,
    modifier: Modifier = Modifier
) {
    var fabMenuExpanded by remember { mutableStateOf(false) }

    val fabRotation = animateFloatAsState(
        targetValue = if (fabMenuExpanded) 45f else 0f,
        animationSpec = PugillaresMotion.fastSpatialFloat,
        label = "fab_rot"
    )
    val fabRadius by animateDpAsState(
        targetValue = if (fabMenuExpanded) 28.dp else 18.dp,
        animationSpec = PugillaresMotion.fastSpatialDp,
        label = "fab_radius"
    )

    Box(modifier = modifier) {
        AnimatedVisibility(
            visible = fabMenuExpanded,
            enter = fadeIn(PugillaresMotion.fastEffectsFloat),
            exit = fadeOut(PugillaresMotion.fastEffectsFloat)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.24f))
                    .clickable { fabMenuExpanded = false }
            )
        }

        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(end = 18.dp, bottom = 18.dp)
        ) {
            AnimatedVisibility(
                visible = fabMenuExpanded,
                enter = fadeIn(PugillaresMotion.fastEffectsFloat) +
                    scaleIn(PugillaresMotion.emphasizedSpatialFloat, initialScale = 0.84f) +
                    expandVertically(PugillaresMotion.fastSpatialIntSize, expandFrom = Alignment.Bottom),
                exit = fadeOut(PugillaresMotion.fastEffectsFloat) +
                    scaleOut(PugillaresMotion.fastSpatialFloat, targetScale = 0.88f) +
                    shrinkVertically(PugillaresMotion.fastSpatialIntSize, shrinkTowards = Alignment.Bottom)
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

            val fabInteraction = remember { MutableInteractionSource() }
            FloatingActionButton(
                onClick = { fabMenuExpanded = !fabMenuExpanded },
                interactionSource = fabInteraction,
                shape = RoundedCornerShape(fabRadius),
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                elevation = FloatingActionButtonDefaults.elevation(
                    defaultElevation = 3.dp,
                    pressedElevation = 6.dp
                ),
                modifier = Modifier
                    .size(56.dp)
                    .expressivePressScale(fabInteraction, pressedScale = 0.92f)
                    .testTag(if (fabMenuExpanded) "fab_close_menu" else "fab_new_menu")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = stringResource(
                        if (fabMenuExpanded) R.string.fab_close else R.string.fab_new
                    ),
                    modifier = Modifier
                        .size(26.dp)
                        .graphicsLayer { rotationZ = fabRotation.value }
                )
            }
        }
    }
}

@Composable
private fun KeepTopSearchBar(
    uiState: NotesUiState,
    showSyncProgress: Boolean,
    onOpenDrawer: () -> Unit,
    onOpenSearch: () -> Unit,
    onToggleViewMode: () -> Unit,
    onToggleSortMode: () -> Unit,
    onOpenSync: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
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

        val isDark = LocalIsDarkTheme.current
        Surface(
            modifier = Modifier
                .weight(1f)
                .height(50.dp)
                .testTag("search_bar_pill"),
            shape = CircleShape,
            color = if (isDark) MaterialTheme.colorScheme.surfaceContainer
            else MaterialTheme.colorScheme.surfaceContainerLowest,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            shadowElevation = if (isDark) 0.dp else 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 18.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clickable(onClick = onOpenSearch),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = stringResource(R.string.search_placeholder),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // AnimatedContent smoothly switches Grid <-> List icon
                IconButton(
                    onClick = onToggleViewMode,
                    modifier = Modifier.testTag("view_mode_toggle")
                ) {
                    AnimatedContent(
                        targetState = uiState.viewMode,
                        transitionSpec = {
                            fadeIn(PugillaresMotion.fastEffects()) togetherWith
                                fadeOut(PugillaresMotion.fastEffects())
                        },
                        label = "view_mode_icon"
                    ) { mode ->
                        Icon(
                            imageVector = if (mode == ViewMode.GRID) Icons.Outlined.ViewAgenda
                            else Icons.Outlined.GridView,
                            contentDescription = stringResource(
                                if (mode == ViewMode.GRID) R.string.view_toggle_list
                                else R.string.view_toggle_grid
                            ),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onToggleSortMode,
                    modifier = Modifier.testTag("sort_mode_toggle")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SwapVert,
                        contentDescription = stringResource(R.string.sort_toggle),
                        tint = if (uiState.sortMode == SortMode.UPDATED_DESC)
                            MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        SyncAvatarButton(
            uiState = uiState,
            showSyncProgress = showSyncProgress,
            onClick = onOpenSync
        )
    }
}

@Composable
private fun SyncAvatarButton(
    uiState: NotesUiState,
    showSyncProgress: Boolean,
    onClick: () -> Unit
) {
    val (icon, bg, tint, desc) = when {
        showSyncProgress -> Quad(
            Icons.Outlined.Sync,
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.onPrimaryContainer,
            stringResource(R.string.sync_status_syncing)
        )
        !uiState.syncSettings.isServerConfigured -> Quad(
            Icons.Outlined.CloudOff,
            MaterialTheme.colorScheme.surfaceContainerHigh,
            MaterialTheme.colorScheme.onSurfaceVariant,
            stringResource(R.string.sync_status_offline)
        )
        uiState.syncSettings.lastSyncError != null -> Quad(
            Icons.Outlined.SyncProblem,
            MaterialTheme.colorScheme.errorContainer,
            MaterialTheme.colorScheme.error,
            stringResource(R.string.sync_status_error)
        )
        uiState.syncStats.totalPending > 0 -> Quad(
            Icons.Outlined.CloudQueue,
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.onPrimaryContainer,
            stringResource(R.string.sync_status_pending, uiState.syncStats.totalPending)
        )
        else -> Quad(
            Icons.Outlined.CloudDone,
            MaterialTheme.colorScheme.tertiaryContainer,
            MaterialTheme.colorScheme.onTertiaryContainer,
            stringResource(R.string.sync_status_synced)
        )
    }

    val animatedBg by animateColorAsState(
        targetValue = bg,
        animationSpec = PugillaresMotion.defaultEffectsSpec,
        label = "sync_avatar_bg"
    )
    IconButton(
        onClick = onClick,
        modifier = Modifier.testTag("sync_status_pill")
    ) {
        Surface(
            modifier = Modifier.size(34.dp),
            shape = CircleShape,
            color = animatedBg
        ) {
            Box(contentAlignment = Alignment.Center) {
                AnimatedContent(
                    targetState = showSyncProgress to icon,
                    transitionSpec = {
                        (fadeIn(PugillaresMotion.fastEffectsFloat) +
                            scaleIn(PugillaresMotion.emphasizedSpatialFloat, initialScale = 0.72f)) togetherWith
                            (fadeOut(PugillaresMotion.fastEffectsFloat) +
                                scaleOut(PugillaresMotion.fastSpatialFloat, targetScale = 0.72f))
                    },
                    label = "sync_avatar_icon"
                ) { (syncing, currentIcon) ->
                    if (syncing) {
                        ExpressiveWavyCircularIndicator(
                            size = 20.dp,
                            strokeWidth = 2.dp,
                            color = tint
                        )
                    } else {
                        Icon(
                            imageVector = currentIcon,
                            contentDescription = desc,
                            tint = tint,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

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
        val isDark = LocalIsDarkTheme.current
        Surface(
            shape = CircleShape,
            color = if (isDark) MaterialTheme.colorScheme.surfaceContainer
            else MaterialTheme.colorScheme.surfaceContainerLowest,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            shadowElevation = if (isDark) 0.dp else 2.dp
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
            shape = RoundedCornerShape(14.dp),
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        ) {
            Icon(imageVector = icon, contentDescription = label)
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
    val isDark = LocalIsDarkTheme.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        shape = RoundedCornerShape(28.dp),
        color = if (isDark) MaterialTheme.colorScheme.surfaceContainer
        else MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = if (isDark) 0.dp else 3.dp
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
                Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.selection_clear))
            }
            Text(
                text = "$selectedCount",
                style = MaterialTheme.typography.titleLarge,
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

/**
 * Single LazyVerticalStaggeredGrid that smoothly morphs between Grid (2-4 cols) and List (1 col)
 * using StaggeredGridCells.Fixed(columnCount) + animateItem(spatialPlacementSpec).
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun NotesStaggeredGrid(
    pinned: List<NoteItem>,
    others: List<NoteItem>,
    viewMode: ViewMode = ViewMode.GRID,
    selectedIds: Set<String>,
    isSelectionMode: Boolean,
    enableSwipeToTrash: Boolean = false,
    applyStatusBarInsets: Boolean = true,
    animateItems: Boolean = true,
    topExtraPadding: androidx.compose.ui.unit.Dp = 6.dp,
    onOpenNote: (String) -> Unit,
    onToggleSelection: (String) -> Unit,
    onSwipeTrashNote: (String) -> Unit = {},
    onToggleChecklistItem: (itemId: String, checked: Boolean) -> Unit,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
    boundsTransform: BoundsTransform? = null,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier) {
        val columnCount = when {
            viewMode == ViewMode.LIST -> 1
            maxWidth >= 900.dp -> 4
            maxWidth >= 600.dp -> 3
            else -> 2
        }

        val gridModifier = if (applyStatusBarInsets) {
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
        } else {
            Modifier.fillMaxSize()
        }

        LazyVerticalStaggeredGrid(
            columns = StaggeredGridCells.Fixed(columnCount),
            modifier = gridModifier,
            contentPadding = PaddingValues(
                start = 10.dp,
                end = 10.dp,
                top = topExtraPadding,
                bottom = 112.dp
            ),
            verticalItemSpacing = 10.dp,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (pinned.isNotEmpty()) {
                item(span = StaggeredGridItemSpan.FullLine, key = "header_pinned") {
                    SectionHeader(
                        title = stringResource(R.string.section_pinned),
                        modifier = if (animateItems) {
                            Modifier.animateItem(
                                fadeInSpec = PugillaresMotion.fastEffectsFloat,
                                placementSpec = PugillaresMotion.defaultSpatialOffset,
                                fadeOutSpec = PugillaresMotion.fastEffectsFloat
                            )
                        } else Modifier
                    )
                }
                staggeredItems(
                    items = pinned,
                    key = { it.id },
                    contentType = { it.noteType }
                ) { note ->
                    val itemModifier = if (animateItems) {
                        Modifier.animateItem(
                            fadeInSpec = PugillaresMotion.fastEffectsFloat,
                            placementSpec = PugillaresMotion.defaultSpatialOffset,
                            fadeOutSpec = PugillaresMotion.fastEffectsFloat
                        )
                    } else Modifier
                    SwipeableNoteWrapper(
                        note = note,
                        enabled = enableSwipeToTrash,
                        onSwipeTrash = { onSwipeTrashNote(note.id) },
                        modifier = itemModifier
                    ) {
                        NoteCard(
                            note = note,
                            isSelected = note.id in selectedIds,
                            isSelectionMode = isSelectionMode,
                            onClick = { if (isSelectionMode) onToggleSelection(note.id) else onOpenNote(note.id) },
                            onLongClick = { onToggleSelection(note.id) },
                            onToggleChecklistItem = onToggleChecklistItem,
                            sharedTransitionScope = sharedTransitionScope,
                            animatedVisibilityScope = animatedVisibilityScope,
                            boundsTransform = boundsTransform
                        )
                    }
                }
            }

            if (others.isNotEmpty()) {
                if (pinned.isNotEmpty()) {
                    item(span = StaggeredGridItemSpan.FullLine, key = "header_others") {
                        SectionHeader(
                            title = stringResource(R.string.section_others),
                            modifier = if (animateItems) {
                                Modifier
                                    .padding(top = 6.dp)
                                    .animateItem(
                                        fadeInSpec = PugillaresMotion.fastEffectsFloat,
                                        placementSpec = PugillaresMotion.defaultSpatialOffset,
                                        fadeOutSpec = PugillaresMotion.fastEffectsFloat
                                    )
                            } else Modifier.padding(top = 6.dp)
                        )
                    }
                }
                staggeredItems(
                    items = others,
                    key = { it.id },
                    contentType = { it.noteType }
                ) { note ->
                    val itemModifier = if (animateItems) {
                        Modifier.animateItem(
                            fadeInSpec = PugillaresMotion.fastEffectsFloat,
                            placementSpec = PugillaresMotion.defaultSpatialOffset,
                            fadeOutSpec = PugillaresMotion.fastEffectsFloat
                        )
                    } else Modifier
                    SwipeableNoteWrapper(
                        note = note,
                        enabled = enableSwipeToTrash,
                        onSwipeTrash = { onSwipeTrashNote(note.id) },
                        modifier = itemModifier
                    ) {
                        NoteCard(
                            note = note,
                            isSelected = note.id in selectedIds,
                            isSelectionMode = isSelectionMode,
                            onClick = { if (isSelectionMode) onToggleSelection(note.id) else onOpenNote(note.id) },
                            onLongClick = { onToggleSelection(note.id) },
                            onToggleChecklistItem = onToggleChecklistItem,
                            sharedTransitionScope = sharedTransitionScope,
                            animatedVisibilityScope = animatedVisibilityScope,
                            boundsTransform = boundsTransform
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SwipeableNoteWrapper(
    note: NoteItem,
    enabled: Boolean,
    onSwipeTrash: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    if (!enabled) {
        Box(modifier = modifier) { content() }
        return
    }

    val haptic = LocalHapticFeedback.current
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart || value == SwipeToDismissBoxValue.StartToEnd) {
                onSwipeTrash()
                true
            } else {
                false
            }
        }
    )

    val crossed by remember {
        derivedStateOf { dismissState.targetValue != SwipeToDismissBoxValue.Settled }
    }
    LaunchedEffect(crossed) {
        if (crossed) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    val bgColor by animateColorAsState(
        targetValue = if (crossed) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.surfaceContainerHigh,
        animationSpec = PugillaresMotion.defaultEffectsSpec,
        label = "swipe_bg"
    )
    val iconScale = animateFloatAsState(
        targetValue = if (crossed) 1.25f else 0.9f,
        animationSpec = PugillaresMotion.fastSpatialFloat,
        label = "swipe_icon_scale"
    )

    SwipeToDismissBox(
        state = dismissState,
        modifier = modifier.clip(RoundedCornerShape(16.dp)),
        backgroundContent = {
            val align = if (dismissState.dismissDirection == SwipeToDismissBoxValue.StartToEnd) {
                Alignment.CenterStart
            } else {
                Alignment.CenterEnd
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(bgColor)
                    .padding(horizontal = 24.dp),
                contentAlignment = align
            ) {
                Icon(
                    imageVector = Icons.Outlined.Delete,
                    contentDescription = stringResource(R.string.editor_move_to_trash),
                    tint = if (crossed) MaterialTheme.colorScheme.onPrimaryContainer
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.graphicsLayer {
                        val s = iconScale.value
                        scaleX = s
                        scaleY = s
                    }
                )
            }
        },
        content = { content() }
    )
}

@Composable
private fun SectionHeader(title: String, modifier: Modifier = Modifier) {
    Text(
        text = title.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp, vertical = 2.dp)
    )
}

@Composable
private fun CleanEmptyNotesState(
    hasLabelFilter: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Outlined.Lightbulb,
            contentDescription = stringResource(R.string.cd_empty_notes),
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
            modifier = Modifier.size(88.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(
                if (hasLabelFilter) R.string.empty_label_title else R.string.empty_notes_title
            ),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = stringResource(
                if (hasLabelFilter) R.string.empty_label_subtitle else R.string.empty_notes_subtitle
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
            textAlign = TextAlign.Center
        )
    }
}
