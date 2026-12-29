package dev.aleosh.repertoire.features.songs.presentation.screens

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.aleosh.repertoire.core.theme.RepertoireTheme
import dev.aleosh.repertoire.core.ui.components.RepertoireFlatSearchBar
import dev.aleosh.repertoire.core.ui.components.RepertoireGlassSegmentedTabs
import dev.aleosh.repertoire.features.home.presentation.components.HomeAdaptiveNavigationLayout
import dev.aleosh.repertoire.features.home.presentation.components.HomeNavigationItem
import dev.aleosh.repertoire.features.songs.presentation.components.DeleteSongConfirmDialog
import dev.aleosh.repertoire.features.songs.presentation.components.RepertoireSongsListSection
import dev.aleosh.repertoire.features.songs.presentation.components.RepertoireTopHeader
import dev.aleosh.repertoire.features.songs.presentation.model.RepertoireFilter
import dev.aleosh.repertoire.features.songs.presentation.model.RepertoireSongItem
import dev.aleosh.repertoire.features.songs.presentation.model.SongMockData
import kotlinx.coroutines.launch

@Composable
fun RepertoireScreen(
    onSongClick: (String) -> Unit,
    onNavigateHome: () -> Unit,
    onAddSongClick: () -> Unit = {},
    onEditSongClick: (RepertoireSongItem) -> Unit = {},
    onDeleteSongConfirm: (String) -> Unit = {},
    initialFilter: RepertoireFilter = RepertoireFilter.All,
    songs: List<RepertoireSongItem> = SongMockData.repertoireSongs
) {
    val dimens = RepertoireTheme.dimens
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    var selectedNavItem by rememberSaveable { mutableStateOf(HomeNavigationItem.Repertoire) }
    var selectedFilter by rememberSaveable(initialFilter) { mutableStateOf(initialFilter) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var songPendingDeletion by remember { mutableStateOf<RepertoireSongItem?>(null) }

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

    songPendingDeletion?.let { target ->
        DeleteSongConfirmDialog(
            songTitle = target.title,
            onDismiss = { songPendingDeletion = null },
            onConfirmDelete = {
                songPendingDeletion = null
                onDeleteSongConfirm(target.id)
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("\"${target.title}\" eliminado del repertorio")
                }
            }
        )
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
        Box(modifier = Modifier.fillMaxSize()) {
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
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    RepertoireTopHeader(onAddSongClick = onAddSongClick)

                    RepertoireFlatSearchBar(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it },
                        placeholder = "Busca un canto...",
                        onVoiceSearchClick = {}
                    )

                    RepertoireGlassSegmentedTabs(
                        options = RepertoireFilter.entries,
                        selectedOption = selectedFilter,
                        labelForOption = { it.label },
                        onOptionSelected = { selectedFilter = it },
                        height = 46.dp
                    )

                    RepertoireSongsListSection(
                        songs = filteredSongs,
                        selectedFilter = selectedFilter,
                        searchQuery = searchQuery,
                        onSongClick = { song -> onSongClick(song.id) },
                        onShareSongClick = { song ->
                            val shareText = "${song.title} (${song.musicalKey}) — ${song.categoryLabel}"
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            runCatching {
                                context.startActivity(Intent.createChooser(intent, "Compartir canto"))
                            }.onFailure {
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar("Canto listo para compartir: ${song.title}")
                                }
                            }
                        },
                        onEditSongClick = onEditSongClick,
                        onDeleteSongClick = { songPendingDeletion = it }
                    )
                }
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
            )
        }
    }
}

@Preview(name = "REPERTORIO 01", showBackground = true, widthDp = 430, heightDp = 932)
@Composable
private fun RepertoireScreenPreview() {
    RepertoireTheme {
        RepertoireScreen(
            onSongClick = {},
            onNavigateHome = {}
        )
    }
}
