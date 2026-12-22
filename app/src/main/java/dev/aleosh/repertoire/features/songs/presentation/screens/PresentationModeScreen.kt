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
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import dev.aleosh.repertoire.core.theme.RepertoireTheme
import dev.aleosh.repertoire.features.songs.presentation.components.JoinLiveSessionDialog
import dev.aleosh.repertoire.features.songs.presentation.components.LiveSessionStatus
import dev.aleosh.repertoire.features.songs.presentation.components.PresentationBottomControlBar
import dev.aleosh.repertoire.features.songs.presentation.components.PresentationControlRow
import dev.aleosh.repertoire.features.songs.presentation.components.PresentationSongLyricsBody
import dev.aleosh.repertoire.features.songs.presentation.components.PresentationSongTopHeader
import dev.aleosh.repertoire.features.songs.presentation.model.PresentationSong
import dev.aleosh.repertoire.features.songs.presentation.model.SongMockData
import kotlinx.coroutines.launch

@Composable
fun PresentationModeScreen(
    onBackClick: () -> Unit,
    initialSongIndex: Int = 0,
    songs: List<PresentationSong> = SongMockData.presentationSongs,
    initialLightMode: Boolean = false
) {
    val safeInitialIndex = initialSongIndex.coerceIn(0, (songs.size - 1).coerceAtLeast(0))
    var currentIndex by rememberSaveable(safeInitialIndex) {
        mutableIntStateOf(safeInitialIndex)
    }
    var isLightMode by rememberSaveable { mutableStateOf(initialLightMode) }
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
    }

    // Bind full design system to active presentation theme (Dark #101014 or Light #FFFFFF)
    RepertoireTheme(darkTheme = !isLightMode) {
        val colors = RepertoireTheme.colors
        val backgroundColor by animateColorAsState(
            targetValue = colors.presentationBackground,
            animationSpec = tween(durationMillis = 220),
            label = "presentation background"
        )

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
                    PresentationSongTopHeader(
                        title = currentSong.title,
                        subtitle = currentSong.categoryLabel,
                        liveStatus = liveStatus,
                        onCloseClick = onBackClick
                    )

                    PresentationControlRow(
                        isLightMode = isLightMode,
                        liveStatus = liveStatus,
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
                                snackbarHostState.showSnackbar("Abandonaste la sesión en vivo")
                            }
                        },
                        onToggleLightMode = { isLightMode = !isLightMode },
                        modifier = Modifier.padding(top = 14.dp)
                    )

                    PresentationSongLyricsBody(
                        sections = currentSong.sections,
                        isTablet = isTablet,
                        semitoneOffset = 0,
                        fontSize = fontSizeSp.sp,
                        lyricColor = colors.textPrimary,
                        chordColor = colors.chordAccent,
                        scrollState = scrollState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(top = 20.dp)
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
                        modifier = Modifier.padding(top = 14.dp)
                    )
                }
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 72.dp, start = 16.dp, end = 16.dp)
            )
        }
    }
}

private const val MIN_FONT_SIZE_SP = 12f
private const val DEFAULT_FONT_SIZE_SP = 17f
private const val PHONE_MAX_FONT_SIZE_SP = 32f
private const val TABLET_MAX_FONT_SIZE_SP = 40f
private const val FONT_SIZE_STEP_SP = 2f
private const val TABLET_SMALLEST_WIDTH_DP = 600

@Preview(name = "MODO PRESENTACIÓN 01 - Oscuro", showBackground = true, widthDp = 430, heightDp = 932)
@Composable
private fun PresentationModeScreenDarkPreview() {
    PresentationModeScreen(onBackClick = {}, initialLightMode = false)
}

@Preview(name = "MODO PRESENTACIÓN 01 - Claro", showBackground = true, widthDp = 430, heightDp = 932)
@Composable
private fun PresentationModeScreenLightPreview() {
    PresentationModeScreen(onBackClick = {}, initialLightMode = true)
}

@Preview(name = "MODO PRESENTACIÓN 01 - Tableta Horizontal", showBackground = true, widthDp = 1280, heightDp = 800)
@Composable
private fun PresentationModeTabletLandscapePreview() {
    PresentationModeScreen(onBackClick = {}, initialLightMode = false)
}
