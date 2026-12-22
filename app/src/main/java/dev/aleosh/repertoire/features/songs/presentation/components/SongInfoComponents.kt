package dev.aleosh.repertoire.features.songs.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.aleosh.repertoire.core.theme.RepertoireTheme
import dev.aleosh.repertoire.core.ui.components.RepertoireGlassMenu
import dev.aleosh.repertoire.core.ui.components.RepertoireGlassMenuItem
import dev.aleosh.repertoire.features.songs.presentation.model.SongDraftState
import dev.aleosh.repertoire.features.songs.presentation.model.SongMockData

/**
 * Compact song summary bar matching `EDITAR CANTO 01 - Información` (`48:1436`):
 * pink note icon + song title + right key badge `[G]`.
 */
@Composable
fun SongInfoSummaryBar(
    title: String,
    musicalKey: String,
    modifier: Modifier = Modifier
) {
    val colors = RepertoireTheme.colors
    val shapes = RepertoireTheme.shapes
    val primary = MaterialTheme.colorScheme.primary

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shapes.searchBar)
            .background(colors.cardSurface)
            .border(RepertoireTheme.dimens.borderThin, colors.borderSubtle, shapes.searchBar)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = Icons.Filled.MusicNote,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = primary
        )
        Text(
            text = title.trim().ifBlank { "Canto sin título" },
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(colors.selectedSurface)
                .border(1.dp, primary.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                .padding(horizontal = 10.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = musicalKey.ifBlank { "G" },
                style = RepertoireTheme.typography.keyBadge,
                color = colors.chordAccent
            )
        }
    }
}

/**
 * Liturgical metadata card matching `EDITAR CANTO 01 - Información`:
 * toggle switch "Es un canto litúrgico" + collapsible Tiempo litúrgico & Momento litúrgico dropdowns.
 */
@Composable
fun LiturgicalMetadataCard(
    isLiturgical: Boolean,
    liturgicalSeason: String,
    songType: String,
    onLiturgicalChange: (Boolean) -> Unit,
    onSeasonSelected: (String) -> Unit,
    onSongTypeSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = RepertoireTheme.colors
    val shapes = RepertoireTheme.shapes
    val primary = MaterialTheme.colorScheme.primary

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shapes.card)
            .background(colors.cardSurface)
            .border(
                width = RepertoireTheme.dimens.borderThin,
                color = if (isLiturgical) primary.copy(alpha = 0.42f) else colors.borderSubtle,
                shape = shapes.card
            )
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "Es un canto litúrgico",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.textPrimary
                )
                Text(
                    text = "Se usa en la misa o celebración",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textMuted
                )
            }

            Switch(
                checked = isLiturgical,
                onCheckedChange = onLiturgicalChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = primary,
                    uncheckedThumbColor = colors.textSecondary,
                    uncheckedTrackColor = colors.inputSurface,
                    uncheckedBorderColor = colors.borderStrong
                )
            )
        }

        AnimatedVisibility(
            visible = isLiturgical,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                HorizontalDivider(
                    thickness = RepertoireTheme.dimens.dividerThickness,
                    color = colors.divider
                )
                MetadataDropdownField(
                    label = "Tiempo litúrgico",
                    selectedValue = liturgicalSeason,
                    options = SongMockData.liturgicalSeasons,
                    onOptionSelected = onSeasonSelected
                )
                MetadataDropdownField(
                    label = "Momento litúrgico",
                    selectedValue = songType,
                    options = SongMockData.songTypes,
                    onOptionSelected = onSongTypeSelected
                )
            }
        }
    }
}

@Composable
private fun MetadataDropdownField(
    label: String,
    selectedValue: String,
    options: List<String>,
    onOptionSelected: (String) -> Unit
) {
    val colors = RepertoireTheme.colors
    val shapes = RepertoireTheme.shapes
    var expanded by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = colors.textSecondary
        )
        Box(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(RepertoireTheme.dimens.inputHeight)
                    .clip(shapes.control)
                    .background(colors.inputSurface)
                    .border(RepertoireTheme.dimens.borderThin, colors.borderStrong, shapes.control)
                    .clickable { expanded = true }
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = selectedValue,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "Seleccionar $label",
                    modifier = Modifier.size(20.dp),
                    tint = colors.textSecondary
                )
            }

            RepertoireGlassMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                options.forEach { option ->
                    RepertoireGlassMenuItem(
                        text = option,
                        icon = Icons.Rounded.Check,
                        isHighlighted = option == selectedValue,
                        onClick = {
                            expanded = false
                            onOptionSelected(option)
                        }
                    )
                }
            }
        }
    }
}

/**
 * Multi-select characteristics FlowRow matching `EDITAR CANTO 01 - Información` (`48:1436`).
 * Note: "Rosarios" stays disabled per prior user preference.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SongCharacteristicsFlowSection(
    draft: SongDraftState,
    onDraftChange: (SongDraftState) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = RepertoireTheme.colors

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = "Características y usos del canto",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = colors.textPrimary
            )
            Text(
                text = "Selecciona todas las que apliquen",
                style = MaterialTheme.typography.bodySmall,
                color = colors.textMuted
            )
        }

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CharacteristicToggleChip(
                label = "Adoración al Santísimo",
                selected = draft.usedInAdoration,
                onClick = { onDraftChange(draft.copy(usedInAdoration = !draft.usedInAdoration)) }
            )
            CharacteristicToggleChip(
                label = "Meditación",
                selected = draft.usedInMeditation,
                onClick = { onDraftChange(draft.copy(usedInMeditation = !draft.usedInMeditation)) }
            )
            CharacteristicToggleChip(
                label = "Rosarios",
                selected = draft.usedInRosary,
                onClick = { onDraftChange(draft.copy(usedInRosary = !draft.usedInRosary)) }
            )
            CharacteristicToggleChip(
                label = "Animación",
                selected = draft.usedInAnimation,
                onClick = { onDraftChange(draft.copy(usedInAnimation = !draft.usedInAnimation)) }
            )
            CharacteristicToggleChip(
                label = "Procesiones",
                selected = draft.usedInProcessions,
                onClick = { onDraftChange(draft.copy(usedInProcessions = !draft.usedInProcessions)) }
            )
            CharacteristicToggleChip(
                label = "Diferentes usos",
                selected = draft.differentUses,
                onClick = { onDraftChange(draft.copy(differentUses = !draft.differentUses)) }
            )
        }

        AnimatedVisibility(
            visible = draft.usedInRosary,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            MetadataDropdownField(
                label = "Tipo de rosario",
                selectedValue = draft.rosaryType,
                options = SongMockData.rosaryTypes,
                onOptionSelected = { onDraftChange(draft.copy(rosaryType = it)) }
            )
        }
    }
}

@Composable
private fun CharacteristicToggleChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    enabled: Boolean = true
) {
    val colors = RepertoireTheme.colors
    val primary = MaterialTheme.colorScheme.primary
    val chipShape = RoundedCornerShape(11.dp)

    Row(
        modifier = Modifier
            .alpha(if (enabled) 1f else 0.45f)
            .clip(chipShape)
            .background(if (selected) colors.selectedSurface else colors.inputSurface)
            .border(
                width = if (selected) 1.2.dp else 1.dp,
                color = if (selected) primary else colors.borderSubtle,
                shape = chipShape
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (selected) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                modifier = Modifier.size(15.dp),
                tint = primary
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 13.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
            ),
            color = if (selected) colors.textPrimary else colors.textSecondary
        )
    }
}
