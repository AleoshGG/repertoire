package dev.aleosh.repertoire.features.songs.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Podcasts
import androidx.compose.material.icons.outlined.ZoomIn
import androidx.compose.material.icons.outlined.ZoomOut
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.aleosh.repertoire.core.ui.components.ChordLineParser
import dev.aleosh.repertoire.core.ui.components.ChordLyricLine
import dev.aleosh.repertoire.core.ui.components.RepertoireOutlinedTextField
import dev.aleosh.repertoire.core.ui.components.measureChordLineRequiredWidthPx
import dev.aleosh.repertoire.features.songs.presentation.model.SongSection
import kotlin.math.abs

enum class LiveSessionStatus {
    Inactive,
    Hosting,
    Joined
}

@Composable
fun PresentationTopBar(
    isLightMode: Boolean,
    semitoneOffset: Int,
    liveStatus: LiveSessionStatus,
    onBackClick: () -> Unit,
    onStartLiveClick: () -> Unit,
    onJoinLiveClick: () -> Unit,
    onLeaveLiveClick: () -> Unit,
    onToggleLightMode: () -> Unit,
    onTransposeUp: () -> Unit,
    onTransposeDown: () -> Unit,
    onResetTranspose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var liveMenuExpanded by remember { mutableStateOf(false) }
    var optionsMenuExpanded by remember { mutableStateOf(false) }

    val pillBg = if (isLightMode) LightSurfaceChip else MaterialTheme.colorScheme.surfaceContainerLowest
    val pillContentColor = if (isLightMode) LightInkBlack else MaterialTheme.colorScheme.primary
    val menuBg = if (isLightMode) Color.White else DarkMenuSurface
    val menuTextColor = if (isLightMode) LightInkBlack else MaterialTheme.colorScheme.onSurface
    val menuDividerColor = if (isLightMode) LightBorder else DarkBorder
    val accentRed = if (isLightMode) LightChordRed else MaterialTheme.colorScheme.primary

    val isLiveActive = liveStatus != LiveSessionStatus.Inactive
    val liveButtonBg by animateColorAsState(
        targetValue = if (isLiveActive) accentRed else pillBg,
        animationSpec = tween(200),
        label = "live button bg"
    )
    val liveContentColor = if (isLiveActive) Color.White else menuTextColor

    val pulseTransition = rememberInfiniteTransition(label = "live dot pulse")
    val liveDotAlpha by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(750),
            repeatMode = RepeatMode.Reverse
        ),
        label = "live dot alpha"
    )

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            onClick = onBackClick,
            modifier = Modifier.weight(1f, fill = false),
            shape = RoundedCornerShape(8.dp),
            color = pillBg
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Regresar",
                    modifier = Modifier.size(18.dp),
                    tint = pillContentColor
                )
                Text(
                    text = "Presentación",
                    color = pillContentColor,
                    fontSize = 16.sp,
                    lineHeight = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Botón LIVE al lado de los tres puntos
        Box {
            Surface(
                onClick = { liveMenuExpanded = true },
                shape = RoundedCornerShape(10.dp),
                color = liveButtonBg
            ) {
                Row(
                    modifier = Modifier
                        .height(40.dp)
                        .border(
                            width = 1.dp,
                            color = if (isLiveActive) accentRed else menuDividerColor,
                            shape = RoundedCornerShape(10.dp)
                        )
                        .padding(horizontal = 11.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .alpha(if (isLiveActive) liveDotAlpha else 1f)
                            .clip(CircleShape)
                            .background(if (isLiveActive) Color.White else accentRed)
                    )
                    Text(
                        text = "LIVE",
                        color = liveContentColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp
                    )
                }
            }

            DropdownMenu(
                expanded = liveMenuExpanded,
                onDismissRequest = { liveMenuExpanded = false },
                containerColor = menuBg
            ) {
                DropdownMenuItem(
                    text = {
                        Text(
                            text = "Iniciar",
                            color = menuTextColor,
                            fontSize = 14.sp,
                            fontWeight = if (liveStatus == LiveSessionStatus.Hosting) {
                                FontWeight.SemiBold
                            } else {
                                FontWeight.Normal
                            }
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Podcasts,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = if (liveStatus == LiveSessionStatus.Hosting) accentRed else menuTextColor
                        )
                    },
                    onClick = {
                        liveMenuExpanded = false
                        onStartLiveClick()
                    }
                )
                DropdownMenuItem(
                    text = {
                        Text(
                            text = "Unirme",
                            color = menuTextColor,
                            fontSize = 14.sp,
                            fontWeight = if (liveStatus == LiveSessionStatus.Joined) {
                                FontWeight.SemiBold
                            } else {
                                FontWeight.Normal
                            }
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Groups,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = if (liveStatus == LiveSessionStatus.Joined) accentRed else menuTextColor
                        )
                    },
                    onClick = {
                        liveMenuExpanded = false
                        onJoinLiveClick()
                    }
                )
                HorizontalDivider(thickness = 1.dp, color = menuDividerColor)
                DropdownMenuItem(
                    text = {
                        Text(
                            text = "Salir",
                            color = if (isLiveActive) accentRed else menuTextColor.copy(alpha = 0.45f),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ExitToApp,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = if (isLiveActive) accentRed else menuTextColor.copy(alpha = 0.45f)
                        )
                    },
                    enabled = isLiveActive,
                    onClick = {
                        liveMenuExpanded = false
                        onLeaveLiveClick()
                    }
                )
            }
        }

        // Menú de tres puntos
        Box {
            Surface(
                onClick = { optionsMenuExpanded = true },
                shape = RoundedCornerShape(10.dp),
                color = pillBg
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .border(1.dp, menuDividerColor, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = "Opciones de presentación",
                        modifier = Modifier.size(22.dp),
                        tint = if (isLightMode) LightInkBlack else MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            DropdownMenu(
                expanded = optionsMenuExpanded,
                onDismissRequest = { optionsMenuExpanded = false },
                containerColor = menuBg
            ) {
                DropdownMenuItem(
                    text = {
                        Text(
                            text = if (isLightMode) "Modo oscuro" else "Modo claro",
                            color = menuTextColor,
                            fontSize = 14.sp
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = if (isLightMode) {
                                Icons.Outlined.DarkMode
                            } else {
                                Icons.Outlined.LightMode
                            },
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = menuTextColor
                        )
                    },
                    onClick = {
                        optionsMenuExpanded = false
                        onToggleLightMode()
                    }
                )
                HorizontalDivider(thickness = 1.dp, color = menuDividerColor)
                DropdownMenuItem(
                    text = {
                        Text(
                            text = "Subir semitono (+½)",
                            color = menuTextColor,
                            fontSize = 14.sp
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.ArrowUpward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = menuTextColor
                        )
                    },
                    onClick = { onTransposeUp() }
                )
                DropdownMenuItem(
                    text = {
                        Text(
                            text = "Bajar semitono (-½)",
                            color = menuTextColor,
                            fontSize = 14.sp
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.ArrowDownward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = menuTextColor
                        )
                    },
                    onClick = { onTransposeDown() }
                )
                if (semitoneOffset != 0) {
                    HorizontalDivider(thickness = 1.dp, color = menuDividerColor)
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "Tono original",
                                color = accentRed,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = accentRed
                            )
                        },
                        onClick = {
                            optionsMenuExpanded = false
                            onResetTranspose()
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun PresentationSongHeader(
    title: String,
    subtitle: String,
    isLightMode: Boolean,
    semitoneOffset: Int,
    liveStatus: LiveSessionStatus,
    onResetTranspose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val titleColor = if (isLightMode) LightInkBlack else MaterialTheme.colorScheme.onBackground
    val subtitleColor = if (isLightMode) LightInkSecondary else MaterialTheme.colorScheme.onSurfaceVariant
    val accentColor = if (isLightMode) LightChordRed else MaterialTheme.colorScheme.primary

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = title,
            color = titleColor,
            fontSize = 21.sp,
            lineHeight = 26.sp,
            fontWeight = FontWeight.SemiBold
        )
        Row(
            modifier = Modifier.padding(top = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = subtitle,
                color = subtitleColor,
                fontSize = 12.sp,
                lineHeight = 18.sp
            )
            if (liveStatus != LiveSessionStatus.Inactive) {
                Text(
                    text = if (liveStatus == LiveSessionStatus.Hosting) {
                        "• Transmitiendo"
                    } else {
                        "• Conectado en vivo"
                    },
                    color = accentColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            if (semitoneOffset != 0) {
                val sign = if (semitoneOffset > 0) "+" else ""
                Text(
                    text = "${sign}${semitoneOffset} st • Restablecer",
                    color = accentColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable(onClick = onResetTranspose)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
fun PresentationSongSectionBlock(
    section: SongSection,
    modifier: Modifier = Modifier,
    semitoneOffset: Int = 0,
    fontSize: TextUnit = 18.sp,
    lyricColor: Color = MaterialTheme.colorScheme.onBackground,
    chordColor: Color = MaterialTheme.colorScheme.primary
) {
    val lines = remember(section.chordedLyrics, semitoneOffset) {
        section.chordedLyrics
            .lines()
            .filter { it.isNotBlank() }
            .map { line -> ChordLineParser.transposeLine(line, semitoneOffset) }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        lines.forEach { line ->
            ChordLyricLine(
                rawLine = line,
                isChorus = section.isChorus,
                fontSize = fontSize,
                lyricColor = lyricColor,
                chordColor = chordColor
            )
        }
    }
}

internal object PresentationLayoutHelper {
    private const val MIN_SINGLE_SECTION_LINES_FOR_SPLIT = 6

    fun shouldUseTwoColumns(
        isTablet: Boolean,
        availableWidthPx: Int,
        columnGapPx: Int,
        maxLineWidthPx: Int,
        sectionCount: Int,
        totalLineCount: Int
    ): Boolean {
        if (!isTablet) return false
        if (sectionCount < 2 && totalLineCount < MIN_SINGLE_SECTION_LINES_FOR_SPLIT) return false
        val columnWidthPx = (availableWidthPx - columnGapPx) / 2
        if (columnWidthPx <= 0) return false
        return maxLineWidthPx <= columnWidthPx
    }

    fun splitSectionsIntoTwoColumns(
        sections: List<SongSection>
    ): Pair<List<SongSection>, List<SongSection>> {
        if (sections.isEmpty()) return emptyList<SongSection>() to emptyList()
        if (sections.size == 1) {
            val section = sections.first()
            val nonBlankLines = section.chordedLyrics.lines().filter { it.isNotBlank() }
            if (nonBlankLines.size < MIN_SINGLE_SECTION_LINES_FOR_SPLIT) {
                return sections to emptyList()
            }
            val splitPoint = (nonBlankLines.size + 1) / 2
            val leftSection = section.copy(
                id = "${section.id}_col1",
                chordedLyrics = nonBlankLines.take(splitPoint).joinToString("\n")
            )
            val rightSection = section.copy(
                id = "${section.id}_col2",
                chordedLyrics = nonBlankLines.drop(splitPoint).joinToString("\n")
            )
            return listOf(leftSection) to listOf(rightSection)
        }

        val weights = sections.map { section ->
            section.chordedLyrics.lines().count { it.isNotBlank() }.coerceAtLeast(1) + 1
        }
        val totalWeight = weights.sum()
        var bestSplit = 1
        var bestDiff = Int.MAX_VALUE
        var leftWeight = 0

        for (index in 0 until sections.lastIndex) {
            leftWeight += weights[index]
            val diff = abs(totalWeight - 2 * leftWeight)
            if (diff < bestDiff) {
                bestDiff = diff
                bestSplit = index + 1
            }
        }
        return sections.subList(0, bestSplit) to sections.subList(bestSplit, sections.size)
    }
}

@Composable
fun PresentationSongLyricsBody(
    sections: List<SongSection>,
    isTablet: Boolean,
    semitoneOffset: Int,
    fontSize: TextUnit,
    lyricColor: Color,
    chordColor: Color,
    scrollState: ScrollState,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()
    val baseTitleMedium = MaterialTheme.typography.titleMedium
    val columnGapDp = 32.dp
    val columnGapPx = with(density) { columnGapDp.roundToPx() }
    val minChordGapPx = with(density) { 10.dp.roundToPx() }

    val (maxLineWidthPx, totalLineCount) = remember(
        sections,
        semitoneOffset,
        fontSize,
        baseTitleMedium,
        minChordGapPx
    ) {
        val chorusLyricStyle = baseTitleMedium.copy(
            fontSize = fontSize,
            lineHeight = fontSize * 1.35f,
            fontWeight = FontWeight.Bold
        )
        val verseLyricStyle = baseTitleMedium.copy(
            fontSize = fontSize,
            lineHeight = fontSize * 1.35f,
            fontWeight = FontWeight.Normal
        )
        val chordStyle = baseTitleMedium.copy(
            fontSize = fontSize,
            lineHeight = fontSize * 1.25f,
            fontWeight = FontWeight.SemiBold
        )
        var maxWidth = 0
        var lineCount = 0
        sections.forEach { section ->
            val lyricStyle = if (section.isChorus) chorusLyricStyle else verseLyricStyle
            section.chordedLyrics
                .lines()
                .filter { it.isNotBlank() }
                .forEach { rawLine ->
                    lineCount++
                    val transposed = ChordLineParser.transposeLine(rawLine, semitoneOffset)
                    val requiredWidth = measureChordLineRequiredWidthPx(
                        rawLine = transposed,
                        lyricStyle = lyricStyle,
                        chordStyle = chordStyle,
                        minChordGapPx = minChordGapPx,
                        textMeasurer = textMeasurer
                    )
                    if (requiredWidth > maxWidth) {
                        maxWidth = requiredWidth
                    }
                }
        }
        maxWidth to lineCount
    }

    BoxWithConstraints(modifier = modifier) {
        val useTwoColumns = PresentationLayoutHelper.shouldUseTwoColumns(
            isTablet = isTablet,
            availableWidthPx = constraints.maxWidth,
            columnGapPx = columnGapPx,
            maxLineWidthPx = maxLineWidthPx,
            sectionCount = sections.size,
            totalLineCount = totalLineCount
        )

        if (useTwoColumns) {
            val (leftSections, rightSections) = remember(sections) {
                PresentationLayoutHelper.splitSectionsIntoTwoColumns(sections)
            }
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState),
                horizontalArrangement = Arrangement.spacedBy(columnGapDp),
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    leftSections.forEach { section ->
                        PresentationSongSectionBlock(
                            section = section,
                            semitoneOffset = semitoneOffset,
                            fontSize = fontSize,
                            lyricColor = lyricColor,
                            chordColor = chordColor
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    rightSections.forEach { section ->
                        PresentationSongSectionBlock(
                            section = section,
                            semitoneOffset = semitoneOffset,
                            fontSize = fontSize,
                            lyricColor = lyricColor,
                            chordColor = chordColor
                        )
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                sections.forEach { section ->
                    PresentationSongSectionBlock(
                        section = section,
                        semitoneOffset = semitoneOffset,
                        fontSize = fontSize,
                        lyricColor = lyricColor,
                        chordColor = chordColor
                    )
                }
            }
        }
    }
}

@Composable
fun PresentationBottomControlBar(
    isLightMode: Boolean,
    currentIndex: Int,
    totalSongs: Int,
    canZoomOut: Boolean,
    canZoomIn: Boolean,
    onZoomOutClick: () -> Unit,
    onZoomInClick: () -> Unit,
    onPreviousSongClick: () -> Unit,
    onNextSongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pillBg = if (isLightMode) LightSurfaceChip else DarkMenuSurface
    val pillBorder = if (isLightMode) LightBorder else DarkBorder
    val iconActive = if (isLightMode) LightInkBlack else MaterialTheme.colorScheme.onBackground
    val iconDisabled = if (isLightMode) {
        LightInkBlack.copy(alpha = 0.25f)
    } else {
        MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
    }
    val counterColor = if (isLightMode) LightInkSecondary else MaterialTheme.colorScheme.onSurfaceVariant
    val canGoPrevious = currentIndex > 0
    val canGoNext = currentIndex < totalSongs - 1

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Controles de Alejar / Agrandar
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = pillBg
        ) {
            Row(
                modifier = Modifier
                    .height(40.dp)
                    .border(1.dp, pillBorder, RoundedCornerShape(10.dp))
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onZoomOutClick,
                    enabled = canZoomOut,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ZoomOut,
                        contentDescription = "Alejar texto",
                        modifier = Modifier.size(20.dp),
                        tint = if (canZoomOut) iconActive else iconDisabled
                    )
                }
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(18.dp)
                        .background(pillBorder)
                )
                IconButton(
                    onClick = onZoomInClick,
                    enabled = canZoomIn,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ZoomIn,
                        contentDescription = "Agrandar texto",
                        modifier = Modifier.size(20.dp),
                        tint = if (canZoomIn) iconActive else iconDisabled
                    )
                }
            }
        }

        Text(
            text = "${currentIndex + 1} / $totalSongs",
            color = counterColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )

        // Botones simples de navegación < >
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = pillBg
        ) {
            Row(
                modifier = Modifier
                    .height(40.dp)
                    .border(1.dp, pillBorder, RoundedCornerShape(10.dp))
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onPreviousSongClick,
                    enabled = canGoPrevious,
                    modifier = Modifier.size(38.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                        contentDescription = "Canto anterior",
                        modifier = Modifier.size(24.dp),
                        tint = if (canGoPrevious) iconActive else iconDisabled
                    )
                }
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(18.dp)
                        .background(pillBorder)
                )
                IconButton(
                    onClick = onNextSongClick,
                    enabled = canGoNext,
                    modifier = Modifier.size(38.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = "Siguiente canto",
                        modifier = Modifier.size(24.dp),
                        tint = if (canGoNext) iconActive else iconDisabled
                    )
                }
            }
        }
    }
}

@Composable
fun JoinLiveSessionDialog(
    onDismiss: () -> Unit,
    onConfirmJoin: (String) -> Unit
) {
    var sessionCode by remember { mutableStateOf("CORO-42") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkMenuSurface,
        icon = {
            Icon(
                imageVector = Icons.Outlined.Groups,
                contentDescription = null,
                modifier = Modifier.size(26.dp),
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = {
            Text(
                text = "Unirse a sesión en vivo",
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Ingresa el código compartido por el director para sincronizar los cantos.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
                RepertoireOutlinedTextField(
                    label = "Código de sesión",
                    value = sessionCode,
                    onValueChange = { sessionCode = it.uppercase() },
                    placeholder = "Ej. CORO-42"
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (sessionCode.isNotBlank()) {
                        onConfirmJoin(sessionCode.trim())
                    }
                }
            ) {
                Text(
                    text = "Unirme",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Cancelar",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    )
}

internal val LightInkBlack = Color(0xFF111111)
internal val LightInkSecondary = Color(0xFF4A4A52)
internal val LightChordRed = Color(0xFFD90429)
private val LightSurfaceChip = Color(0xFFF2F2F5)
private val LightBorder = Color(0xFFDCDCE2)
private val DarkMenuSurface = Color(0xFF17171B)
private val DarkBorder = Color(0xFF2B2A32)
