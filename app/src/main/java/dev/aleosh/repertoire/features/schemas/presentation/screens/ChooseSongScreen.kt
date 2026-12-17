package dev.aleosh.repertoire.features.schemas.presentation.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.aleosh.repertoire.core.theme.RepertoireTheme
import dev.aleosh.repertoire.core.ui.components.RepertoireBackTopBar
import dev.aleosh.repertoire.core.ui.components.RepertoireSectionHeader
import dev.aleosh.repertoire.core.ui.components.rememberPopSoundPlayer
import dev.aleosh.repertoire.features.home.presentation.components.HomeAdaptiveNavigationLayout
import dev.aleosh.repertoire.features.home.presentation.components.HomeNavigationItem
import dev.aleosh.repertoire.features.schemas.presentation.components.ChooseSongSearchField
import dev.aleosh.repertoire.features.schemas.presentation.components.MusicalPublishingOverlay
import dev.aleosh.repertoire.features.schemas.presentation.components.PublishSchemaButton
import dev.aleosh.repertoire.features.schemas.presentation.components.SlotPagerIndicatorRow
import dev.aleosh.repertoire.features.schemas.presentation.components.SongSearchResultsSection
import dev.aleosh.repertoire.features.schemas.presentation.model.SchemaMockData
import dev.aleosh.repertoire.features.schemas.presentation.model.SchemaSongSlot
import kotlinx.coroutines.launch

@Composable
fun ChooseSongScreen(
    slots: List<SchemaSongSlot>,
    initialSlotIndex: Int,
    onBackClick: () -> Unit,
    onSongSelectedForSlot: (slotId: String, songTitle: String) -> Unit,
    onPreviewSongClick: (Int) -> Unit,
    onPublishComplete: () -> Unit,
    onNavigateHome: () -> Unit,
    onNavigateRepertoire: () -> Unit = {}
) {
    val safeSlots = slots.ifEmpty { SchemaMockData.templates.first().slots }
    val safeInitialPage = initialSlotIndex.coerceIn(0, safeSlots.lastIndex)

    var selectedNavItem by rememberSaveable { mutableStateOf(HomeNavigationItem.Home) }
    var selectionBurstKey by remember { mutableIntStateOf(0) }
    var isPublishing by remember { mutableStateOf(false) }
    val searchQueriesBySlot = remember { mutableStateMapOf<String, String>() }
    val pagerState = rememberPagerState(
        initialPage = safeInitialPage,
        pageCount = { safeSlots.size }
    )
    val isLastPage = pagerState.currentPage == safeSlots.lastIndex
    val coroutineScope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val hapticFeedback = LocalHapticFeedback.current
    val playPopSound = rememberPopSoundPlayer()

    LaunchedEffect(pagerState.currentPage) {
        focusManager.clearFocus()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        HomeAdaptiveNavigationLayout(
            selectedItem = selectedNavItem,
            onItemSelected = { item ->
                when (item) {
                    HomeNavigationItem.Home -> onNavigateHome()
                    HomeNavigationItem.Repertoire -> onNavigateRepertoire()
                    else -> selectedNavItem = item
                }
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxWidth()
                        .padding(start = 32.dp, top = 24.dp, end = 32.dp, bottom = 8.dp)
                ) {
                    RepertoireBackTopBar(
                        title = "Publicar esquema",
                        onBackClick = onBackClick
                    )
                    if (safeSlots.size > 1) {
                        SlotPagerIndicatorRow(
                            currentIndex = pagerState.currentPage,
                            totalCount = safeSlots.size,
                            selectionBurstKey = selectionBurstKey,
                            onPreviousClick = {
                                if (pagerState.currentPage > 0) {
                                    coroutineScope.launch {
                                        pagerState.animateScrollToPage(pagerState.currentPage - 1)
                                    }
                                }
                            },
                            onNextClick = {
                                if (pagerState.currentPage < safeSlots.lastIndex) {
                                    coroutineScope.launch {
                                        pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                    }
                                }
                            },
                            modifier = Modifier.padding(top = 12.dp)
                        )
                    }
                }

                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    beyondViewportPageCount = 1
                ) { pageIndex ->
                    val slot = safeSlots[pageIndex]
                    val query = searchQueriesBySlot[slot.id].orEmpty()

                    val filteredSongs = remember(query, slot.momentTitle) {
                        if (query.isBlank()) {
                            val matchingCategory = SchemaMockData.catalogSongs.filter {
                                it.momentCategory.equals(slot.momentTitle, ignoreCase = true)
                            }
                            if (matchingCategory.isNotEmpty()) {
                                matchingCategory
                            } else {
                                SchemaMockData.catalogSongs.take(5)
                            }
                        } else {
                            SchemaMockData.catalogSongs.filter { song ->
                                song.title.contains(query, ignoreCase = true) ||
                                    song.momentCategory.contains(query, ignoreCase = true)
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(start = 32.dp, top = 8.dp, end = 32.dp, bottom = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Column(
                            modifier = Modifier
                                .widthIn(max = 600.dp)
                                .fillMaxWidth()
                        ) {
                            RepertoireSectionHeader(
                                title = "Busca un canto de ${slot.momentTitle.lowercase()}",
                                subtitle = "Desliza a los lados para cambiar de momento"
                            )
                            ChooseSongSearchField(
                                query = query,
                                onQueryChange = { searchQueriesBySlot[slot.id] = it },
                                onVoiceSearchClick = {},
                                modifier = Modifier.padding(top = 18.dp)
                            )
                            SongSearchResultsSection(
                                songs = filteredSongs,
                                selectedSongTitle = slot.songTitle,
                                onSelectSongClick = { song ->
                                    onSongSelectedForSlot(slot.id, song.title)
                                    selectionBurstKey++
                                    playPopSound()
                                    hapticFeedback.performHapticFeedback(
                                        HapticFeedbackType.TextHandleMove
                                    )
                                },
                                onPreviewSongClick = { song ->
                                    onPreviewSongClick(song.presentationIndex)
                                },
                                modifier = Modifier.padding(top = 24.dp)
                            )
                        }
                    }
                }

                AnimatedVisibility(
                    visible = isLastPage,
                    enter = expandVertically(tween(240)) + fadeIn(tween(220)),
                    exit = shrinkVertically(tween(200)) + fadeOut(tween(150))
                ) {
                    Box(
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxWidth()
                            .padding(start = 32.dp, end = 32.dp, top = 8.dp, bottom = 16.dp)
                    ) {
                        PublishSchemaButton(
                            onClick = {
                                focusManager.clearFocus()
                                isPublishing = true
                            }
                        )
                    }
                }
            }
        }

        if (isPublishing) {
            MusicalPublishingOverlay(
                onPublishFinished = {
                    isPublishing = false
                    onPublishComplete()
                }
            )
        }
    }
}

@Preview(name = "Elegir canto con pager", showBackground = true, widthDp = 428, heightDp = 926)
@Composable
private fun ChooseSongScreenPreview() {
    RepertoireTheme {
        ChooseSongScreen(
            slots = SchemaMockData.templates.first().slots,
            initialSlotIndex = 0,
            onBackClick = {},
            onSongSelectedForSlot = { _, _ -> },
            onPreviewSongClick = {},
            onPublishComplete = {},
            onNavigateHome = {}
        )
    }
}
