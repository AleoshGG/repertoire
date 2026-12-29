package dev.aleosh.repertoire.features.home.presentation.components

import androidx.annotation.DrawableRes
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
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
import androidx.compose.ui.unit.sp
import dev.aleosh.repertoire.R
import dev.aleosh.repertoire.core.theme.RepertoireBackgroundBox
import dev.aleosh.repertoire.core.theme.RepertoireTheme

/**
 * Director bento grid matching `HOME 01` ("Espacio para el director"):
 * left tall tile ("Añadir Canto") + right stacked horizontal tiles ("Publicar", "Esquemas"),
 * each with image backdrop, subtle translucent border, and circular `>` affordance badge.
 */
@Composable
fun HomeDirectorSection(
    onAddSongClick: () -> Unit,
    onFirstOptionClick: () -> Unit,
    onSecondOptionClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = RepertoireTheme.colors

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "Espacio para el director",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = colors.textPrimary
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DirectorTallTile(
                text = "Añadir\nCanto",
                imageRes = R.drawable.home_option_01,
                onClick = onAddSongClick,
                modifier = Modifier
                    .weight(0.46f)
                    .height(144.dp)
            )
            Column(
                modifier = Modifier.weight(0.54f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DirectorCompactTile(
                    text = "Publicar",
                    imageRes = R.drawable.home_option_02,
                    onClick = onFirstOptionClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(66.dp)
                )
                DirectorCompactTile(
                    text = "Esquemas",
                    imageRes = R.drawable.home_option_03,
                    onClick = onSecondOptionClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(66.dp)
                )
            }
        }
    }
}

@Composable
private fun DirectorTallTile(
    text: String,
    @DrawableRes imageRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shapes = RepertoireTheme.shapes

    Box(
        modifier = modifier
            .clip(shapes.card)
            .border(1.dp, Color.White.copy(alpha = 0.32f), shapes.card)
            .clickable(onClick = onClick)
    ) {
        Image(
            painter = painterResource(id = imageRes),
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
                            Color(0x3D0D0A14),
                            Color(0xB80D0A14)
                        )
                    )
                )
        )
        DirectorChevronBadge(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(12.dp)
        )
        Text(
            text = text,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            style = MaterialTheme.typography.headlineSmall.copy(
                fontSize = 20.sp,
                lineHeight = 24.sp,
                fontWeight = FontWeight.Bold
            ),
            color = Color.White
        )
    }
}

@Composable
private fun DirectorCompactTile(
    text: String,
    @DrawableRes imageRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shapes = RepertoireTheme.shapes

    Box(
        modifier = modifier
            .clip(shapes.card)
            .border(1.dp, Color.White.copy(alpha = 0.32f), shapes.card)
            .clickable(onClick = onClick)
    ) {
        Image(
            painter = painterResource(id = imageRes),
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
                            Color(0x3D0D0A14),
                            Color(0xAD0D0A14)
                        )
                    )
                )
        )
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 16.dp, end = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = Color.White
            )
            DirectorChevronBadge()
        }
    }
}

@Composable
private fun DirectorChevronBadge(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(28.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.38f))
            .border(1.dp, Color.White.copy(alpha = 0.32f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = Color.White
        )
    }
}

@Preview(name = "HomeDirectorSection 01", showBackground = true, widthDp = 430)
@Composable
private fun HomeDirectorSectionPreview() {
    RepertoireTheme {
        RepertoireBackgroundBox(modifier = Modifier.padding(24.dp)) {
            HomeDirectorSection(
                onAddSongClick = {},
                onFirstOptionClick = {},
                onSecondOptionClick = {}
            )
        }
    }
}
