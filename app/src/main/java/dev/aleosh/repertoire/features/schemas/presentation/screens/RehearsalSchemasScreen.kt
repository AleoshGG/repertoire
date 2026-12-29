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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.aleosh.repertoire.core.theme.RepertoireBackgroundBox
import dev.aleosh.repertoire.core.theme.RepertoireTheme
import dev.aleosh.repertoire.core.ui.components.RepertoireBackTopBar
import dev.aleosh.repertoire.core.ui.components.RepertoireGlassSegmentedTabs
import dev.aleosh.repertoire.features.schemas.presentation.components.RehearsalSchemasListCard
import dev.aleosh.repertoire.features.schemas.presentation.components.RehearsalSongsListCard
import dev.aleosh.repertoire.features.schemas.presentation.components.RehearsalTab
import dev.aleosh.repertoire.features.schemas.presentation.model.PublishedSchemaItem
import dev.aleosh.repertoire.features.schemas.presentation.model.SchemaMockData
import dev.aleosh.repertoire.features.songs.presentation.model.RepertoireSongItem
import dev.aleosh.repertoire.features.songs.presentation.model.SongMockData

@Composable
fun RehearsalSchemasScreen(
    schemas: List<PublishedSchemaItem> = SchemaMockData.publishedSchemas,
    songs: List<RepertoireSongItem> = SongMockData.repertoireSongs,
    initialTab: RehearsalTab = RehearsalTab.Schemas,
    onBackClick: () -> Unit = {},
    onSchemaClick: (PublishedSchemaItem) -> Unit = {},
    onSongClick: (RepertoireSongItem) -> Unit = {}
) {
    val dimens = RepertoireTheme.dimens
    var selectedTab by rememberSaveable(initialTab) { mutableStateOf(initialTab) }

    RepertoireBackgroundBox(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = dimens.screenHorizontal, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = dimens.contentMaxWidth)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                RepertoireBackTopBar(
                    title = "Ensayar",
                    onBackClick = onBackClick
                )

                RepertoireGlassSegmentedTabs(
                    options = RehearsalTab.entries,
                    selectedOption = selectedTab,
                    labelForOption = { it.label },
                    onOptionSelected = { selectedTab = it },
                    height = 48.dp
                )

                when (selectedTab) {
                    RehearsalTab.Schemas -> {
                        RehearsalSchemasListCard(
                            schemas = schemas,
                            onSchemaClick = onSchemaClick
                        )
                    }
                    RehearsalTab.Songs -> {
                        RehearsalSongsListCard(
                            songs = songs,
                            onSongClick = onSongClick
                        )
                    }
                }
            }
        }
    }
}

@Preview(name = "ENSAYAR ESQUEMAS 01", showBackground = true, widthDp = 430, heightDp = 932)
@Composable
private fun RehearsalSchemasTabPreview() {
    RepertoireTheme {
        RehearsalSchemasScreen(initialTab = RehearsalTab.Schemas)
    }
}

@Preview(name = "ENSAYAR CANTOS 01", showBackground = true, widthDp = 430, heightDp = 932)
@Composable
private fun RehearsalSongsTabPreview() {
    RepertoireTheme {
        RehearsalSchemasScreen(initialTab = RehearsalTab.Songs)
    }
}
