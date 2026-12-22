package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.NotePalettePreset
import com.example.ui.theme.AllCuratedPalettes
import com.example.ui.theme.CuratedPaletteTheme
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.PugillaresMotion
import com.example.ui.theme.themeDefinition

@Composable
fun NotePalettePreset.displayName(): String = when (this) {
    NotePalettePreset.CLASSIC -> stringResource(R.string.palette_classic_name)
    NotePalettePreset.BOTANICAL -> stringResource(R.string.palette_botanical_name)
    NotePalettePreset.WARM_PAPER -> stringResource(R.string.palette_paper_name)
    NotePalettePreset.COASTAL -> stringResource(R.string.palette_coastal_name)
    NotePalettePreset.MONO -> stringResource(R.string.palette_mono_name)
}

@Composable
fun NotePalettePreset.subtitle(): String = when (this) {
    NotePalettePreset.CLASSIC -> stringResource(R.string.palette_classic_desc)
    NotePalettePreset.BOTANICAL -> stringResource(R.string.palette_botanical_desc)
    NotePalettePreset.WARM_PAPER -> stringResource(R.string.palette_paper_desc)
    NotePalettePreset.COASTAL -> stringResource(R.string.palette_coastal_desc)
    NotePalettePreset.MONO -> stringResource(R.string.palette_mono_desc)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PalettePickerSheet(
    selectedPreset: NotePalettePreset,
    glassEnabled: Boolean,
    onSelectPreset: (NotePalettePreset) -> Unit,
    onToggleGlass: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val activeTheme = selectedPreset.themeDefinition()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.palette_sheet_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Live mini preview showing frosted-glass chrome over matte harmonized cards
            PaletteGlassPreview(
                paletteTheme = activeTheme,
                isDark = isDark
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AllCuratedPalettes.forEach { entry ->
                    PalettePresetRow(
                        theme = entry,
                        isSelected = entry.preset == selectedPreset,
                        isDark = isDark,
                        onClick = { onSelectPreset(entry.preset) }
                    )
                }
            }

            // Glassmorphism toggle so user can compare frosted chrome vs. solid matte pills
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggleGlass(!glassEnabled) }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.palette_glass_title),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.palette_glass_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Switch(
                        checked = glassEnabled,
                        onCheckedChange = onToggleGlass,
                        modifier = Modifier.testTag("toggle_glass_switch")
                    )
                }
            }
        }
    }
}

@Composable
private fun PaletteGlassPreview(
    paletteTheme: CuratedPaletteTheme,
    isDark: Boolean
) {
    val bg by animateColorAsState(
        targetValue = if (isDark) paletteTheme.darkScheme.background else paletteTheme.lightScheme.background,
        animationSpec = PugillaresMotion.defaultEffectsSpec,
        label = "preview_bg"
    )
    val swatches = if (isDark) paletteTheme.previewSwatchesDark else paletteTheme.previewSwatchesLight
    val accent by animateColorAsState(
        targetValue = if (isDark) paletteTheme.darkScheme.primary else paletteTheme.lightScheme.primary,
        animationSpec = PugillaresMotion.defaultEffectsSpec,
        label = "preview_accent"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(92.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(bg)
            .padding(horizontal = 10.dp)
    ) {
        // Matte pastel note cards sitting underneath
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(bottom = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            swatches.take(3).forEachIndexed { idx, color ->
                val animatedCardColor by animateColorAsState(
                    targetValue = color,
                    animationSpec = PugillaresMotion.defaultEffectsSpec,
                    label = "preview_card_$idx"
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = animatedCardColor,
                    border = BorderStroke(
                        1.dp,
                        if (isDark) paletteTheme.darkScheme.outlineVariant else paletteTheme.lightScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(if (idx == 1) 66.dp else 56.dp)
                ) {}
            }
        }

        // Frosted-glass neutral floating pill on top
        GlassChromeSurface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp)
                .height(38.dp)
                .align(Alignment.TopCenter),
            shape = CircleShape,
            elevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = stringResource(R.string.palette_preview_caption),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isDark) paletteTheme.darkScheme.onSurfaceVariant else paletteTheme.lightScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun PalettePresetRow(
    theme: CuratedPaletteTheme,
    isSelected: Boolean,
    isDark: Boolean,
    onClick: () -> Unit
) {
    val swatches = if (isDark) theme.previewSwatchesDark else theme.previewSwatchesLight
    val accent = if (isDark) theme.darkScheme.primary else theme.lightScheme.primary
    val borderColor = if (isSelected) MaterialTheme.colorScheme.primary
    else MaterialTheme.colorScheme.outlineVariant

    val interaction = remember { MutableInteractionSource() }
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)
        else MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(if (isSelected) 2.dp else 1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .expressivePressScale(interaction, pressedScale = 0.97f)
            .testTag("palette_preset_${theme.preset.key}")
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Harmonized swatch stack
            Row(horizontalArrangement = Arrangement.spacedBy((-6).dp)) {
                swatches.forEach { swatch ->
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(swatch)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(accent)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = theme.preset.displayName(),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = theme.preset.subtitle(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (isSelected) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
