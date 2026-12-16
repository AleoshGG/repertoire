package dev.aleosh.repertoire.features.songs.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.aleosh.repertoire.core.theme.RepertoireTheme
import dev.aleosh.repertoire.core.ui.components.RepertoireBackTopBar
import dev.aleosh.repertoire.core.ui.components.RepertoireSectionHeader
import dev.aleosh.repertoire.features.songs.presentation.components.NextSongActionBar
import dev.aleosh.repertoire.features.songs.presentation.components.PresentationSongSectionBlock
import dev.aleosh.repertoire.features.songs.presentation.model.PresentationSong
import dev.aleosh.repertoire.features.songs.presentation.model.SongMockData

@Composable
fun PresentationModeScreen(
    onBackClick: () -> Unit,
    initialSongIndex: Int = 0,
    songs: List<PresentationSong> = SongMockData.presentationSongs
) {
    val safeInitialIndex = initialSongIndex.coerceIn(0, (songs.size - 1).coerceAtLeast(0))
    var currentIndex by rememberSaveable(safeInitialIndex) {
        mutableIntStateOf(safeInitialIndex)
    }
    val currentSong = songs.getOrElse(currentIndex) { SongMockData.presentationSongs.first() }
    val scrollState = rememberScrollState()

    LaunchedEffect(currentIndex) {
        scrollState.scrollTo(0)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .padding(horizontal = 32.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
        ) {
            RepertoireBackTopBar(
                title = "Modo Presentación",
                onBackClick = onBackClick
            )
            RepertoireSectionHeader(
                title = currentSong.title,
                subtitle = currentSong.categoryLabel,
                modifier = Modifier.padding(top = 18.dp)
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(top = 20.dp)
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                currentSong.sections.forEach { section ->
                    PresentationSongSectionBlock(section = section)
                }
            }
            NextSongActionBar(
                hasNextSong = currentIndex < songs.lastIndex,
                onNextSongClick = {
                    currentIndex = if (currentIndex < songs.lastIndex) {
                        currentIndex + 1
                    } else {
                        0
                    }
                },
                modifier = Modifier.padding(top = 16.dp)
            )
        }
    }
}

@Preview(name = "Modo Presentación", showBackground = true, widthDp = 428, heightDp = 926)
@Composable
private fun PresentationModeScreenPreview() {
    RepertoireTheme {
        PresentationModeScreen(onBackClick = {})
    }
}
