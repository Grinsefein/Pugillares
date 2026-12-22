package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.LabelItem
import com.example.data.model.NoteColorKey
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.LocalPalettePreset
import com.example.ui.theme.PugillaresMotion
import com.example.ui.theme.palette

@Composable
fun NoteColorKey.displayName(): String = when (this) {
    NoteColorKey.PARCHMENT -> stringResource(R.string.color_parchment)
    NoteColorKey.HONEY -> stringResource(R.string.color_honey)
    NoteColorKey.TERRACOTTA -> stringResource(R.string.color_terracotta)
    NoteColorKey.SAGE -> stringResource(R.string.color_sage)
    NoteColorKey.SLATE -> stringResource(R.string.color_slate)
    NoteColorKey.LAVENDER -> stringResource(R.string.color_lavender)
    NoteColorKey.SAND -> stringResource(R.string.color_sand)
    NoteColorKey.ROSE -> stringResource(R.string.color_rose)
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ColorPickerSheet(
    selectedColor: NoteColorKey?,
    onSelect: (NoteColorKey) -> Unit,
    onDismiss: () -> Unit,
    onOpenPalettePicker: (() -> Unit)? = null
) {
    val isDark = LocalIsDarkTheme.current
    val preset = LocalPalettePreset.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.editor_color),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (onOpenPalettePicker != null) {
                    TextButton(
                        onClick = {
                            onDismiss()
                            onOpenPalettePicker()
                        },
                        modifier = Modifier.testTag("open_palette_picker_from_colors")
                    ) {
                        Text(stringResource(R.string.palette_change_link))
                    }
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                NoteColorKey.entries.forEach { colorKey ->
                    val pal = colorKey.palette(preset)
                    val isSelected = selectedColor == colorKey
                    val fill = if (isDark) pal.darkBg else pal.swatchLight
                    val border = if (isSelected) MaterialTheme.colorScheme.primary
                    else if (isDark) pal.darkBorder else pal.lightBorder
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .width(72.dp)
                            .testTag("color_swatch_${colorKey.key}")
                            .clickable {
                                onSelect(colorKey)
                                onDismiss()
                            }
                            .padding(vertical = 4.dp)
                    ) {
                        val swatchScale = animateFloatAsState(
                            targetValue = if (isSelected) 1.08f else 1f,
                            animationSpec = PugillaresMotion.emphasizedSpatialFloat,
                            label = "swatch_scale"
                        )
                        Surface(
                            modifier = Modifier
                                .size(48.dp)
                                .graphicsLayer {
                                    val s = swatchScale.value
                                    scaleX = s
                                    scaleY = s
                                },
                            shape = CircleShape,
                            color = fill,
                            border = BorderStroke(if (isSelected) 2.5.dp else 1.dp, border)
                        ) {
                            if (isSelected) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = colorKey.displayName(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LabelAssignSheet(
    allLabels: List<LabelItem>,
    attachedLabelIds: Set<String>,
    onToggleLabel: (String) -> Unit,
    onCreateAndAttach: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var newLabelName by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.labels_dialog_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = newLabelName,
                    onValueChange = { newLabelName = it },
                    placeholder = { Text(stringResource(R.string.labels_new_hint)) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("label_sheet_input")
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        val trimmed = newLabelName.trim()
                        if (trimmed.isNotEmpty()) {
                            onCreateAndAttach(trimmed)
                            newLabelName = ""
                        }
                    },
                    modifier = Modifier.testTag("label_sheet_add_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = stringResource(R.string.labels_add),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            if (allLabels.isEmpty()) {
                Text(
                    text = stringResource(R.string.labels_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                Spacer(modifier = Modifier.height(4.dp))
                allLabels.forEach { label ->
                    val checked = label.id in attachedLabelIds
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("label_assign_row_${label.id}")
                            .clickable { onToggleLabel(label.id) }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = checked,
                            onCheckedChange = { onToggleLabel(label.id) }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = label.name,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}
