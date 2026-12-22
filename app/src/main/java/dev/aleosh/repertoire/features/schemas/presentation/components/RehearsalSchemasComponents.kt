package dev.aleosh.repertoire.features.schemas.presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.aleosh.repertoire.core.theme.RepertoireTheme
import dev.aleosh.repertoire.core.ui.components.RepertoireGroupedListCard
import dev.aleosh.repertoire.core.ui.components.RepertoireListRowDivider
import dev.aleosh.repertoire.core.ui.components.StandardCatalogListRow
import dev.aleosh.repertoire.features.schemas.presentation.model.PublishedSchemaItem
import dev.aleosh.repertoire.features.songs.presentation.model.RepertoireSongItem

enum class RehearsalTab(val label: String) {
    Schemas("Esquemas"),
    Songs("Cantos")
}

/**
 * Grouped list of schemas for `ENSAYAR ESQUEMAS 01` (`40:1993`).
 */
@Composable
fun RehearsalSchemasListCard(
    schemas: List<PublishedSchemaItem>,
    onSchemaClick: (PublishedSchemaItem) -> Unit,
    modifier: Modifier = Modifier
) {
    if (schemas.isEmpty()) {
        RehearsalEmptyCard(
            message = "No hay esquemas disponibles para ensayar.",
            modifier = modifier
        )
        return
    }

    RepertoireGroupedListCard(modifier = modifier) {
        schemas.forEachIndexed { index, schema ->
            key(schema.id) {
                val songCount = schema.slots.size
                StandardCatalogListRow(
                    title = schema.name,
                    subtitle = "$songCount ${if (songCount == 1) "canto" else "cantos"}",
                    leadingIcon = Icons.AutoMirrored.Rounded.FormatListBulleted,
                    onClick = { onSchemaClick(schema) }
                )
                if (index < schemas.lastIndex) {
                    RepertoireListRowDivider()
                }
            }
        }
    }
}

/**
 * Grouped list of individual songs for `ENSAYAR CANTOS 01` (`40:1808`).
 */
@Composable
fun RehearsalSongsListCard(
    songs: List<RepertoireSongItem>,
    onSongClick: (RepertoireSongItem) -> Unit,
    modifier: Modifier = Modifier
) {
    if (songs.isEmpty()) {
        RehearsalEmptyCard(
            message = "No hay cantos disponibles para ensayar.",
            modifier = modifier
        )
        return
    }

    RepertoireGroupedListCard(modifier = modifier) {
        songs.forEachIndexed { index, song ->
            key(song.id) {
                StandardCatalogListRow(
                    title = song.title,
                    subtitle = song.categoryLabel,
                    leadingIcon = Icons.Filled.MusicNote,
                    onClick = { onSongClick(song) }
                )
                if (index < songs.lastIndex) {
                    RepertoireListRowDivider()
                }
            }
        }
    }
}

@Composable
private fun RehearsalEmptyCard(
    message: String,
    modifier: Modifier = Modifier
) {
    RepertoireGroupedListCard(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 32.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = RepertoireTheme.colors.textMuted,
                textAlign = TextAlign.Center
            )
        }
    }
}
