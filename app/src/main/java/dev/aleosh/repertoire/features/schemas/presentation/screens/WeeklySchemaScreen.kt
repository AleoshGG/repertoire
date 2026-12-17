package dev.aleosh.repertoire.features.schemas.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.aleosh.repertoire.core.theme.RepertoireTheme
import dev.aleosh.repertoire.core.ui.components.RepertoireBackTopBar
import dev.aleosh.repertoire.core.ui.components.RepertoireSectionHeader
import dev.aleosh.repertoire.features.home.presentation.components.HomeAdaptiveNavigationLayout
import dev.aleosh.repertoire.features.home.presentation.components.HomeNavigationItem
import dev.aleosh.repertoire.features.schemas.presentation.components.OrderedSongsSection
import dev.aleosh.repertoire.features.schemas.presentation.components.PresentationModeBanner
import dev.aleosh.repertoire.features.schemas.presentation.model.SchemaMockData
import dev.aleosh.repertoire.features.schemas.presentation.model.SchemaSongSlot

@Composable
fun WeeklySchemaScreen(
    onBackClick: () -> Unit,
    onPresentationModeClick: (Int) -> Unit,
    onNavigateHome: () -> Unit,
    onNavigateRepertoire: () -> Unit = {},
    screenTitle: String = "Esquema Semanal",
    songs: List<SchemaSongSlot> = SchemaMockData.weeklySchemaSongs
) {
    var selectedItem by rememberSaveable { mutableStateOf(HomeNavigationItem.Home) }

    HomeAdaptiveNavigationLayout(
        selectedItem = selectedItem,
        onItemSelected = { item ->
            when (item) {
                HomeNavigationItem.Home -> onNavigateHome()
                HomeNavigationItem.Repertoire -> onNavigateRepertoire()
                else -> selectedItem = item
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 32.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
            ) {
                RepertoireBackTopBar(
                    title = screenTitle,
                    onBackClick = onBackClick
                )
                RepertoireSectionHeader(
                    title = "Encuentra los cantos preparados para la semana",
                    subtitle = "Repasa o entra en el modo presentación",
                    modifier = Modifier.padding(top = 18.dp)
                )
                PresentationModeBanner(
                    onClick = { onPresentationModeClick(0) },
                    modifier = Modifier.padding(top = 20.dp)
                )
                OrderedSongsSection(
                    title = "Cantos Ordenados",
                    songs = songs,
                    onSongClick = { slot -> onPresentationModeClick(slot.presentationIndex) },
                    modifier = Modifier.padding(top = 32.dp)
                )
            }
        }
    }
}

@Preview(name = "Esquema semanal", showBackground = true, widthDp = 428, heightDp = 926)
@Composable
private fun WeeklySchemaScreenPreview() {
    RepertoireTheme {
        WeeklySchemaScreen(
            onBackClick = {},
            onPresentationModeClick = {},
            onNavigateHome = {}
        )
    }
}
