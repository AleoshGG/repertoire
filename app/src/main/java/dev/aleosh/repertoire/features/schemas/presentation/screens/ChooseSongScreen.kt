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
import androidx.compose.runtime.remember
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
import dev.aleosh.repertoire.features.schemas.presentation.components.ChooseSongSearchField
import dev.aleosh.repertoire.features.schemas.presentation.components.SongSearchResultsSection
import dev.aleosh.repertoire.features.schemas.presentation.model.SchemaMockData

@Composable
fun ChooseSongScreen(
    slotTitle: String,
    onBackClick: () -> Unit,
    onSongSelected: (String) -> Unit,
    onNavigateHome: () -> Unit,
    onNavigateRepertoire: () -> Unit = {}
) {
    var selectedNavItem by rememberSaveable { mutableStateOf(HomeNavigationItem.Home) }
    var searchQuery by rememberSaveable { mutableStateOf("") }

    val filteredSongs = remember(searchQuery, slotTitle) {
        if (searchQuery.isBlank()) {
            val matchingCategory = SchemaMockData.catalogSongs.filter {
                it.momentCategory.equals(slotTitle, ignoreCase = true)
            }
            if (matchingCategory.isNotEmpty()) {
                matchingCategory
            } else {
                SchemaMockData.catalogSongs.take(5)
            }
        } else {
            SchemaMockData.catalogSongs.filter { song ->
                song.title.contains(searchQuery, ignoreCase = true) ||
                    song.momentCategory.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    HomeAdaptiveNavigationLayout(
        selectedItem = selectedNavItem,
        onItemSelected = { item ->
            when (item) {
                HomeNavigationItem.Home -> onNavigateHome()
                HomeNavigationItem.Repertoire -> onNavigateRepertoire()
                else -> selectedNavItem = item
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
                    title = "Publicar esquema",
                    onBackClick = onBackClick
                )
                RepertoireSectionHeader(
                    title = "Busca un canto de ${slotTitle.lowercase()}",
                    subtitle = "Usa la búsqueda avanzada para encontrar coincidencias",
                    modifier = Modifier.padding(top = 18.dp)
                )
                ChooseSongSearchField(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    onVoiceSearchClick = {},
                    modifier = Modifier.padding(top = 18.dp)
                )
                SongSearchResultsSection(
                    songs = filteredSongs,
                    onAddSongClick = { song -> onSongSelected(song.title) },
                    modifier = Modifier.padding(top = 24.dp)
                )
            }
        }
    }
}

@Preview(name = "Elegir canto", showBackground = true, widthDp = 428, heightDp = 926)
@Composable
private fun ChooseSongScreenPreview() {
    RepertoireTheme {
        ChooseSongScreen(
            slotTitle = "Entrada",
            onBackClick = {},
            onSongSelected = {},
            onNavigateHome = {}
        )
    }
}
