package dev.aleosh.repertoire.features.schemas.presentation.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.aleosh.repertoire.core.theme.RepertoireBackgroundBox
import dev.aleosh.repertoire.core.theme.RepertoireTheme
import dev.aleosh.repertoire.core.ui.components.RepertoireBackTopBar
import dev.aleosh.repertoire.core.ui.components.RepertoireFlatSearchBar
import dev.aleosh.repertoire.core.ui.components.RepertoirePrimaryButton
import dev.aleosh.repertoire.core.ui.components.rememberPopSoundPlayer
import dev.aleosh.repertoire.features.schemas.presentation.components.MusicalPublishingOverlay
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
    onPublishComplete: () -> Unit
) {
    val colors = RepertoireTheme.colors
    val dimens = RepertoireTheme.dimens
    val safeSlots = slots.ifEmpty { SchemaMockData.templates.first().slots }
    val safeInitialPage = initialSlotIndex.coerceIn(0, safeSlots.lastIndex)
    val isCompactPhone = LocalConfiguration.current.screenWidthDp < 600
    val footerPadding = if (isCompactPhone) 16.dp else dimens.screenHorizontal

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

    RepertoireBackgroundBox(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = dimens.contentMaxWidth)
                    .fillMaxWidth()
                    .padding(horizontal = dimens.screenHorizontal, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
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
                        }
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
                val pageIsLast = pageIndex == safeSlots.lastIndex

                val filteredSongs = remember(query, slot.momentTitle) {
                    if (query.isBlank()) {
                        val matchingCategory = SchemaMockData.catalogSongs.filter {
                            it.momentCategory.equals(slot.momentTitle, ignoreCase = true)
                        }
                        if (matchingCategory.isNotEmpty()) {
                            matchingCategory + SchemaMockData.catalogSongs
                                .filterNot { it in matchingCategory }
                                .take(5)
                        } else {
                            SchemaMockData.catalogSongs.take(8)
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
                        .padding(horizontal = dimens.screenHorizontal, vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = dimens.contentMaxWidth)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Canto de ${slot.momentTitle.lowercase()}",
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                color = colors.textPrimary
                            )
                            Text(
                                text = if (pageIsLast) {
                                    "Último momento · Listo para publicar"
                                } else {
                                    "Desliza a los lados para cambiar de momento"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textMuted
                            )
                        }

                        RepertoireFlatSearchBar(
                            query = query,
                            onQueryChange = { searchQueriesBySlot[slot.id] = it },
                            placeholder = "Busca un canto",
                            onVoiceSearchClick = {}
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
                            }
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
                        .widthIn(max = dimens.contentMaxWidth)
                        .fillMaxWidth()
                        .padding(horizontal = footerPadding, vertical = 12.dp)
                ) {
                    RepertoirePrimaryButton(
                        text = "Publicar",
                        trailingIcon = Icons.AutoMirrored.Rounded.ArrowForward,
                        onClick = {
                            focusManager.clearFocus()
                            isPublishing = true
                        }
                    )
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

@Preview(name = "ELEGIR CANTO 01 - Paso 1", showBackground = true, widthDp = 430, heightDp = 932)
@Composable
private fun ChooseSongScreenStep1Preview() {
    RepertoireTheme {
        ChooseSongScreen(
            slots = SchemaMockData.templates.first().slots,
            initialSlotIndex = 0,
            onBackClick = {},
            onSongSelectedForSlot = { _, _ -> },
            onPreviewSongClick = {},
            onPublishComplete = {}
        )
    }
}

@Preview(name = "ELEGIR CANTO 01 - Final", showBackground = true, widthDp = 430, heightDp = 932)
@Composable
private fun ChooseSongScreenFinalPreview() {
    RepertoireTheme {
        val slots = SchemaMockData.templates.first().slots
        ChooseSongScreen(
            slots = slots,
            initialSlotIndex = slots.lastIndex,
            onBackClick = {},
            onSongSelectedForSlot = { _, _ -> },
            onPreviewSongClick = {},
            onPublishComplete = {}
        )
    }
}
