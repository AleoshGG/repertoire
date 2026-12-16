package dev.aleosh.repertoire.features.songs.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.aleosh.repertoire.core.ui.components.ChordLyricLine
import dev.aleosh.repertoire.core.ui.components.RepertoirePrimaryButton
import dev.aleosh.repertoire.features.songs.presentation.model.SongSection

@Composable
fun PresentationSongSectionBlock(
    section: SongSection,
    modifier: Modifier = Modifier
) {
    val lines = section.chordedLyrics
        .lines()
        .filter { it.isNotBlank() }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        lines.forEach { line ->
            ChordLyricLine(
                rawLine = line,
                isChorus = section.isChorus,
                fontSize = 18.sp
            )
        }
    }
}

@Composable
fun NextSongActionBar(
    hasNextSong: Boolean,
    onNextSongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.CenterEnd
    ) {
        RepertoirePrimaryButton(
            text = if (hasNextSong) "Siguiente canto" else "Primer canto",
            showArrow = true,
            onClick = onNextSongClick
        )
    }
}
