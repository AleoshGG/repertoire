package dev.aleosh.repertoire.features.songs.presentation.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Podcasts
import androidx.compose.material.icons.outlined.ZoomIn
import androidx.compose.material.icons.outlined.ZoomOut
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import dev.aleosh.repertoire.core.theme.FiraCodeFontFamily
import dev.aleosh.repertoire.core.theme.RepertoireTheme
import dev.aleosh.repertoire.core.ui.components.ChordLineParser
import dev.aleosh.repertoire.core.ui.components.ChordLyricLine
import dev.aleosh.repertoire.core.ui.components.RepertoireGlassDualButton
import dev.aleosh.repertoire.core.ui.components.RepertoireGlassIconButton
import dev.aleosh.repertoire.core.ui.components.RepertoireGlassMenu
import dev.aleosh.repertoire.core.ui.components.RepertoireGlassMenuDivider
import dev.aleosh.repertoire.core.ui.components.RepertoireGlassMenuItem
import dev.aleosh.repertoire.core.ui.components.RepertoireGlassPillButton
import dev.aleosh.repertoire.core.ui.components.RepertoireGlassVariant
import dev.aleosh.repertoire.core.ui.components.RepertoireOutlinedTextField
import dev.aleosh.repertoire.core.ui.components.measureChordLineRequiredWidthPx
import dev.aleosh.repertoire.features.songs.presentation.model.SongSection
import kotlin.math.abs

enum class LiveSessionStatus {
    Inactive,
    Hosting,
    Joined
}

/**
 * Full-screen header matching `MODO PRESENTACIÓN 01` & `MODO ENSAYO 01`:
 * glass square `X` close button on the left + song title + category subtitle.
 */
@Composable
fun PresentationSongTopHeader(
    title: String,
    subtitle: String,
    onCloseClick: () -> Unit,
    modifier: Modifier = Modifier,
    liveStatus: LiveSessionStatus = LiveSessionStatus.Inactive
) {
    val colors = RepertoireTheme.colors

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        RepertoireGlassIconButton(
            icon = Icons.Rounded.Close,
            contentDescription = "Cerrar",
            onClick = onCloseClick
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (liveStatus != LiveSessionStatus.Inactive) {
                    Text(
                        text = if (liveStatus == LiveSessionStatus.Hosting) {
                            "• Transmitiendo"
                        } else {
                            "• Conectado en vivo"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.chordAccent
                    )
                }
            }
        }
    }
}

/**
 * Control strip matching `MODO PRESENTACIÓN 01 - Live` (`38:1114`) & `- Claro` (`38:1213`):
 * glass `● LIVE ⌄` dropdown pill (Iniciar / Unirme / Abandonar) + glass theme toggle (Sun/Moon).
 */
@Composable
fun PresentationControlRow(
    isLightMode: Boolean,
    liveStatus: LiveSessionStatus,
    onStartLiveClick: () -> Unit,
    onJoinLiveClick: () -> Unit,
    onLeaveLiveClick: () -> Unit,
    onToggleLightMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = RepertoireTheme.colors
    var liveMenuExpanded by remember { mutableStateOf(false) }
    val isLiveActive = liveStatus != LiveSessionStatus.Inactive

    val pulseTransition = rememberInfiniteTransition(label = "live dot pulse")
    val liveDotAlpha by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.28f,
        animationSpec = infiniteRepeatable(
            animation = tween(750),
            repeatMode = RepeatMode.Reverse
        ),
        label = "live dot alpha"
    )

    val liveVariant = when {
        isLiveActive -> RepertoireGlassVariant.PrimaryPill
        !isLightMode -> RepertoireGlassVariant.PrimaryPill
        else -> RepertoireGlassVariant.Neutral
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box {
            RepertoireGlassPillButton(
                onClick = { liveMenuExpanded = true },
                variant = liveVariant,
                height = 40.dp,
                contentPadding = PaddingValues(horizontal = 14.dp)
            ) { contentColor ->
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .alpha(if (isLiveActive) liveDotAlpha else 1f)
                        .clip(CircleShape)
                        .background(
                            if (liveVariant == RepertoireGlassVariant.Neutral) {
                                colors.chordAccent
                            } else {
                                contentColor
                            }
                        )
                )
                Text(
                    text = "LIVE",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp
                    ),
                    color = contentColor
                )
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "Opciones de Live",
                    modifier = Modifier.size(16.dp),
                    tint = contentColor
                )
            }

            RepertoireGlassMenu(
                expanded = liveMenuExpanded,
                onDismissRequest = { liveMenuExpanded = false }
            ) {
                RepertoireGlassMenuItem(
                    text = "Iniciar",
                    icon = Icons.Outlined.Podcasts,
                    isHighlighted = liveStatus == LiveSessionStatus.Hosting,
                    onClick = {
                        liveMenuExpanded = false
                        onStartLiveClick()
                    }
                )
                RepertoireGlassMenuItem(
                    text = "Unirme",
                    icon = Icons.Filled.Groups,
                    isHighlighted = liveStatus == LiveSessionStatus.Joined,
                    onClick = {
                        liveMenuExpanded = false
                        onJoinLiveClick()
                    }
                )
                RepertoireGlassMenuDivider()
                RepertoireGlassMenuItem(
                    text = "Abandonar",
                    icon = Icons.AutoMirrored.Rounded.ExitToApp,
                    isDestructive = true,
                    enabled = isLiveActive,
                    onClick = {
                        liveMenuExpanded = false
                        onLeaveLiveClick()
                    }
                )
            }
        }

        RepertoireGlassIconButton(
            icon = if (isLightMode) Icons.Outlined.DarkMode else Icons.Outlined.LightMode,
            contentDescription = if (isLightMode) "Cambiar a modo oscuro" else "Cambiar a modo claro",
            onClick = onToggleLightMode
        )
    }
}

@Composable
fun PresentationSongSectionBlock(
    section: SongSection,
    modifier: Modifier = Modifier,
    semitoneOffset: Int = 0,
    fontSize: TextUnit = 18.sp,
    lyricColor: Color = RepertoireTheme.colors.textPrimary,
    chordColor: Color = RepertoireTheme.colors.chordAccent
) {
    val lines = remember(section.chordedLyrics, semitoneOffset) {
        section.chordedLyrics
            .lines()
            .filter { it.isNotBlank() }
            .map { line -> ChordLineParser.transposeLine(line, semitoneOffset) }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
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
        val chordFontSize = fontSize * 0.88f
        val chordStyle = baseTitleMedium.copy(
            fontFamily = FiraCodeFontFamily,
            fontSize = chordFontSize,
            lineHeight = chordFontSize * 1.25f,
            fontWeight = FontWeight.Bold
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

/**
 * Shared glass footer for PresentationMode and RehearsalMode:
 * left `[🔍- | 🔍+]`, optional center `1 / 9` and right `[< | >]` when browsing a schema.
 */
@Composable
fun PresentationBottomControlBar(
    currentIndex: Int,
    totalSongs: Int,
    canZoomOut: Boolean,
    canZoomIn: Boolean,
    onZoomOutClick: () -> Unit,
    onZoomInClick: () -> Unit,
    onPreviousSongClick: () -> Unit,
    onNextSongClick: () -> Unit,
    modifier: Modifier = Modifier,
    showSongNavigation: Boolean = true
) {
    val colors = RepertoireTheme.colors
    val canGoPrevious = currentIndex > 0
    val canGoNext = currentIndex < totalSongs - 1

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        RepertoireGlassDualButton(
            leftIcon = Icons.Outlined.ZoomOut,
            leftContentDescription = "Alejar texto",
            leftEnabled = canZoomOut,
            onLeftClick = onZoomOutClick,
            rightIcon = Icons.Outlined.ZoomIn,
            rightContentDescription = "Agrandar texto",
            rightEnabled = canZoomIn,
            onRightClick = onZoomInClick
        )

        if (showSongNavigation) {
            Text(
                text = "${currentIndex + 1} / $totalSongs",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = colors.textMuted
            )

            RepertoireGlassDualButton(
                leftIcon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                leftContentDescription = "Canto anterior",
                leftEnabled = canGoPrevious,
                onLeftClick = onPreviousSongClick,
                rightIcon = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                rightContentDescription = "Canto siguiente",
                rightEnabled = canGoNext,
                onRightClick = onNextSongClick,
                iconSize = 22.dp
            )
        }
    }
}

@Composable
fun JoinLiveSessionDialog(
    onDismiss: () -> Unit,
    onConfirmJoin: (String) -> Unit
) {
    val colors = RepertoireTheme.colors
    var sessionCode by remember { mutableStateOf("CORO-42") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.cardSurfaceSolid,
        title = {
            Text(
                text = "Unirse a sesión en vivo",
                style = MaterialTheme.typography.titleLarge,
                color = colors.textPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Ingresa el código que compartió el director para sincronizar los cantos.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
                RepertoireOutlinedTextField(
                    value = sessionCode,
                    onValueChange = { sessionCode = it.uppercase() },
                    placeholder = "Ej. CORO-42"
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val normalized = sessionCode.trim().ifBlank { "CORO-42" }
                    onConfirmJoin(normalized)
                }
            ) {
                Text(
                    text = "Unirme",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Cancelar",
                    color = colors.textSecondary
                )
            }
        }
    )
}
