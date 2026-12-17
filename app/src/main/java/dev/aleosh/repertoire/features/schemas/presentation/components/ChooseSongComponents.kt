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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.aleosh.repertoire.core.ui.components.clearFocusOnKeyboardDismiss
import dev.aleosh.repertoire.features.schemas.presentation.model.CatalogSong
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SlotPagerIndicatorRow(
    currentIndex: Int,
    totalCount: Int,
    selectionBurstKey: Int,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val canGoBack = currentIndex > 0
    val canGoNext = currentIndex < totalCount - 1
    val primaryColor = MaterialTheme.colorScheme.primary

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
        IconButton(
            onClick = onPreviousClick,
            enabled = canGoBack,
            modifier = Modifier.size(36.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                contentDescription = "Momento anterior",
                modifier = Modifier.size(24.dp),
                tint = if (canGoBack) {
                    primaryColor
                } else {
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                }
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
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
                    color = if (saved) primaryColor else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp,
                    fontWeight = if (saved) FontWeight.SemiBold else FontWeight.Medium
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(totalCount) { index ->
                    val isCurrent = index == currentIndex
                    val dotWidth by animateDpAsState(
                        targetValue = if (isCurrent) 18.dp else 6.dp,
                        animationSpec = tween(200),
                        label = "pager dot width"
                    )
                    val dotColor by animateColorAsState(
                        targetValue = if (isCurrent) {
                            primaryColor
                        } else {
                            MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                        },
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

                                // Onda expansiva del rectángulo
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

                                // Chispas radiales saliendo del rectángulo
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
                                        SparkHighlightColor.copy(alpha = fade)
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

        IconButton(
            onClick = onNextClick,
            enabled = canGoNext,
            modifier = Modifier.size(36.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = "Siguiente momento",
                modifier = Modifier.size(24.dp),
                tint = if (canGoNext) {
                    primaryColor
                } else {
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                }
            )
        }
    }
}

@Composable
fun ChooseSongSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onVoiceSearchClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        BasicTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .clearFocusOnKeyboardDismiss(),
            textStyle = MaterialTheme.typography.bodyLarge.copy(
                color = MaterialTheme.colorScheme.primary
            ),
            singleLine = true,
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
            decorationBox = { innerTextField ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (query.isEmpty()) {
                            Text(
                                text = "Search",
                                color = MaterialTheme.colorScheme.primary,
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                        innerTextField()
                    }
                    IconButton(
                        onClick = onVoiceSearchClick,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Mic,
                            contentDescription = "Búsqueda por voz",
                            modifier = Modifier.size(22.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        )
    }
}

@Composable
fun SongSearchResultsSection(
    songs: List<CatalogSong>,
    selectedSongTitle: String,
    onSelectSongClick: (CatalogSong) -> Unit,
    onPreviewSongClick: (CatalogSong) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Resultados",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 12.sp,
            lineHeight = 18.sp
        )

        if (songs.isEmpty()) {
            Text(
                text = "No se encontraron cantos con esa búsqueda",
                modifier = Modifier.padding(top = 16.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 14.sp
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                songs.forEachIndexed { index, song ->
                    val isSelected = song.title.equals(selectedSongTitle, ignoreCase = true)
                    key(song.id) {
                        SelectableSongResultItem(
                            title = song.title,
                            isSelected = isSelected,
                            index = index,
                            totalCount = songs.size,
                            onSelectClick = { onSelectSongClick(song) },
                            onPreviewClick = { onPreviewSongClick(song) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectableSongResultItem(
    title: String,
    isSelected: Boolean,
    index: Int,
    totalCount: Int,
    onSelectClick: () -> Unit,
    onPreviewClick: () -> Unit
) {
    val containerColor by animateColorAsState(
        targetValue = if (isSelected) {
            MaterialTheme.colorScheme.primary
        } else {
            UnselectedItemSurfaceColor
        },
        animationSpec = tween(durationMillis = 180),
        label = "choose song item bg"
    )

    Surface(
        onClick = onSelectClick,
        modifier = Modifier.fillMaxWidth(),
        shape = chooseSongItemShape(index = index, totalCount = totalCount),
        color = containerColor
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 56.dp)
                .padding(start = 16.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                modifier = Modifier.weight(1f),
                color = if (isSelected) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                fontSize = 15.sp,
                lineHeight = 20.sp,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            IconButton(
                onClick = onPreviewClick,
                modifier = Modifier.size(44.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Visibility,
                    contentDescription = "Ver canto en modo presentación",
                    modifier = Modifier.size(22.dp),
                    tint = if (isSelected) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
        }
    }
}

private fun chooseSongItemShape(index: Int, totalCount: Int): Shape {
    if (totalCount <= 1) return RoundedCornerShape(16.dp)
    return when (index) {
        0 -> RoundedCornerShape(
            topStart = 16.dp,
            topEnd = 16.dp,
            bottomStart = 4.dp,
            bottomEnd = 4.dp
        )
        totalCount - 1 -> RoundedCornerShape(
            topStart = 4.dp,
            topEnd = 4.dp,
            bottomStart = 16.dp,
            bottomEnd = 16.dp
        )
        else -> RoundedCornerShape(4.dp)
    }
}

private val UnselectedItemSurfaceColor = Color(0xFF1C1B20)
private val SparkHighlightColor = Color(0xFFFFB3C6)
