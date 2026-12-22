package dev.aleosh.repertoire.features.schemas.presentation.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.aleosh.repertoire.core.theme.RepertoireTheme
import dev.aleosh.repertoire.core.ui.components.RepertoireGlassIconButton
import dev.aleosh.repertoire.core.ui.components.RepertoireGroupedListCard
import dev.aleosh.repertoire.core.ui.components.RepertoireListRowDivider
import dev.aleosh.repertoire.core.ui.components.RepertoireListSectionHeader
import dev.aleosh.repertoire.core.ui.components.StandardCatalogListRow
import dev.aleosh.repertoire.features.schemas.presentation.model.CatalogSong
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Stepper row matching `ELEGIR CANTO 01 - Paso 1 / Final` (`55:1536`, `55:1709`):
 * glass `<` and `>` buttons flanking `1 de N` / animated `"Guardado"` burst pill with spark dots.
 */
@Composable
fun SlotPagerIndicatorRow(
    currentIndex: Int,
    totalCount: Int,
    selectionBurstKey: Int,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = RepertoireTheme.colors
    val primaryColor = MaterialTheme.colorScheme.primary
    val sparkHighlightColor = colors.sparkHighlight
    val canGoBack = currentIndex > 0
    val canGoNext = currentIndex < totalCount - 1

    val burstProgress = remember { Animatable(0f) }
    val pillScale = remember { Animatable(1f) }
    var showSavedBadge by remember { mutableStateOf(false) }

    LaunchedEffect(selectionBurstKey) {
        if (selectionBurstKey > 0) {
            showSavedBadge = true
            launch {
                burstProgress.snapTo(0f)
                burstProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 540, easing = FastOutSlowInEasing)
                )
            }
            launch {
                pillScale.snapTo(0.8f)
                pillScale.animateTo(
                    targetValue = 1.48f,
                    animationSpec = tween(durationMillis = 120)
                )
                pillScale.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            }
            delay(950)
            showSavedBadge = false
        }
    }

    LaunchedEffect(currentIndex) {
        showSavedBadge = false
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        RepertoireGlassIconButton(
            icon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
            contentDescription = "Momento anterior",
            onClick = onPreviousClick,
            enabled = canGoBack,
            size = 38.dp
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            AnimatedContent(
                targetState = showSavedBadge,
                transitionSpec = {
                    (fadeIn(tween(150)) + scaleIn(initialScale = 0.9f, animationSpec = tween(150)))
                        .togetherWith(
                            fadeOut(tween(150)) + scaleOut(targetScale = 0.9f, animationSpec = tween(150))
                        )
                },
                label = "pager saved label"
            ) { saved ->
                Text(
                    text = if (saved) "Guardado" else "${currentIndex + 1} de $totalCount",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (saved) FontWeight.SemiBold else FontWeight.Medium
                    ),
                    color = if (saved) primaryColor else colors.textSecondary
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(totalCount) { index ->
                    val isCurrent = index == currentIndex
                    val dotWidth by animateDpAsState(
                        targetValue = if (isCurrent) 20.dp else 6.dp,
                        animationSpec = tween(200),
                        label = "pager dot width"
                    )
                    val dotColor by animateColorAsState(
                        targetValue = if (isCurrent) primaryColor else colors.borderStrong,
                        animationSpec = tween(200),
                        label = "pager dot color"
                    )
                    Box(
                        modifier = Modifier
                            .width(dotWidth)
                            .height(6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isCurrent && burstProgress.value in 0.001f..0.999f) {
                            val progress = burstProgress.value
                            Canvas(modifier = Modifier.matchParentSize()) {
                                val center = Offset(size.width / 2f, size.height / 2f)
                                val fade = (1f - progress).coerceIn(0f, 1f)

                                val ringExpandX = 22.dp.toPx() * progress
                                val ringExpandY = 14.dp.toPx() * progress
                                drawRoundRect(
                                    color = primaryColor.copy(alpha = fade * 0.7f),
                                    topLeft = Offset(-ringExpandX / 2f, -ringExpandY / 2f),
                                    size = Size(
                                        width = size.width + ringExpandX,
                                        height = size.height + ringExpandY
                                    ),
                                    cornerRadius = CornerRadius(
                                        x = (size.height + ringExpandY) / 2f,
                                        y = (size.height + ringExpandY) / 2f
                                    ),
                                    style = Stroke(width = (2.2.dp.toPx() * fade).coerceAtLeast(0.6f))
                                )

                                val sparkCount = 10
                                val maxRadiusX = 24.dp.toPx()
                                val maxRadiusY = 16.dp.toPx()
                                for (i in 0 until sparkCount) {
                                    val angle = (2.0 * PI * i / sparkCount) + 0.18
                                    val distanceFactor = if (i % 2 == 0) 1f else 0.72f
                                    val dx = (cos(angle) * maxRadiusX * progress * distanceFactor).toFloat()
                                    val dy = (sin(angle) * maxRadiusY * progress * distanceFactor).toFloat()
                                    val radius = (3.2.dp.toPx() * (1f - progress * 0.78f)).coerceAtLeast(0.8f)
                                    val sparkColor = if (i % 2 == 0) {
                                        primaryColor.copy(alpha = fade)
                                    } else {
                                        sparkHighlightColor.copy(alpha = fade)
                                    }
                                    drawCircle(
                                        color = sparkColor,
                                        radius = radius,
                                        center = Offset(center.x + dx, center.y + dy)
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .graphicsLayer {
                                    if (isCurrent) {
                                        scaleX = pillScale.value
                                        scaleY = pillScale.value
                                    }
                                }
                                .clip(CircleShape)
                                .background(dotColor)
                        )
                    }
                }
            }
        }

        RepertoireGlassIconButton(
            icon = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = "Siguiente momento",
            onClick = onNextClick,
            enabled = canGoNext,
            size = 38.dp
        )
    }
}

/**
 * Grouped results list matching `ELEGIR CANTO 01`: selected row turns solid primary crimson
 * with white filled eye icon (`Icons.Filled.Visibility`) to preview in PresentationMode.
 */
@Composable
fun SongSearchResultsSection(
    songs: List<CatalogSong>,
    selectedSongTitle: String,
    onSelectSongClick: (CatalogSong) -> Unit,
    onPreviewSongClick: (CatalogSong) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        RepertoireListSectionHeader(
            title = "Resultados",
            countLabel = "${songs.size} ${if (songs.size == 1) "canto" else "cantos"}"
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
                        text = "No se encontraron cantos con esa búsqueda.",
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
                val isSelected = song.title.equals(selectedSongTitle, ignoreCase = true)
                key(song.id) {
                    StandardCatalogListRow(
                        title = song.title,
                        subtitle = song.momentCategory,
                        leadingIcon = Icons.Filled.MusicNote,
                        isSelected = isSelected,
                        onClick = { onSelectSongClick(song) },
                        trailingContent = { tint ->
                            IconButton(
                                onClick = { onPreviewSongClick(song) },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Visibility,
                                    contentDescription = "Ver ${song.title} en modo presentación",
                                    modifier = Modifier.size(20.dp),
                                    tint = tint
                                )
                            }
                        }
                    )
                    if (index < songs.lastIndex) {
                        RepertoireListRowDivider()
                    }
                }
            }
        }
    }
}
