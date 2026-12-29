package dev.aleosh.repertoire.features.schemas.presentation.screens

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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.aleosh.repertoire.core.theme.RepertoireBackgroundBox
import dev.aleosh.repertoire.core.theme.RepertoireTheme
import dev.aleosh.repertoire.core.ui.components.RepertoireBackTopBar
import dev.aleosh.repertoire.features.schemas.presentation.components.OrderedSongsSection
import dev.aleosh.repertoire.features.schemas.presentation.components.PresentationModeBanner
import dev.aleosh.repertoire.features.schemas.presentation.model.SchemaMockData
import dev.aleosh.repertoire.features.schemas.presentation.model.SchemaSongSlot

@Composable
fun WeeklySchemaScreen(
    onBackClick: () -> Unit,
    onPresentationModeClick: (Int) -> Unit,
    screenTitle: String = "Esquema Semanal",
    songs: List<SchemaSongSlot> = SchemaMockData.weeklySchemaSongs
) {
    val dimens = RepertoireTheme.dimens

    RepertoireBackgroundBox(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = dimens.screenHorizontal, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = dimens.contentMaxWidth)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(22.dp)
            ) {
                RepertoireBackTopBar(
                    title = screenTitle,
                    subtitle = "Repasa o entra en modo presentación",
                    onBackClick = onBackClick
                )

                PresentationModeBanner(
                    songCount = songs.size,
                    onClick = { onPresentationModeClick(0) }
                )

                OrderedSongsSection(
                    title = "Cantos ordenados",
                    songs = songs,
                    onSongClick = { slot -> onPresentationModeClick(slot.presentationIndex) }
                )
            }
        }
    }
}

@Preview(name = "ESQUEMA SEMANAL 01", showBackground = true, widthDp = 430, heightDp = 932)
@Composable
private fun WeeklySchemaScreenPreview() {
    RepertoireTheme {
        WeeklySchemaScreen(
            onBackClick = {},
            onPresentationModeClick = {}
        )
    }
}
