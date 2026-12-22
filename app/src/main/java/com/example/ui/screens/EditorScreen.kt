package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.AddBox
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.Label
import androidx.compose.material.icons.outlined.Notes
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.RestoreFromTrash
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DragIndicator
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ChecklistItem
import com.example.data.model.NoteColorKey
import com.example.data.model.NoteType
import com.example.ui.components.ColorPickerSheet
import com.example.ui.components.ExpressiveLoadingIndicator
import com.example.ui.components.LabelAssignSheet
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.LocalPalettePreset
import com.example.ui.theme.PugillaresMotion
import com.example.ui.theme.palette
import com.example.ui.viewmodel.EditorUiState
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class, ExperimentalSharedTransitionApi::class)
@Composable
fun EditorScreen(
    noteId: String,
    uiState: EditorUiState,
    onBack: () -> Unit,
    onTitleChange: (String) -> Unit,
    onContentChange: (String) -> Unit,
    onNewItemDraftChange: (String) -> Unit,
    onSubmitNewItem: () -> Unit,
    onUpdateItemText: (itemId: String, text: String) -> Unit,
    onToggleItemChecked: (itemId: String, checked: Boolean) -> Unit,
    onDeleteItem: (itemId: String) -> Unit,
    onMoveItem: (itemId: String, direction: Int) -> Unit,
    onToggleCheckedSection: () -> Unit,
    onTogglePin: () -> Unit,
    onSelectColor: (NoteColorKey) -> Unit,
    onToggleLabel: (String) -> Unit,
    onCreateAndAttachLabel: (String) -> Unit,
    onToggleNoteType: () -> Unit,
    onDuplicate: () -> Unit,
    onMoveToTrash: () -> Unit,
    onRestore: () -> Unit,
    onDeleteForever: () -> Unit,
    onOpenPalettePicker: () -> Unit = {},
    modifier: Modifier = Modifier,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
    boundsTransform: BoundsTransform? = null
) {
    val note = uiState.note
    val isDark = LocalIsDarkTheme.current
    val preset = LocalPalettePreset.current
    val targetBg = if (note != null) {
        val pal = note.colorKey.palette(preset)
        if (isDark) pal.darkBg else pal.lightBg
    } else {
        MaterialTheme.colorScheme.background
    }
    // Zero-overshoot color transition using cached spring spec
    val bgColor by animateColorAsState(
        targetValue = targetBg,
        animationSpec = PugillaresMotion.defaultEffectsSpec,
        label = "editor_bg"
    )

    var showColorSheet by remember { mutableStateOf(false) }
    var showLabelSheet by remember { mutableStateOf(false) }
    var showMoreMenu by remember { mutableStateOf(false) }

    val isReadOnly = note?.isTrashed == true

    // Deferred GPU-layer pin micro-interaction
    val pinRotation = animateFloatAsState(
        targetValue = if (note?.isPinned == true) 0f else -25f,
        animationSpec = PugillaresMotion.fastSpatialFloat,
        label = "editor_pin_rot"
    )
    val pinScale = animateFloatAsState(
        targetValue = if (note?.isPinned == true) 1.1f else 1f,
        animationSpec = PugillaresMotion.fastSpatialFloat,
        label = "editor_pin_scale"
    )

    // Decoupled background sharedBounds so LazyColumn + imePadding don't re-measure every animation frame
    val sharedBgModifier = if (
        sharedTransitionScope != null &&
        animatedVisibilityScope != null &&
        boundsTransform != null
    ) {
        with(sharedTransitionScope) {
            Modifier.sharedBounds(
                sharedContentState = rememberSharedContentState(key = "note-container-$noteId"),
                animatedVisibilityScope = animatedVisibilityScope,
                boundsTransform = boundsTransform,
                clipInOverlayDuringTransition = OverlayClip(RoundedCornerShape(0.dp))
            )
        }
    } else {
        Modifier
    }

    val toolbarEnterModifier = if (animatedVisibilityScope != null) {
        with(animatedVisibilityScope) {
            Modifier.animateEnterExit(
                enter = fadeIn(PugillaresMotion.fastEffectsFloat) +
                    slideInVertically(PugillaresMotion.defaultSpatialOffset) { it / 2 },
                exit = fadeOut(PugillaresMotion.fastEffectsFloat) +
                    slideOutVertically(PugillaresMotion.fastSpatialOffset) { it / 2 }
            )
        }
    } else {
        Modifier
    }

    Box(modifier = modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(sharedBgModifier)
                .background(bgColor)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .imePadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
        // Top bar with floating translucent pill action group
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 900.dp)
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("editor_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.editor_back),
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            if (note != null && !isReadOnly) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = if (isDark) MaterialTheme.colorScheme.surfaceContainer
                    else MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shadowElevation = if (isDark) 0.dp else 1.dp,
                    modifier = Modifier.padding(end = 4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onTogglePin,
                            modifier = Modifier.testTag("editor_pin_button")
                        ) {
                            Icon(
                                imageVector = if (note.isPinned) Icons.Rounded.PushPin else Icons.Outlined.PushPin,
                                contentDescription = stringResource(
                                    if (note.isPinned) R.string.editor_unpin else R.string.editor_pin
                                ),
                                tint = if (note.isPinned) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier
                                    .size(20.dp)
                                    .graphicsLayer {
                                        rotationZ = pinRotation.value
                                        val s = pinScale.value
                                        scaleX = s
                                        scaleY = s
                                    }
                            )
                        }
                        IconButton(
                            onClick = onToggleNoteType,
                            modifier = Modifier.testTag("editor_convert_type_button")
                        ) {
                            Icon(
                                imageVector = if (note.noteType == NoteType.TEXT) Icons.Outlined.CheckBox
                                else Icons.Outlined.Notes,
                                contentDescription = stringResource(
                                    if (note.noteType == NoteType.TEXT) R.string.editor_convert_checklist
                                    else R.string.editor_convert_text
                                ),
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(
                            onClick = onMoveToTrash,
                            modifier = Modifier.testTag("editor_trash_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Delete,
                                contentDescription = stringResource(R.string.editor_move_to_trash),
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }

        if (isReadOnly) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 840.dp)
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
            ) {
                Text(
                    text = stringResource(R.string.editor_trashed_banner),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }

        if (note == null) {
            // Only show a loading indicator if loading genuinely takes longer than 400ms.
            var showDelayedLoader by remember { mutableStateOf(false) }
            LaunchedEffect(Unit) {
                delay(400L)
                showDelayedLoader = true
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                if (showDelayedLoader) {
                    ExpressiveLoadingIndicator(
                        size = 56.dp,
                        indicatorColor = MaterialTheme.colorScheme.primary,
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                }
            }
        } else {
            val uncheckedItems = note.checklistItems.filterNot { it.isChecked }
            val checkedItems = note.checklistItems.filter { it.isChecked }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 860.dp)
                    .weight(1f),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item(key = "title_field") {
                    val titleSharedModifier = if (
                        sharedTransitionScope != null &&
                        animatedVisibilityScope != null &&
                        boundsTransform != null &&
                        uiState.titleDraft.isNotBlank()
                    ) {
                        with(sharedTransitionScope) {
                            Modifier
                                .sharedElement(
                                    sharedContentState = rememberSharedContentState(key = "note-title-$noteId"),
                                    animatedVisibilityScope = animatedVisibilityScope,
                                    boundsTransform = boundsTransform
                                )
                                .skipToLookaheadSize()
                        }
                    } else {
                        Modifier
                    }

                    Box(modifier = Modifier.fillMaxWidth()) {
                        if (uiState.titleDraft.isEmpty()) {
                            Text(
                                text = stringResource(R.string.editor_title_hint),
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f)
                            )
                        }
                        BasicTextField(
                            value = uiState.titleDraft,
                            onValueChange = { if (!isReadOnly) onTitleChange(it) },
                            readOnly = isReadOnly,
                            textStyle = MaterialTheme.typography.headlineSmall.copy(
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(titleSharedModifier)
                                .testTag("editor_title_input")
                        )
                    }
                }

                if (note.noteType == NoteType.TEXT) {
                    item(key = "body_field") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp)
                        ) {
                            if (uiState.contentDraft.isEmpty()) {
                                Text(
                                    text = stringResource(R.string.editor_content_hint),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f)
                                )
                            }
                            BasicTextField(
                                value = uiState.contentDraft,
                                onValueChange = { if (!isReadOnly) onContentChange(it) },
                                readOnly = isReadOnly,
                                textStyle = MaterialTheme.typography.bodyLarge.copy(
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.92f)
                                ),
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(340.dp)
                                    .testTag("editor_content_input")
                            )
                        }
                    }
                } else {
                    itemsIndexed(
                        items = uncheckedItems,
                        key = { _, item -> "item_${item.id}" }
                    ) { index, item ->
                        EditableChecklistRow(
                            item = item,
                            readOnly = isReadOnly,
                            canMoveUp = index > 0,
                            canMoveDown = index < uncheckedItems.lastIndex,
                            onToggleChecked = { onToggleItemChecked(item.id, it) },
                            onTextChange = { onUpdateItemText(item.id, it) },
                            onMoveUp = { onMoveItem(item.id, -1) },
                            onMoveDown = { onMoveItem(item.id, 1) },
                            onDelete = { onDeleteItem(item.id) },
                            modifier = Modifier.animateItem(
                                fadeInSpec = PugillaresMotion.defaultEffects(),
                                placementSpec = PugillaresMotion.defaultSpatialOffset(),
                                fadeOutSpec = PugillaresMotion.fastEffects()
                            )
                        )
                    }

                    if (!isReadOnly) {
                        item(key = "add_new_item") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Spacer(modifier = Modifier.width(20.dp))
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                                    modifier = Modifier.padding(horizontal = 12.dp)
                                )
                                Box(modifier = Modifier.weight(1f)) {
                                    if (uiState.newItemDraft.isEmpty()) {
                                        Text(
                                            text = stringResource(R.string.editor_add_checklist_item),
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                        )
                                    }
                                    BasicTextField(
                                        value = uiState.newItemDraft,
                                        onValueChange = onNewItemDraftChange,
                                        singleLine = true,
                                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                                            color = MaterialTheme.colorScheme.onSurface
                                        ),
                                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                        keyboardActions = KeyboardActions(onDone = { onSubmitNewItem() }),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("editor_new_item_input")
                                    )
                                }
                                if (uiState.newItemDraft.isNotBlank()) {
                                    TextButton(
                                        onClick = onSubmitNewItem,
                                        modifier = Modifier.testTag("editor_new_item_submit")
                                    ) {
                                        Text(stringResource(R.string.labels_add))
                                    }
                                }
                            }
                        }
                    }

                    if (checkedItems.isNotEmpty()) {
                        item(key = "checked_header") {
                            Column {
                                HorizontalDivider(
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(onClick = onToggleCheckedSection)
                                        .padding(vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (uiState.checkedExpanded) Icons.Rounded.ExpandLess
                                        else Icons.Rounded.ExpandMore,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = stringResource(R.string.section_checked_items, checkedItems.size),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                    )
                                }
                            }
                        }

                        if (uiState.checkedExpanded) {
                            itemsIndexed(
                                items = checkedItems,
                                key = { _, item -> "checked_${item.id}" }
                            ) { _, item ->
                                EditableChecklistRow(
                                    item = item,
                                    readOnly = isReadOnly,
                                    canMoveUp = false,
                                    canMoveDown = false,
                                    onToggleChecked = { onToggleItemChecked(item.id, it) },
                                    onTextChange = { onUpdateItemText(item.id, it) },
                                    onMoveUp = {},
                                    onMoveDown = {},
                                    onDelete = { onDeleteItem(item.id) },
                                    modifier = Modifier.animateItem(
                                        fadeInSpec = PugillaresMotion.defaultEffects(),
                                        placementSpec = PugillaresMotion.defaultSpatialOffset(),
                                        fadeOutSpec = PugillaresMotion.fastEffects()
                                    )
                                )
                            }
                        }
                    }
                }

                if (note.labels.isNotEmpty()) {
                    item(key = "editor_labels") {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(top = 12.dp)
                        ) {
                            note.labels.forEach { label ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                                    modifier = Modifier.clickable(enabled = !isReadOnly) { showLabelSheet = true }
                                ) {
                                    Text(
                                        text = label.name,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Floating bottom toolbar enters slightly delayed so it never stretches with sharedBounds!
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 900.dp)
                    .then(toolbarEnterModifier)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (isReadOnly) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = if (isDark) MaterialTheme.colorScheme.surfaceContainer
                        else MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        shadowElevation = if (isDark) 0.dp else 1.dp
                    ) {
                        Row {
                            TextButton(
                                onClick = onRestore,
                                modifier = Modifier.testTag("editor_restore_button")
                            ) {
                                Icon(Icons.Outlined.RestoreFromTrash, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.editor_restore))
                            }
                            TextButton(
                                onClick = onDeleteForever,
                                modifier = Modifier.testTag("editor_delete_forever_button")
                            ) {
                                Icon(
                                    Icons.Outlined.DeleteForever,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    stringResource(R.string.editor_delete_forever),
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = if (isDark) MaterialTheme.colorScheme.surfaceContainer
                        else MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        shadowElevation = if (isDark) 0.dp else 1.dp
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = onToggleNoteType,
                                modifier = Modifier.testTag("editor_add_type_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AddBox,
                                    contentDescription = stringResource(R.string.editor_convert_checklist),
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            IconButton(
                                onClick = { showColorSheet = true },
                                modifier = Modifier.testTag("editor_color_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Palette,
                                    contentDescription = stringResource(R.string.editor_color),
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            IconButton(
                                onClick = { showLabelSheet = true },
                                modifier = Modifier.testTag("editor_labels_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Label,
                                    contentDescription = stringResource(R.string.editor_labels),
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    Box {
                        Surface(
                            shape = CircleShape,
                            color = if (isDark) MaterialTheme.colorScheme.surfaceContainer
                            else MaterialTheme.colorScheme.surfaceContainerLowest,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            shadowElevation = if (isDark) 0.dp else 1.dp
                        ) {
                            IconButton(
                                onClick = { showMoreMenu = true },
                                modifier = Modifier.testTag("editor_more_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MoreVert,
                                    contentDescription = stringResource(R.string.editor_more),
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        DropdownMenu(
                            expanded = showMoreMenu,
                            onDismissRequest = { showMoreMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.editor_duplicate)) },
                                leadingIcon = { Icon(Icons.Outlined.ContentCopy, contentDescription = null) },
                                onClick = {
                                    showMoreMenu = false
                                    onDuplicate()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.editor_move_to_trash)) },
                                leadingIcon = { Icon(Icons.Outlined.Delete, contentDescription = null) },
                                onClick = {
                                    showMoreMenu = false
                                    onMoveToTrash()
                                }
                            )
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "${stringResource(R.string.editor_saved_revision, note.localRevision)} • ${note.syncState.name}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                },
                                enabled = false,
                                onClick = {}
                            )
                        }
                    }
                }
            }
        }
        }
    }

    if (showColorSheet && note != null) {
        ColorPickerSheet(
            selectedColor = note.colorKey,
            onSelect = onSelectColor,
            onDismiss = { showColorSheet = false },
            onOpenPalettePicker = onOpenPalettePicker
        )
    }

    if (showLabelSheet && note != null) {
        LabelAssignSheet(
            allLabels = uiState.allLabels,
            attachedLabelIds = note.labels.map { it.id }.toSet(),
            onToggleLabel = onToggleLabel,
            onCreateAndAttach = onCreateAndAttachLabel,
            onDismiss = { showLabelSheet = false }
        )
    }
}

@Composable
private fun EditableChecklistRow(
    item: ChecklistItem,
    readOnly: Boolean,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onToggleChecked: (Boolean) -> Unit,
    onTextChange: (String) -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    var localText by remember(item.id) { mutableStateOf(item.text) }

    // Pure draw/layer-phase animations (zero layout recomposition on toggle!)
    val textAlpha = animateFloatAsState(
        targetValue = if (item.isChecked) 0.5f else 1f,
        animationSpec = PugillaresMotion.defaultEffectsFloat,
        label = "check_alpha"
    )
    val strikeProgress = animateFloatAsState(
        targetValue = if (item.isChecked) 1f else 0f,
        animationSpec = PugillaresMotion.defaultEffectsFloat,
        label = "strike_progress"
    )
    val strikeColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .testTag("checklist_row_${item.id}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (!readOnly) {
            Icon(
                imageVector = Icons.Rounded.DragIndicator,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f),
                modifier = Modifier.size(18.dp)
            )
        }

        Checkbox(
            checked = item.isChecked,
            enabled = !readOnly,
            onCheckedChange = onToggleChecked,
            modifier = Modifier.testTag("checklist_toggle_${item.id}")
        )

        BasicTextField(
            value = localText,
            onValueChange = {
                localText = it
                onTextChange(it)
            },
            readOnly = readOnly,
            textStyle = MaterialTheme.typography.bodyLarge.copy(
                color = MaterialTheme.colorScheme.onSurface
            ),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            modifier = Modifier
                .weight(1f)
                .graphicsLayer { alpha = textAlpha.value }
                .drawWithContent {
                    drawContent()
                    val p = strikeProgress.value
                    if (p > 0.01f) {
                        val y = size.height * 0.5f
                        drawLine(
                            color = strikeColor,
                            start = Offset(0f, y),
                            end = Offset(size.width * p, y),
                            strokeWidth = 1.6.dp.toPx()
                        )
                    }
                }
        )

        if (!readOnly && !item.isChecked) {
            if (canMoveUp) {
                IconButton(onClick = onMoveUp) {
                    Icon(
                        imageVector = Icons.Rounded.ArrowUpward,
                        contentDescription = stringResource(R.string.editor_move_up),
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
            if (canMoveDown) {
                IconButton(onClick = onMoveDown) {
                    Icon(
                        imageVector = Icons.Rounded.ArrowDownward,
                        contentDescription = stringResource(R.string.editor_move_down),
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
        }

        if (!readOnly) {
            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("checklist_delete_${item.id}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.editor_remove_item),
                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                    modifier = Modifier.size(17.dp)
                )
            }
        }
    }
}
