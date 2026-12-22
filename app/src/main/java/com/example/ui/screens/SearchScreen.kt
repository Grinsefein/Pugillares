package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.outlined.FormatColorReset
import androidx.compose.material.icons.outlined.Label
import androidx.compose.material.icons.outlined.Notes
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.NoteColorKey
import com.example.data.model.NoteFilter
import com.example.data.model.NoteType
import com.example.ui.components.displayName
import com.example.ui.components.expressivePressScale
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.LocalPalettePreset
import com.example.ui.theme.PugillaresMotion
import com.example.ui.theme.palette
import com.example.ui.viewmodel.NotesUiState

/**
 * Clean Keep-style Search screen featuring circular periwinkle category filters
 * (Types, Labels, Colors) before showing reactive FTS4 search results.
 */
@OptIn(ExperimentalLayoutApi::class, ExperimentalSharedTransitionApi::class)
@Composable
fun SearchScreen(
    uiState: NotesUiState,
    onBack: () -> Unit,
    onQueryChange: (String) -> Unit,
    onSelectType: (NoteType?) -> Unit,
    onSelectPinnedFilter: () -> Unit,
    onSelectLabel: (String?) -> Unit,
    onSelectColor: (NoteColorKey?) -> Unit,
    onClearAllFilters: () -> Unit,
    onOpenNote: (String) -> Unit,
    onToggleChecklistItem: (itemId: String, checked: Boolean) -> Unit,
    modifier: Modifier = Modifier,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
    boundsTransform: BoundsTransform? = null
) {
    val focusRequester = remember { FocusRequester() }
    val isDark = LocalIsDarkTheme.current
    val preset = LocalPalettePreset.current

    LaunchedEffect(Unit) {
        if (!uiState.hasActiveSearchCriteria) {
            runCatching { focusRequester.requestFocus() }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top search input bar (matching screenshot 4 & 8)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 900.dp)
                .height(56.dp)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    onClearAllFilters()
                    onBack()
                },
                modifier = Modifier.testTag("search_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.editor_back),
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }

            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (uiState.searchQuery.isEmpty()) {
                    Text(
                        text = stringResource(R.string.search_placeholder),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                BasicTextField(
                    value = uiState.searchQuery,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                        .testTag("search_input")
                )
            }

            if (uiState.hasActiveSearchCriteria) {
                IconButton(
                    onClick = onClearAllFilters,
                    modifier = Modifier.testTag("search_clear_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.search_clear),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        AnimatedContent(
            targetState = uiState.hasActiveSearchCriteria,
            transitionSpec = {
                fadeIn(PugillaresMotion.fastEffectsFloat) togetherWith
                    fadeOut(PugillaresMotion.fastEffectsFloat)
            },
            label = "search_mode",
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) { hasActiveCriteria ->
            if (!hasActiveCriteria) {
                // Structured visual category browser matching Google Keep screenshots
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 900.dp),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(26.dp)
                ) {
                    item(key = "search_types") {
                        SearchSectionBlock(title = stringResource(R.string.search_types)) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(18.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                SearchCircleCategory(
                                    label = stringResource(R.string.filter_checklists),
                                    icon = Icons.Outlined.CheckBox,
                                    tag = "search_type_checklists",
                                    onClick = { onSelectType(NoteType.CHECKLIST) }
                                )
                                SearchCircleCategory(
                                    label = stringResource(R.string.filter_text_notes),
                                    icon = Icons.Outlined.Notes,
                                    tag = "search_type_notes",
                                    onClick = { onSelectType(NoteType.TEXT) }
                                )
                                SearchCircleCategory(
                                    label = stringResource(R.string.filter_pinned),
                                    icon = Icons.Outlined.PushPin,
                                    tag = "search_type_pinned",
                                    onClick = onSelectPinnedFilter
                                )
                            }
                        }
                    }

                    if (uiState.labels.isNotEmpty()) {
                        item(key = "search_labels") {
                            SearchSectionBlock(title = stringResource(R.string.search_labels)) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    uiState.labels.forEach { label ->
                                        SearchCircleCategory(
                                            label = label.name,
                                            icon = Icons.Outlined.Label,
                                            tag = "search_label_${label.id}",
                                            onClick = { onSelectLabel(label.id) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item(key = "search_colors") {
                        SearchSectionBlock(title = stringResource(R.string.search_colors)) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                NoteColorKey.entries.forEach { colorKey ->
                                    val pal = colorKey.palette(preset)
                                    val isDefault = colorKey == NoteColorKey.PARCHMENT
                                    Surface(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("search_color_${colorKey.key}")
                                            .clickable { onSelectColor(colorKey) },
                                        shape = CircleShape,
                                        color = if (isDark) pal.darkBg else pal.swatchLight,
                                        border = BorderStroke(
                                            width = 1.dp,
                                            color = if (isDark) pal.darkBorder else pal.lightBorder
                                        )
                                    ) {
                                        if (isDefault) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Outlined.FormatColorReset,
                                                    contentDescription = colorKey.displayName(),
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Active chips row + matching masonry grid results
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 900.dp)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        uiState.selectedTypeFilter?.let { type ->
                            InputChip(
                                selected = true,
                                onClick = { onSelectType(null) },
                                label = {
                                    Text(
                                        stringResource(
                                            if (type == NoteType.CHECKLIST) R.string.filter_checklists
                                            else R.string.filter_text_notes
                                        )
                                    )
                                },
                                trailingIcon = { Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            )
                        }
                        if (uiState.activeFilter == NoteFilter.PINNED) {
                            InputChip(
                                selected = true,
                                onClick = onSelectPinnedFilter,
                                label = { Text(stringResource(R.string.filter_pinned)) },
                                trailingIcon = { Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            )
                        }
                        uiState.selectedLabelId?.let { id ->
                            val labelName = uiState.labels.firstOrNull { it.id == id }?.name ?: return@let
                            InputChip(
                                selected = true,
                                onClick = { onSelectLabel(null) },
                                label = { Text(labelName) },
                                trailingIcon = { Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            )
                        }
                        uiState.selectedColorFilter?.let { color ->
                            InputChip(
                                selected = true,
                                onClick = { onSelectColor(null) },
                                label = { Text(color.displayName()) },
                                trailingIcon = { Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            )
                        }
                    }

                    if (uiState.searchResults.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .padding(horizontal = 32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = stringResource(R.string.empty_search_title),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = stringResource(R.string.empty_search_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        NotesStaggeredGrid(
                            pinned = emptyList(),
                            others = uiState.searchResults,
                            selectedIds = emptySet(),
                            isSelectionMode = false,
                            applyStatusBarInsets = false,
                            topExtraPadding = 6.dp,
                            onOpenNote = onOpenNote,
                            onToggleSelection = {},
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
            }
        }
    }
}

@Composable
private fun SearchSectionBlock(
    title: String,
    content: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        content()
    }
}

@Composable
private fun SearchCircleCategory(
    label: String,
    icon: ImageVector,
    tag: String,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .width(68.dp)
            .expressivePressScale(interaction, pressedScale = 0.9f)
            .testTag(tag)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
    ) {
        Surface(
            modifier = Modifier.size(56.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}
