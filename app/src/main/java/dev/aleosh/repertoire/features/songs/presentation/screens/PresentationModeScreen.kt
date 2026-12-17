package dev.aleosh.repertoire.features.songs.presentation.screens

import android.app.Activity
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import dev.aleosh.repertoire.core.theme.RepertoireTheme
import dev.aleosh.repertoire.features.songs.presentation.components.JoinLiveSessionDialog
import dev.aleosh.repertoire.features.songs.presentation.components.LightChordRed
import dev.aleosh.repertoire.features.songs.presentation.components.LightInkBlack
import dev.aleosh.repertoire.features.songs.presentation.components.LiveSessionStatus
import dev.aleosh.repertoire.features.songs.presentation.components.PresentationBottomControlBar
import dev.aleosh.repertoire.features.songs.presentation.components.PresentationSongHeader
import dev.aleosh.repertoire.features.songs.presentation.components.PresentationSongLyricsBody
import dev.aleosh.repertoire.features.songs.presentation.components.PresentationTopBar
import dev.aleosh.repertoire.features.songs.presentation.model.PresentationSong
import dev.aleosh.repertoire.features.songs.presentation.model.SongMockData
import kotlinx.coroutines.launch

@Composable
fun PresentationModeScreen(
    onBackClick: () -> Unit,
    initialSongIndex: Int = 0,
    songs: List<PresentationSong> = SongMockData.presentationSongs
) {
    val safeInitialIndex = initialSongIndex.coerceIn(0, (songs.size - 1).coerceAtLeast(0))
    var currentIndex by rememberSaveable(safeInitialIndex) {
        mutableIntStateOf(safeInitialIndex)
    }
    var isLightMode by rememberSaveable { mutableStateOf(false) }
    var semitoneOffset by rememberSaveable { mutableIntStateOf(0) }
    var fontSizeSp by rememberSaveable { mutableFloatStateOf(DEFAULT_FONT_SIZE_SP) }
    var liveStatus by rememberSaveable { mutableStateOf(LiveSessionStatus.Inactive) }
    var showJoinLiveDialog by rememberSaveable { mutableStateOf(false) }

    val currentSong = songs.getOrElse(currentIndex) { SongMockData.presentationSongs.first() }
    val scrollState = rememberScrollState()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val configuration = LocalConfiguration.current
    val isTablet = configuration.smallestScreenWidthDp >= TABLET_SMALLEST_WIDTH_DP
    val maxFontSizeSp = if (isTablet) TABLET_MAX_FONT_SIZE_SP else PHONE_MAX_FONT_SIZE_SP

    val view = LocalView.current
    DisposableEffect(view, isLightMode) {
        val window = (view.context as? Activity)?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        controller?.isAppearanceLightStatusBars = isLightMode
        controller?.isAppearanceLightNavigationBars = isLightMode
        onDispose {
            controller?.isAppearanceLightStatusBars = false
            controller?.isAppearanceLightNavigationBars = false
        }
    }

    LaunchedEffect(currentIndex) {
        scrollState.scrollTo(0)
        semitoneOffset = 0
    }

    if (showJoinLiveDialog) {
        JoinLiveSessionDialog(
            onDismiss = { showJoinLiveDialog = false },
            onConfirmJoin = { code ->
                showJoinLiveDialog = false
                liveStatus = LiveSessionStatus.Joined
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("Conectado a la sesión en vivo ($code)")
                }
            }
        )
    }

    val backgroundColor by animateColorAsState(
        targetValue = if (isLightMode) Color.White else MaterialTheme.colorScheme.background,
        animationSpec = tween(durationMillis = 220),
        label = "presentation background"
    )
    val lyricColor = if (isLightMode) LightInkBlack else MaterialTheme.colorScheme.onBackground
    val chordColor = if (isLightMode) LightChordRed else MaterialTheme.colorScheme.primary

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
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
                PresentationTopBar(
                    isLightMode = isLightMode,
                    semitoneOffset = semitoneOffset,
                    liveStatus = liveStatus,
                    onBackClick = onBackClick,
                    onStartLiveClick = {
                        liveStatus = LiveSessionStatus.Hosting
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("Sesión en vivo iniciada • Código: CORO-42")
                        }
                    },
                    onJoinLiveClick = { showJoinLiveDialog = true },
                    onLeaveLiveClick = {
                        liveStatus = LiveSessionStatus.Inactive
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("Saliste de la sesión en vivo")
                        }
                    },
                    onToggleLightMode = { isLightMode = !isLightMode },
                    onTransposeUp = {
                        semitoneOffset = if (semitoneOffset >= 11) 0 else semitoneOffset + 1
                    },
                    onTransposeDown = {
                        semitoneOffset = if (semitoneOffset <= -11) 0 else semitoneOffset - 1
                    },
                    onResetTranspose = { semitoneOffset = 0 }
                )
                PresentationSongHeader(
                    title = currentSong.title,
                    subtitle = currentSong.categoryLabel,
                    isLightMode = isLightMode,
                    semitoneOffset = semitoneOffset,
                    liveStatus = liveStatus,
                    onResetTranspose = { semitoneOffset = 0 },
                    modifier = Modifier.padding(top = 16.dp)
                )
                PresentationSongLyricsBody(
                    sections = currentSong.sections,
                    isTablet = isTablet,
                    semitoneOffset = semitoneOffset,
                    fontSize = fontSizeSp.sp,
                    lyricColor = lyricColor,
                    chordColor = chordColor,
                    scrollState = scrollState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(top = 18.dp)
                )
                PresentationBottomControlBar(
                    isLightMode = isLightMode,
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
                    modifier = Modifier.padding(top = 14.dp)
                )
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 68.dp, start = 16.dp, end = 16.dp)
        )
    }
}

private const val MIN_FONT_SIZE_SP = 12f
private const val DEFAULT_FONT_SIZE_SP = 18f
private const val PHONE_MAX_FONT_SIZE_SP = 32f
private const val TABLET_MAX_FONT_SIZE_SP = 40f
private const val FONT_SIZE_STEP_SP = 2f
private const val TABLET_SMALLEST_WIDTH_DP = 600

@Preview(name = "Modo Presentación - Teléfono", showBackground = true, widthDp = 428, heightDp = 926)
@Composable
private fun PresentationModeScreenPreview() {
    RepertoireTheme {
        PresentationModeScreen(onBackClick = {})
    }
}

@Preview(name = "Modo Presentación - Tableta Vertical", showBackground = true, widthDp = 800, heightDp = 1280)
@Composable
private fun PresentationModeTabletPortraitPreview() {
    RepertoireTheme {
        PresentationModeScreen(onBackClick = {})
    }
}

@Preview(name = "Modo Presentación - Tableta Horizontal", showBackground = true, widthDp = 1280, heightDp = 800)
@Composable
private fun PresentationModeTabletLandscapePreview() {
    RepertoireTheme {
        PresentationModeScreen(onBackClick = {})
    }
}
