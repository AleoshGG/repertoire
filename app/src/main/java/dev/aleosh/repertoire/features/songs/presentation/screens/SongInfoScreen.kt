package dev.aleosh.repertoire.features.songs.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.aleosh.repertoire.core.theme.RepertoireBackgroundBox
import dev.aleosh.repertoire.core.theme.RepertoireTheme
import dev.aleosh.repertoire.core.ui.components.RepertoireBackTopBar
import dev.aleosh.repertoire.core.ui.components.RepertoirePrimaryButton
import dev.aleosh.repertoire.features.songs.presentation.components.EditorAutoSavePill
import dev.aleosh.repertoire.features.songs.presentation.components.LiturgicalMetadataCard
import dev.aleosh.repertoire.features.songs.presentation.components.SongCharacteristicsFlowSection
import dev.aleosh.repertoire.features.songs.presentation.components.SongEditorTwoStepBar
import dev.aleosh.repertoire.features.songs.presentation.components.SongInfoSummaryBar
import dev.aleosh.repertoire.features.songs.presentation.model.AutoSaveStatus
import dev.aleosh.repertoire.features.songs.presentation.model.SongDraftState

/**
 * Step 2 metadata form matching `EDITAR CANTO 01 - Información` (`48:1436`).
 */
@Composable
fun SongInfoScreen(
    draft: SongDraftState,
    autoSaveStatus: AutoSaveStatus,
    onDraftChange: (SongDraftState) -> Unit,
    onManualSaveClick: () -> Unit,
    onBackClick: () -> Unit,
    onSaveSongClick: () -> Unit,
    onStepSelected: (Int) -> Unit = {}
) {
    val dimens = RepertoireTheme.dimens

    RepertoireBackgroundBox(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = dimens.contentMaxWidth)
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = dimens.screenHorizontal, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                RepertoireBackTopBar(
                    title = "Editar",
                    onBackClick = onBackClick,
                    trailingAction = {
                        EditorAutoSavePill(
                            status = autoSaveStatus,
                            onClick = onManualSaveClick
                        )
                    }
                )

                SongEditorTwoStepBar(
                    currentStep = 2,
                    onStepSelected = onStepSelected
                )

                SongInfoSummaryBar(
                    title = draft.title,
                    musicalKey = draft.musicalKey
                )

                LiturgicalMetadataCard(
                    isLiturgical = draft.isLiturgical,
                    liturgicalSeason = draft.liturgicalSeason,
                    songType = draft.songType,
                    onLiturgicalChange = { onDraftChange(draft.copy(isLiturgical = it)) },
                    onSeasonSelected = { onDraftChange(draft.copy(liturgicalSeason = it)) },
                    onSongTypeSelected = { onDraftChange(draft.copy(songType = it)) }
                )

                SongCharacteristicsFlowSection(
                    draft = draft,
                    onDraftChange = onDraftChange
                )
            }

            val isCompactPhone = LocalConfiguration.current.screenWidthDp < 600
            Column(
                modifier = Modifier
                    .widthIn(max = dimens.contentMaxWidth)
                    .fillMaxWidth()
                    .padding(
                        horizontal = if (isCompactPhone) 16.dp else dimens.screenHorizontal,
                        vertical = 14.dp
                    )
            ) {
                RepertoirePrimaryButton(
                    text = "Guardar canto",
                    onClick = onSaveSongClick
                )
            }
        }
    }
}

@Preview(name = "EDITAR CANTO 01 - Información", showBackground = true, widthDp = 430, heightDp = 932)
@Composable
private fun SongInfoScreenPreview() {
    RepertoireTheme {
        SongInfoScreen(
            draft = SongDraftState(),
            autoSaveStatus = AutoSaveStatus.Saved,
            onDraftChange = {},
            onManualSaveClick = {},
            onBackClick = {},
            onSaveSongClick = {}
        )
    }
}
