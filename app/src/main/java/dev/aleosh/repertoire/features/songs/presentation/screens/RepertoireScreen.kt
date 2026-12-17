package dev.aleosh.repertoire.features.songs.presentation.screens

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
import dev.aleosh.repertoire.core.ui.components.RepertoireSectionHeader
import dev.aleosh.repertoire.features.home.presentation.components.HomeAdaptiveNavigationLayout
import dev.aleosh.repertoire.features.home.presentation.components.HomeNavigationItem
import dev.aleosh.repertoire.features.songs.presentation.components.RepertoireFilterSegmentedControl
import dev.aleosh.repertoire.features.songs.presentation.components.RepertoireSearchBar
import dev.aleosh.repertoire.features.songs.presentation.components.RepertoireSongsListSection
import dev.aleosh.repertoire.features.songs.presentation.model.RepertoireFilter
import dev.aleosh.repertoire.features.songs.presentation.model.RepertoireSongItem
import dev.aleosh.repertoire.features.songs.presentation.model.SongMockData

@Composable
fun RepertoireScreen(
    onSongClick: (String) -> Unit,
    onNavigateHome: () -> Unit,
    initialFilter: RepertoireFilter = RepertoireFilter.All,
    songs: List<RepertoireSongItem> = SongMockData.repertoireSongs
) {
    var selectedNavItem by rememberSaveable { mutableStateOf(HomeNavigationItem.Repertoire) }
    var selectedFilter by rememberSaveable(initialFilter) { mutableStateOf(initialFilter) }
    var searchQuery by rememberSaveable { mutableStateOf("") }

    val filteredSongs = remember(songs, selectedFilter, searchQuery) {
        val byFilter = when (selectedFilter) {
            RepertoireFilter.All -> songs.sortedBy { it.title }
            RepertoireFilter.Recent -> songs.filter { it.isRecent }
        }
        if (searchQuery.isBlank()) {
            byFilter
        } else {
            byFilter.filter { song ->
                song.title.contains(searchQuery, ignoreCase = true) ||
                    song.categoryLabel.contains(searchQuery, ignoreCase = true) ||
                    song.musicalKey.equals(searchQuery.trim(), ignoreCase = true)
            }
        }
    }

    HomeAdaptiveNavigationLayout(
        selectedItem = selectedNavItem,
        onItemSelected = { item ->
            if (item == HomeNavigationItem.Home) {
                onNavigateHome()
            } else {
                selectedNavItem = item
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
                RepertoireSectionHeader(
                    title = "Repertorio completo",
                    subtitle = "Explora todos los cantos registrados o los más recientes"
                )
                RepertoireSearchBar(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    onVoiceSearchClick = {},
                    modifier = Modifier.padding(top = 18.dp)
                )
                RepertoireFilterSegmentedControl(
                    selectedFilter = selectedFilter,
                    onFilterSelected = { selectedFilter = it },
                    modifier = Modifier.padding(top = 16.dp)
                )
                RepertoireSongsListSection(
                    songs = filteredSongs,
                    selectedFilter = selectedFilter,
                    searchQuery = searchQuery,
                    onSongClick = { song -> onSongClick(song.id) },
                    modifier = Modifier.padding(top = 22.dp)
                )
            }
        }
    }
}

@Preview(name = "Repertorio completo", showBackground = true, widthDp = 428, heightDp = 926)
@Composable
private fun RepertoireScreenPreview() {
    RepertoireTheme {
        RepertoireScreen(
            onSongClick = {},
            onNavigateHome = {}
        )
    }
}
