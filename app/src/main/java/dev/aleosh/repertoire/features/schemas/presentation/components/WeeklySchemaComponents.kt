package dev.aleosh.repertoire.features.schemas.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.aleosh.repertoire.R
import dev.aleosh.repertoire.core.ui.components.RepertoireImageActionButton
import dev.aleosh.repertoire.core.ui.components.RepertoireSegmentedListItem
import dev.aleosh.repertoire.features.schemas.presentation.model.SchemaSongSlot

@Composable
fun PresentationModeBanner(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    RepertoireImageActionButton(
        text = "Modo Presentación",
        imageRes = R.drawable.home_option_03,
        onClick = onClick,
        modifier = modifier,
        textFontSize = 23.sp,
        scrimAlpha = 0.3f,
        trailingIcon = {
            Icon(
                painter = painterResource(id = R.drawable.ic_presentation),
                contentDescription = null,
                modifier = Modifier.size(34.dp),
                tint = Color.White
            )
        }
    )
}

@Composable
fun OrderedSongsSection(
    title: String,
    songs: List<SchemaSongSlot>,
    onSongClick: (SchemaSongSlot) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = title,
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 20.sp,
            lineHeight = 26.sp,
            fontWeight = FontWeight.SemiBold
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 14.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            songs.forEachIndexed { index, slot ->
                key(slot.id) {
                    RepertoireSegmentedListItem(
                        title = slot.momentTitle,
                        subtitle = slot.songTitle,
                        index = index,
                        totalCount = songs.size,
                        onClick = { onSongClick(slot) }
                    )
                }
            }
        }
    }
}
