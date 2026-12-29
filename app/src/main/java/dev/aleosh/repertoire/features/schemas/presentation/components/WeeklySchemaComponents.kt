package dev.aleosh.repertoire.features.schemas.presentation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.aleosh.repertoire.R
import dev.aleosh.repertoire.core.theme.RepertoireTheme
import dev.aleosh.repertoire.core.ui.components.RepertoireGroupedListCard
import dev.aleosh.repertoire.core.ui.components.RepertoireListRowDivider
import dev.aleosh.repertoire.core.ui.components.RepertoireListSectionHeader
import dev.aleosh.repertoire.core.ui.components.SchemaSongListRow
import dev.aleosh.repertoire.features.schemas.presentation.model.SchemaSongSlot

/**
 * Hero CTA card matching `ESQUEMA SEMANAL 01` (`25:1371`):
 * presentation icon badge + "Modo Presentación" + count + primary glass "Iniciar" pill.
 */
@Composable
fun PresentationModeBanner(
    songCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = RepertoireTheme.colors
    val shapes = RepertoireTheme.shapes
    val glassPrimary = RepertoireTheme.glass.primaryPill
    val sheen = glassPrimary.sheenBrush()

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(84.dp)
            .clip(shapes.card)
            .border(1.dp, Color.White.copy(alpha = 0.22f), shapes.card)
            .clickable(onClick = onClick)
    ) {
        Image(
            painter = painterResource(id = R.drawable.home_option_03),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xD9120D16),
                            Color(0xB3150E19),
                            Color(0xCC120D16)
                        )
                    )
                )
        )

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_presentation),
                    contentDescription = null,
                    modifier = Modifier.size(22.dp),
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "Modo Presentación",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = colors.textPrimary
                )
                Text(
                    text = "$songCount ${if (songCount == 1) "canto" else "cantos"} en orden",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
            }

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(glassPrimary.fillBrush())
                    .then(if (sheen != null) Modifier.background(sheen) else Modifier)
                    .border(glassPrimary.borderWidth, glassPrimary.borderBrush(), CircleShape)
                    .padding(horizontal = 18.dp, vertical = 9.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Iniciar",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = glassPrimary.contentColor
                )
            }
        }
    }
}

@Composable
fun OrderedSongsSection(
    title: String,
    songs: List<SchemaSongSlot>,
    onSongClick: (SchemaSongSlot) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        RepertoireListSectionHeader(title = title)

        RepertoireGroupedListCard {
            songs.forEachIndexed { index, slot ->
                key(slot.id) {
                    SchemaSongListRow(
                        momentLabel = slot.momentTitle,
                        songTitle = slot.songTitle,
                        onClick = { onSongClick(slot) }
                    )
                    if (index < songs.lastIndex) {
                        RepertoireListRowDivider()
                    }
                }
            }
        }
    }
}
