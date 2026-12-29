package dev.aleosh.repertoire.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.aleosh.repertoire.core.theme.RepertoireTheme

/**
 * Segmented tab switcher matching Figma 01: dark rounded track with frosted primary-glass
 * active indicator. Reused in Ensayar (2 tabs), Repertorio (2 tabs), Esquemas (3 tabs),
 * and SongEditor (`Estrofa | Coro`).
 */
@Composable
fun <T> RepertoireGlassSegmentedTabs(
    options: List<T>,
    selectedOption: T,
    labelForOption: (T) -> String,
    onOptionSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 44.dp
) {
    val colors = RepertoireTheme.colors
    val shapes = RepertoireTheme.shapes
    val glassPrimary = RepertoireTheme.glass.primaryPill
    val sheen = glassPrimary.sheenBrush()
    val tabShape = RoundedCornerShape(10.dp)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(shapes.segmentedTrack)
            .background(colors.segmentTrackSurface)
            .border(RepertoireTheme.dimens.borderThin, colors.borderSubtle, shapes.segmentedTrack)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        options.forEach { option ->
            val isSelected = option == selectedOption
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(tabShape)
                    .then(
                        if (isSelected) {
                            Modifier
                                .background(glassPrimary.fillBrush())
                                .then(if (sheen != null) Modifier.background(sheen) else Modifier)
                                .border(glassPrimary.borderWidth, glassPrimary.borderBrush(), tabShape)
                        } else {
                            Modifier
                        }
                    )
                    .clickable { onOptionSelected(option) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = labelForOption(option),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                    ),
                    color = if (isSelected) glassPrimary.contentColor else colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
