package dev.aleosh.repertoire.features.songs.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.aleosh.repertoire.core.ui.components.RepertoireSelectField
import dev.aleosh.repertoire.features.songs.presentation.model.SongDraftState
import dev.aleosh.repertoire.features.songs.presentation.model.SongMockData

@Composable
fun MusicalKeySelectorRow(
    selectedKey: String,
    onKeySelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Tonalidad base",
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "Sugiere acordes en paso 3",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11.sp
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SongMockData.musicalKeys.forEach { keyName ->
                val isSelected = keyName == selectedKey
                val bgColor by animateColorAsState(
                    targetValue = if (isSelected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        ChipUnselectedBg
                    },
                    animationSpec = tween(160),
                    label = "key chip bg"
                )
                val borderColor = if (isSelected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    ChipUnselectedBorder
                }

                Text(
                    text = keyName,
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    fontSize = 14.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(bgColor)
                        .border(width = 1.dp, color = borderColor, shape = RoundedCornerShape(10.dp))
                        .clickable { onKeySelected(keyName) }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
fun LiturgicalSectionCard(
    draft: SongDraftState,
    onDraftChange: (SongDraftState) -> Unit,
    modifier: Modifier = Modifier
) {
    val cardBorder by animateColorAsState(
        targetValue = if (draft.isLiturgical) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
        } else {
            CardBorderColor
        },
        animationSpec = tween(220),
        label = "liturgical card border"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(CardSurfaceColor)
            .border(width = 1.dp, color = cardBorder, shape = RoundedCornerShape(14.dp))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Es un canto litúrgico",
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Se usa en la misa o celebración litúrgica",
                    modifier = Modifier.padding(top = 2.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Switch(
                checked = draft.isLiturgical,
                onCheckedChange = { onDraftChange(draft.copy(isLiturgical = it)) },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                    checkedTrackColor = MaterialTheme.colorScheme.primary,
                    uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    uncheckedTrackColor = Color(0xFF2B2A31),
                    uncheckedBorderColor = CardBorderColor
                )
            )
        }

        AnimatedVisibility(
            visible = draft.isLiturgical,
            enter = expandVertically(tween(240)) + fadeIn(tween(200)),
            exit = shrinkVertically(tween(220)) + fadeOut(tween(150))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                HorizontalDivider(thickness = 1.dp, color = CardBorderColor)
                RepertoireSelectField(
                    label = "Tiempo litúrgico",
                    selectedValue = draft.liturgicalSeason,
                    options = SongMockData.liturgicalSeasons,
                    onOptionSelected = { onDraftChange(draft.copy(liturgicalSeason = it)) }
                )
                RepertoireSelectField(
                    label = "Momento litúrgico",
                    selectedValue = draft.songType,
                    options = SongMockData.songTypes,
                    onOptionSelected = { onDraftChange(draft.copy(songType = it)) }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SongCharacteristicsSection(
    draft: SongDraftState,
    onDraftChange: (SongDraftState) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Características y usos del canto",
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = "Puedes marcar varias opciones aunque sea un canto litúrgico",
            modifier = Modifier.padding(top = 2.dp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 12.sp,
            lineHeight = 16.sp
        )

        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CharacteristicFilterChip(
                label = "Adoración al Santísimo",
                selected = draft.usedInAdoration,
                onSelectedChange = { onDraftChange(draft.copy(usedInAdoration = it)) }
            )
            CharacteristicFilterChip(
                label = "Meditación",
                selected = draft.usedInMeditation,
                onSelectedChange = { onDraftChange(draft.copy(usedInMeditation = it)) }
            )
            CharacteristicFilterChip(
                label = "Rosarios",
                selected = draft.usedInRosary,
                onSelectedChange = { onDraftChange(draft.copy(usedInRosary = it)) }
            )
            CharacteristicFilterChip(
                label = "Animación",
                selected = draft.usedInAnimation,
                onSelectedChange = { onDraftChange(draft.copy(usedInAnimation = it)) }
            )
            CharacteristicFilterChip(
                label = "Procesiones",
                selected = draft.usedInProcessions,
                onSelectedChange = { onDraftChange(draft.copy(usedInProcessions = it)) }
            )
            CharacteristicFilterChip(
                label = "Diferentes usos",
                selected = draft.differentUses,
                onSelectedChange = { onDraftChange(draft.copy(differentUses = it)) }
            )
        }

        AnimatedVisibility(
            visible = draft.usedInRosary,
            enter = expandVertically(tween(240)) + fadeIn(tween(200)),
            exit = shrinkVertically(tween(220)) + fadeOut(tween(150))
        ) {
            RepertoireSelectField(
                label = "Tipo de rosario",
                selectedValue = draft.rosaryType,
                options = SongMockData.rosaryTypes,
                onOptionSelected = { onDraftChange(draft.copy(rosaryType = it)) },
                modifier = Modifier.padding(top = 16.dp)
            )
        }
    }
}

@Composable
private fun CharacteristicFilterChip(
    label: String,
    selected: Boolean,
    onSelectedChange: (Boolean) -> Unit
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primaryContainer else ChipUnselectedBg,
        animationSpec = tween(160),
        label = "chip bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else ChipUnselectedBorder,
        animationSpec = tween(160),
        label = "chip border"
    )

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .border(width = 1.dp, color = borderColor, shape = RoundedCornerShape(10.dp))
            .toggleable(
                value = selected,
                onValueChange = onSelectedChange,
                role = Role.Checkbox
            )
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (selected) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                modifier = Modifier.size(15.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(
            text = label,
            color = if (selected) {
                MaterialTheme.colorScheme.onBackground
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

private val CardSurfaceColor = Color(0xFF17171B)
private val CardBorderColor = Color(0xFF2B2A32)
private val ChipUnselectedBg = Color(0xFF1A191F)
private val ChipUnselectedBorder = Color(0xFF302F38)
