package dev.aleosh.repertoire.features.home.presentation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.aleosh.repertoire.R
import dev.aleosh.repertoire.core.theme.RepertoireBackgroundBox
import dev.aleosh.repertoire.core.theme.RepertoireTheme
import dev.aleosh.repertoire.core.ui.components.RepertoireGlassPillButton
import dev.aleosh.repertoire.core.ui.components.RepertoireGlassVariant

/**
 * Rehearsal section matching `HOME 01` ("Tu espacio de ensayo" + centered glass pill "▶ Empezar ensayo").
 */
@Composable
fun HomeRehearsalSection(
    onStartRehearsalClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = RepertoireTheme.colors
    val shapes = RepertoireTheme.shapes

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "Tu espacio de ensayo",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = colors.textPrimary
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(112.dp)
                .clip(shapes.card)
                .border(1.dp, Color.White.copy(alpha = 0.22f), shapes.card)
                .clickable(onClick = onStartRehearsalClick),
            contentAlignment = Alignment.Center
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
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0x88140B14),
                                Color(0xB80E0B12)
                            )
                        )
                    )
            )

            RepertoireGlassPillButton(
                onClick = onStartRehearsalClick,
                variant = RepertoireGlassVariant.Neutral,
                shape = CircleShape,
                height = 46.dp,
                contentPadding = PaddingValues(horizontal = 24.dp)
            ) { contentColor ->
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = contentColor
                )
                Text(
                    text = "Empezar ensayo",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = contentColor
                )
            }
        }
    }
}

@Preview(name = "HomeRehearsalSection 01", showBackground = true, widthDp = 430)
@Composable
private fun HomeRehearsalSectionPreview() {
    RepertoireTheme {
        RepertoireBackgroundBox(modifier = Modifier.padding(24.dp)) {
            HomeRehearsalSection(onStartRehearsalClick = {})
        }
    }
}
