package dev.aleosh.repertoire.features.songs.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import dev.aleosh.repertoire.features.home.presentation.components.HomeAdaptiveNavigationLayout
import dev.aleosh.repertoire.features.home.presentation.components.HomeNavigationItem
import dev.aleosh.repertoire.features.songs.presentation.components.DeleteSongConfirmDialog
import dev.aleosh.repertoire.features.songs.presentation.components.SongDetailHeaderWithMenu
import dev.aleosh.repertoire.features.songs.presentation.components.SongDetailSectionCard
import dev.aleosh.repertoire.features.songs.presentation.components.SongDetailsModalDialog
import dev.aleosh.repertoire.features.songs.presentation.model.RepertoireSongItem
import dev.aleosh.repertoire.features.songs.presentation.model.SongMockData

@Composable
fun SongDetailScreen(
    song: RepertoireSongItem,
    onBackClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteConfirm: () -> Unit,
    onNavigateHome: () -> Unit,
    onNavigateRepertoire: () -> Unit
) {
    var selectedNavItem by rememberSaveable { mutableStateOf(HomeNavigationItem.Repertoire) }
    var showDetailsModal by rememberSaveable { mutableStateOf(false) }
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }
    val sections = remember(song.id, song.presentationIndex) { song.resolveSections() }

    if (showDetailsModal) {
        SongDetailsModalDialog(
            song = song,
            sectionCount = sections.size,
            onDismiss = { showDetailsModal = false },
            onEditClick = {
                showDetailsModal = false
                onEditClick()
            }
        )
    }

    if (showDeleteDialog) {
        DeleteSongConfirmDialog(
            songTitle = song.title,
            onDismiss = { showDeleteDialog = false },
            onConfirmDelete = {
                showDeleteDialog = false
                onDeleteConfirm()
            }
        )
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
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
            ) {
                RepertoireBackTopBar(
                    title = "Repertorio",
                    onBackClick = onBackClick
                )
                SongDetailHeaderWithMenu(
                    title = song.title,
                    subtitle = "Canto de ${song.categoryLabel} • Tonalidad ${song.musicalKey}",
                    onDetailsClick = { showDetailsModal = true },
                    onEditClick = onEditClick,
                    onDeleteClick = { showDeleteDialog = true },
                    modifier = Modifier.padding(top = 16.dp)
                )

                var chorusCount = 0
                var verseCount = 0
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 18.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    sections.forEach { section ->
                        val badge = if (section.isChorus) {
                            chorusCount++
                            if (chorusCount == 1) "CORO" else "CORO $chorusCount"
                        } else {
                            verseCount++
                            "ESTROFA $verseCount"
                        }
                        SongDetailSectionCard(
                            section = section,
                            badgeLabel = badge
                        )
                    }
                }
            }
        }
    }
}

@Preview(name = "Detalle de canto", showBackground = true, widthDp = 412, heightDp = 920)
@Composable
private fun SongDetailScreenPreview() {
    RepertoireTheme {
        SongDetailScreen(
            song = SongMockData.repertoireSongs.first(),
            onBackClick = {},
            onEditClick = {},
            onDeleteConfirm = {},
            onNavigateHome = {},
            onNavigateRepertoire = {}
        )
    }
}
