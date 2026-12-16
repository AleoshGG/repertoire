package dev.aleosh.repertoire.features.songs.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.aleosh.repertoire.R
import dev.aleosh.repertoire.core.ui.components.RepertoireCheckboxRow
import dev.aleosh.repertoire.core.ui.components.RepertoireImageActionButton
import dev.aleosh.repertoire.core.ui.components.RepertoireSelectField
import dev.aleosh.repertoire.features.songs.presentation.model.SongDraftState
import dev.aleosh.repertoire.features.songs.presentation.model.SongMockData

@Composable
fun LiturgicalCharacteristicsSection(
    draft: SongDraftState,
    onDraftChange: (SongDraftState) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Selecciona las características del canto",
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 15.sp,
            lineHeight = 20.sp
        )
        RepertoireCheckboxRow(
            label = "Es litúrgico",
            description = "El canto se usa en la misa o celebración",
            checked = draft.isLiturgical,
            onCheckedChange = { onDraftChange(draft.copy(isLiturgical = it)) }
        )
        RepertoireSelectField(
            label = "Selecciona al tiempo que pertenece",
            selectedValue = draft.liturgicalSeason,
            options = SongMockData.liturgicalSeasons,
            onOptionSelected = { onDraftChange(draft.copy(liturgicalSeason = it)) },
            enabled = draft.isLiturgical
        )
        RepertoireSelectField(
            label = "Selecciona el tipo",
            selectedValue = draft.songType,
            options = SongMockData.songTypes,
            onOptionSelected = { onDraftChange(draft.copy(songType = it)) },
            enabled = draft.isLiturgical
        )
    }
}

@Composable
fun OtherCharacteristicsSection(
    draft: SongDraftState,
    onDraftChange: (SongDraftState) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = "Marca otras características",
            modifier = Modifier.padding(bottom = 8.dp),
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 15.sp,
            lineHeight = 20.sp
        )
        RepertoireCheckboxRow(
            label = "Es usado en adoración al Santísimo",
            checked = draft.usedInAdoration,
            onCheckedChange = { onDraftChange(draft.copy(usedInAdoration = it)) }
        )
        RepertoireCheckboxRow(
            label = "Es usado en meditación",
            checked = draft.usedInMeditation,
            onCheckedChange = { onDraftChange(draft.copy(usedInMeditation = it)) }
        )
        RepertoireCheckboxRow(
            label = "Es usado en rosarios",
            checked = draft.usedInRosary,
            onCheckedChange = { onDraftChange(draft.copy(usedInRosary = it)) }
        )
        RepertoireSelectField(
            label = "Selecciona el tipo de rosario",
            selectedValue = draft.rosaryType,
            options = SongMockData.rosaryTypes,
            onOptionSelected = { onDraftChange(draft.copy(rosaryType = it)) },
            enabled = draft.usedInRosary,
            modifier = Modifier.padding(vertical = 8.dp)
        )
        RepertoireCheckboxRow(
            label = "Es usado en animación",
            checked = draft.usedInAnimation,
            onCheckedChange = { onDraftChange(draft.copy(usedInAnimation = it)) }
        )
        RepertoireCheckboxRow(
            label = "Es usado en procesiones",
            checked = draft.usedInProcessions,
            onCheckedChange = { onDraftChange(draft.copy(usedInProcessions = it)) }
        )
        RepertoireCheckboxRow(
            label = "Diferentes usos",
            checked = draft.differentUses,
            onCheckedChange = { onDraftChange(draft.copy(differentUses = it)) }
        )
    }
}

@Composable
fun WriteSongActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    RepertoireImageActionButton(
        text = "Escribir Canto",
        imageRes = R.drawable.home_option_02,
        onClick = onClick,
        modifier = modifier,
        textFontSize = 26.sp,
        scrimAlpha = 0.25f
    )
}
