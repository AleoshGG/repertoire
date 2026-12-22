package dev.aleosh.repertoire.features.songs.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.aleosh.repertoire.core.theme.RepertoireTheme
import dev.aleosh.repertoire.core.ui.components.RepertoireGlassIconButton
import dev.aleosh.repertoire.core.ui.components.RepertoireGlassMenu
import dev.aleosh.repertoire.core.ui.components.RepertoireGlassMenuDivider
import dev.aleosh.repertoire.core.ui.components.RepertoireGlassMenuItem
import dev.aleosh.repertoire.core.ui.components.RepertoireGlassVariant
import dev.aleosh.repertoire.core.ui.components.RepertoireGroupedListCard
import dev.aleosh.repertoire.core.ui.components.RepertoireListRowDivider
import dev.aleosh.repertoire.core.ui.components.RepertoireListSectionHeader
import dev.aleosh.repertoire.core.ui.components.StandardCatalogListRow
import dev.aleosh.repertoire.features.songs.presentation.model.RepertoireFilter
import dev.aleosh.repertoire.features.songs.presentation.model.RepertoireSongItem

@Composable
fun RepertoireTopHeader(
    onAddSongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Repertorio",
            style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
            color = RepertoireTheme.colors.textPrimary
        )

        RepertoireGlassIconButton(
            icon = Icons.Rounded.Add,
            contentDescription = "Agregar canto",
            onClick = onAddSongClick,
            variant = RepertoireGlassVariant.PrimaryPill
        )
    }
}

@Composable
fun RepertoireSongsListSection(
    songs: List<RepertoireSongItem>,
    selectedFilter: RepertoireFilter,
    searchQuery: String,
    onSongClick: (RepertoireSongItem) -> Unit,
    onShareSongClick: (RepertoireSongItem) -> Unit,
    onEditSongClick: (RepertoireSongItem) -> Unit,
    onDeleteSongClick: (RepertoireSongItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val sectionTitle = when (selectedFilter) {
        RepertoireFilter.All -> "Todos los cantos"
        RepertoireFilter.Recent -> "Cantos recientes"
    }
    val countLabel = "${songs.size} ${if (songs.size == 1) "canto" else "cantos"}"

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        RepertoireListSectionHeader(
            title = sectionTitle,
            countLabel = countLabel
        )

        if (songs.isEmpty()) {
            RepertoireGroupedListCard {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (searchQuery.isNotBlank()) {
                            "No se encontraron cantos para \"$searchQuery\""
                        } else {
                            "Aún no hay cantos en esta sección."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = RepertoireTheme.colors.textMuted,
                        textAlign = TextAlign.Center
                    )
                }
            }
            return
        }

        RepertoireGroupedListCard {
            songs.forEachIndexed { index, song ->
                key(song.id) {
                    RepertoireSongRowWithMenu(
                        song = song,
                        onSongClick = { onSongClick(song) },
                        onShareClick = { onShareSongClick(song) },
                        onEditClick = { onEditSongClick(song) },
                        onDeleteClick = { onDeleteSongClick(song) }
                    )
                    if (index < songs.lastIndex) {
                        RepertoireListRowDivider()
                    }
                }
            }
        }
    }
}

@Composable
private fun RepertoireSongRowWithMenu(
    song: RepertoireSongItem,
    onSongClick: () -> Unit,
    onShareClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    StandardCatalogListRow(
        title = song.title,
        subtitle = song.categoryLabel,
        leadingIcon = Icons.Filled.MusicNote,
        onClick = onSongClick,
        trailingContent = { tint ->
            Box {
                IconButton(
                    onClick = { menuExpanded = true },
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = "Opciones para ${song.title}",
                        modifier = Modifier.size(18.dp),
                        tint = tint
                    )
                }

                RepertoireGlassMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false }
                ) {
                    RepertoireGlassMenuItem(
                        text = "Compartir",
                        icon = Icons.Filled.Share,
                        onClick = {
                            menuExpanded = false
                            onShareClick()
                        }
                    )
                    RepertoireGlassMenuItem(
                        text = "Editar",
                        icon = Icons.Filled.Edit,
                        onClick = {
                            menuExpanded = false
                            onEditClick()
                        }
                    )
                    RepertoireGlassMenuDivider()
                    RepertoireGlassMenuItem(
                        text = "Eliminar",
                        icon = Icons.Filled.Delete,
                        isDestructive = true,
                        onClick = {
                            menuExpanded = false
                            onDeleteClick()
                        }
                    )
                }
            }
        }
    )
}
