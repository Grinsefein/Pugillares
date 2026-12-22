package com.example.ui.components

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckBoxOutlineBlank
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ChecklistItem
import com.example.data.model.NoteItem
import com.example.data.model.NoteType
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.LocalPalettePreset
import com.example.ui.theme.PugillaresMotion
import com.example.ui.theme.palette

private val DefaultCardShape = RoundedCornerShape(16.dp)
private val SelectedCardShape = RoundedCornerShape(24.dp)
private val DefaultBorderWidth = 1.dp
private val SelectedBorderWidth = 2.5.dp
private val LabelChipShape = RoundedCornerShape(6.dp)

@OptIn(
    ExperimentalFoundationApi::class,
    ExperimentalLayoutApi::class,
    ExperimentalSharedTransitionApi::class
)
@Composable
fun NoteCard(
    note: NoteItem,
    isSelected: Boolean,
    isSelectionMode: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onToggleChecklistItem: (itemId: String, checked: Boolean) -> Unit,
    modifier: Modifier = Modifier,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
    boundsTransform: BoundsTransform? = null
) {
    val isDark = LocalIsDarkTheme.current
    val preset = LocalPalettePreset.current
    val haptic = LocalHapticFeedback.current
    val palette = note.colorKey.palette(preset)

    // Single deferred GPU-layer animation per card (zero recompositions during scale!)
    val cardScale = animateFloatAsState(
        targetValue = if (isSelected) 0.95f else 1f,
        animationSpec = PugillaresMotion.fastSpatialFloat,
        label = "card_scale"
    )

    val containerColor = if (isDark) palette.darkBg else palette.lightBg
    val borderColor = if (isSelected) MaterialTheme.colorScheme.primary
    else if (isDark) palette.darkBorder else palette.lightBorder
    val cardShape = if (isSelected) SelectedCardShape else DefaultCardShape
    val borderWidth = if (isSelected) SelectedBorderWidth else DefaultBorderWidth

    val pendingDesc = stringResource(R.string.cd_pending_sync)
    val pinnedDesc = stringResource(R.string.cd_pinned_note)

    val sharedContainerModifier = if (
        sharedTransitionScope != null &&
        animatedVisibilityScope != null &&
        boundsTransform != null
    ) {
        with(sharedTransitionScope) {
            Modifier.sharedBounds(
                sharedContentState = rememberSharedContentState(key = "note-container-${note.id}"),
                animatedVisibilityScope = animatedVisibilityScope,
                boundsTransform = boundsTransform,
                clipInOverlayDuringTransition = OverlayClip(cardShape)
            )
        }
    } else {
        Modifier
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                val s = cardScale.value
                scaleX = s
                scaleY = s
            }
            .then(sharedContainerModifier)
            .clip(cardShape)
            .testTag("note_card_${note.id}")
            .combinedClickable(
                onClick = onClick,
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onLongClick()
                }
            ),
        shape = cardShape,
        color = containerColor,
        border = BorderStroke(borderWidth, borderColor),
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 13.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (note.title.isNotBlank() || isSelected || note.isPinned || note.isDirty) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (note.title.isNotBlank()) {
                        val titleSharedModifier = if (
                            sharedTransitionScope != null &&
                            animatedVisibilityScope != null &&
                            boundsTransform != null
                        ) {
                            with(sharedTransitionScope) {
                                Modifier
                                    .sharedElement(
                                        sharedContentState = rememberSharedContentState(key = "note-title-${note.id}"),
                                        animatedVisibilityScope = animatedVisibilityScope,
                                        boundsTransform = boundsTransform
                                    )
                                    .skipToLookaheadSize()
                            }
                        } else {
                            Modifier
                        }
                        Text(
                            text = note.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .weight(1f)
                                .then(titleSharedModifier)
                        )
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }

                    if (isSelected || note.isPinned || note.isDirty) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(start = 4.dp, top = 2.dp)
                        ) {
                            if (note.isDirty) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.7f))
                                        .semantics { contentDescription = pendingDesc }
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            } else if (note.isPinned) {
                                Icon(
                                    imageVector = Icons.Rounded.PushPin,
                                    contentDescription = pinnedDesc,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }

            when (note.noteType) {
                NoteType.TEXT -> {
                    if (note.content.isNotBlank()) {
                        Text(
                            text = note.content,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                            maxLines = 9,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                NoteType.CHECKLIST -> {
                    val previewItems = note.checklistItems.take(8)
                    val remaining = (note.checklistItems.size - previewItems.size).coerceAtLeast(0)
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        previewItems.forEach { item ->
                            CompactChecklistPreviewRow(item = item)
                        }
                        if (remaining > 0) {
                            Text(
                                text = stringResource(R.string.cd_checklist_more, remaining),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }
                }
            }

            if (note.labels.isNotEmpty()) {
                Spacer(modifier = Modifier.height(1.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    note.labels.take(3).forEach { label ->
                        Surface(
                            shape = LabelChipShape,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                        ) {
                            Text(
                                text = label.name,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    if (note.labels.size > 3) {
                        Text(
                            text = "+${note.labels.size - 3}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.align(Alignment.CenterVertically)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactChecklistPreviewRow(item: ChecklistItem) {
    val textAlpha = if (item.isChecked) 0.5f else 0.88f
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (item.isChecked) Icons.Rounded.CheckBox else Icons.Outlined.CheckBoxOutlineBlank,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurface.copy(
                alpha = if (item.isChecked) 0.48f else 0.72f
            ),
            modifier = Modifier.size(15.dp)
        )
        Spacer(modifier = Modifier.width(7.dp))
        Text(
            text = item.text,
            style = MaterialTheme.typography.bodyMedium.copy(
                textDecoration = if (item.isChecked) TextDecoration.LineThrough else TextDecoration.None
            ),
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = textAlpha),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}
