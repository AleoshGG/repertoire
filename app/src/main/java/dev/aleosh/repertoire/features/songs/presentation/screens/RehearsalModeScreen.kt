package dev.aleosh.repertoire.features.songs.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.aleosh.repertoire.core.theme.RepertoireTheme
import dev.aleosh.repertoire.features.songs.presentation.components.PresentationBottomControlBar
import dev.aleosh.repertoire.features.songs.presentation.components.PresentationSongLyricsBody
import dev.aleosh.repertoire.features.songs.presentation.components.PresentationSongTopHeader
import dev.aleosh.repertoire.features.songs.presentation.components.RehearsalActiveToolsStrip
import dev.aleosh.repertoire.features.songs.presentation.components.RehearsalStateHelper
import dev.aleosh.repertoire.features.songs.presentation.components.RehearsalSupportControlsRow
import dev.aleosh.repertoire.features.songs.presentation.model.PresentationSong
import dev.aleosh.repertoire.features.songs.presentation.model.SongMockData
import kotlinx.coroutines.delay

@Composable
fun RehearsalModeScreen(
    onBackClick: () -> Unit,
    initialSongIndex: Int = 0,
    isSchemaMode: Boolean = true,
    songs: List<PresentationSong> = SongMockData.presentationSongs
) {
    val colors = RepertoireTheme.colors
    val safeInitialIndex = initialSongIndex.coerceIn(0, (songs.size - 1).coerceAtLeast(0))
    var currentIndex by rememberSaveable(safeInitialIndex) { mutableIntStateOf(safeInitialIndex) }
    var semitoneOffset by rememberSaveable { mutableIntStateOf(0) }
    var fontSizeSp by rememberSaveable { mutableFloatStateOf(DEFAULT_FONT_SIZE_SP) }
    var isAudioPlaying by rememberSaveable { mutableStateOf(false) }
    var audioProgress by rememberSaveable { mutableFloatStateOf(0f) }
    var isMetronomeActive by rememberSaveable { mutableStateOf(false) }
    var bpm by rememberSaveable { mutableIntStateOf(RehearsalStateHelper.DEFAULT_BPM) }
    var beatIndex by remember { mutableIntStateOf(0) }

    val currentSong = songs.getOrElse(currentIndex) { SongMockData.presentationSongs.first() }
    val baseKey = remember(currentSong.id) {
        val allLyrics = currentSong.sections.joinToString("\n") { it.chordedLyrics }
        RehearsalStateHelper.extractBaseKeyFromSections(allLyrics)
    }
    val currentKeyLabel = remember(baseKey, semitoneOffset) {
        RehearsalStateHelper.computeTransposedKey(baseKey, semitoneOffset)
    }

    val scrollState = rememberScrollState()
    val configuration = LocalConfiguration.current
    val isTablet = configuration.smallestScreenWidthDp >= TABLET_SMALLEST_WIDTH_DP
    val maxFontSizeSp = if (isTablet) TABLET_MAX_FONT_SIZE_SP else PHONE_MAX_FONT_SIZE_SP

    LaunchedEffect(currentIndex) {
        scrollState.scrollTo(0)
        semitoneOffset = 0
        isAudioPlaying = false
        audioProgress = 0f
    }

    LaunchedEffect(isAudioPlaying) {
        while (isAudioPlaying) {
            delay(350)
            audioProgress = if (audioProgress >= 1f) 0f else (audioProgress + 0.02f).coerceAtMost(1f)
        }
    }

    LaunchedEffect(isMetronomeActive, bpm) {
        if (!isMetronomeActive) {
            beatIndex = 0
            return@LaunchedEffect
        }
        val beatIntervalMs = (60_000L / bpm.coerceAtLeast(RehearsalStateHelper.MIN_BPM))
        while (isMetronomeActive) {
            delay(beatIntervalMs)
            beatIndex = (beatIndex + 1) % 4
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.presentationBackground)
            .safeDrawingPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = if (isTablet) 32.dp else 24.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = if (isTablet) 1200.dp else 600.dp)
                    .fillMaxSize()
            ) {
                PresentationSongTopHeader(
                    title = currentSong.title,
                    subtitle = currentSong.categoryLabel,
                    onCloseClick = onBackClick
                )

                RehearsalSupportControlsRow(
                    isAudioPlaying = isAudioPlaying,
                    isMetronomeActive = isMetronomeActive,
                    currentKeyLabel = currentKeyLabel,
                    onToggleAudio = { isAudioPlaying = !isAudioPlaying },
                    onToggleMetronome = { isMetronomeActive = !isMetronomeActive },
                    onTransposeDown = {
                        semitoneOffset = RehearsalStateHelper.stepSemitone(semitoneOffset, -1)
                    },
                    onTransposeUp = {
                        semitoneOffset = RehearsalStateHelper.stepSemitone(semitoneOffset, +1)
                    },
                    onResetTranspose = { semitoneOffset = 0 },
                    modifier = Modifier.padding(top = 14.dp)
                )

                RehearsalActiveToolsStrip(
                    isAudioPlaying = isAudioPlaying,
                    audioProgress = audioProgress,
                    isMetronomeActive = isMetronomeActive,
                    bpm = bpm,
                    beatIndex = beatIndex,
                    onToggleAudio = { isAudioPlaying = !isAudioPlaying },
                    onBpmDecrease = { bpm = RehearsalStateHelper.clampBpm(bpm - 4) },
                    onBpmIncrease = { bpm = RehearsalStateHelper.clampBpm(bpm + 4) },
                    modifier = Modifier.padding(top = 10.dp)
                )

                PresentationSongLyricsBody(
                    sections = currentSong.sections,
                    isTablet = isTablet,
                    semitoneOffset = semitoneOffset,
                    fontSize = fontSizeSp.sp,
                    lyricColor = colors.textPrimary,
                    chordColor = colors.chordAccent,
                    scrollState = scrollState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(top = 18.dp)
                )

                PresentationBottomControlBar(
                    currentIndex = currentIndex,
                    totalSongs = songs.size,
                    canZoomOut = fontSizeSp > MIN_FONT_SIZE_SP,
                    canZoomIn = fontSizeSp < maxFontSizeSp,
                    onZoomOutClick = {
                        fontSizeSp = (fontSizeSp - FONT_SIZE_STEP_SP).coerceAtLeast(MIN_FONT_SIZE_SP)
                    },
                    onZoomInClick = {
                        fontSizeSp = (fontSizeSp + FONT_SIZE_STEP_SP).coerceAtMost(maxFontSizeSp)
                    },
                    onPreviousSongClick = {
                        if (currentIndex > 0) currentIndex -= 1
                    },
                    onNextSongClick = {
                        if (currentIndex < songs.lastIndex) currentIndex += 1
                    },
                    showSongNavigation = isSchemaMode && songs.size > 1,
                    modifier = Modifier.padding(top = 14.dp)
                )
            }
        }
    }
}

private const val MIN_FONT_SIZE_SP = 12f
private const val DEFAULT_FONT_SIZE_SP = 17f
private const val PHONE_MAX_FONT_SIZE_SP = 32f
private const val TABLET_MAX_FONT_SIZE_SP = 40f
private const val FONT_SIZE_STEP_SP = 2f
private const val TABLET_SMALLEST_WIDTH_DP = 600

@Preview(name = "MODO ENSAYO ESQUEMA 01", showBackground = true, widthDp = 430, heightDp = 932)
@Composable
private fun RehearsalModeSchemaPreview() {
    RepertoireTheme {
        RehearsalModeScreen(
            onBackClick = {},
            isSchemaMode = true
        )
    }
}

@Preview(name = "MODO ENSAYO CANTO 01", showBackground = true, widthDp = 430, heightDp = 932)
@Composable
private fun RehearsalModeSingleSongPreview() {
    RepertoireTheme {
        RehearsalModeScreen(
            onBackClick = {},
            isSchemaMode = false
        )
    }
}
