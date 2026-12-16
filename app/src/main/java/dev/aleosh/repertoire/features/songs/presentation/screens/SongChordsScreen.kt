package dev.aleosh.repertoire.features.songs.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.aleosh.repertoire.core.theme.RepertoireTheme
import dev.aleosh.repertoire.core.ui.components.ChordLineParser
import dev.aleosh.repertoire.core.ui.components.RepertoireBackTopBar
import dev.aleosh.repertoire.core.ui.components.RepertoireSaveIconButton
import dev.aleosh.repertoire.core.ui.components.RepertoireSectionHeader
import dev.aleosh.repertoire.features.home.presentation.components.HomeAdaptiveNavigationLayout
import dev.aleosh.repertoire.features.home.presentation.components.HomeNavigationItem
import dev.aleosh.repertoire.features.songs.presentation.components.ChordEditorSection
import dev.aleosh.repertoire.features.songs.presentation.components.ChordLivePreviewSection
import dev.aleosh.repertoire.features.songs.presentation.components.ChordSyntaxGuideSection
import dev.aleosh.repertoire.features.songs.presentation.model.SongDraftState
import dev.aleosh.repertoire.features.songs.presentation.model.SongMockData
import kotlinx.coroutines.launch

@Composable
fun SongChordsScreen(
    draft: SongDraftState,
    onDraftChange: (SongDraftState) -> Unit,
    onBackClick: () -> Unit,
    onSaveSongClick: () -> Unit,
    onNavigateHome: () -> Unit
) {
    val sections = draft.sections.ifEmpty { SongMockData.defaultDraftSections }
    var selectedNavItem by rememberSaveable { mutableStateOf(HomeNavigationItem.Home) }
    var currentSectionIndex by rememberSaveable { mutableIntStateOf(0) }
    var isGuideExpanded by rememberSaveable { mutableStateOf(true) }

    val safeIndex = currentSectionIndex.coerceIn(0, sections.lastIndex)
    val currentSection = sections[safeIndex]
    val isSyntaxValid = remember(currentSection.chordedLyrics) {
        ChordLineParser.isValidSyntax(currentSection.chordedLyrics)
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    HomeAdaptiveNavigationLayout(
        selectedItem = selectedNavItem,
        onItemSelected = { item ->
            selectedNavItem = item
            if (item == HomeNavigationItem.Home) {
                onNavigateHome()
            }
        }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 32.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxWidth()
                ) {
                    RepertoireBackTopBar(
                        title = "Añadir canto nuevo",
                        onBackClick = onBackClick,
                        trailingAction = {
                            RepertoireSaveIconButton(
                                onClick = {
                                    onSaveSongClick()
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar(
                                            "Canto \"${draft.title}\" guardado"
                                        )
                                    }
                                }
                            )
                        }
                    )
                    RepertoireSectionHeader(
                        title = "Ingresa los acordes del canto",
                        subtitle = "Para ingresar acordes, debes ingresarlos con la sintaxis [acorde]. Por ejemplo [Dm].",
                        modifier = Modifier.padding(top = 18.dp)
                    )
                    ChordSyntaxGuideSection(
                        isExpanded = isGuideExpanded,
                        onToggleExpanded = { isGuideExpanded = !isGuideExpanded },
                        modifier = Modifier.padding(top = 16.dp)
                    )
                    ChordEditorSection(
                        chordedText = currentSection.chordedLyrics,
                        onChordedTextChange = { updatedText ->
                            val updatedSections = sections.mapIndexed { idx, section ->
                                if (idx == safeIndex) {
                                    section.copy(chordedLyrics = updatedText)
                                } else {
                                    section
                                }
                            }
                            onDraftChange(draft.copy(sections = updatedSections))
                        },
                        isSyntaxValid = isSyntaxValid,
                        nextButtonLabel = if (safeIndex < sections.lastIndex) {
                            "Siguiente"
                        } else {
                            "Finalizar"
                        },
                        onNextSectionClick = {
                            if (safeIndex < sections.lastIndex) {
                                currentSectionIndex = safeIndex + 1
                            } else {
                                onSaveSongClick()
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar(
                                        "Acordes guardados para \"${draft.title}\""
                                    )
                                }
                            }
                        },
                        modifier = Modifier.padding(top = 20.dp)
                    )
                    ChordLivePreviewSection(
                        rawText = currentSection.chordedLyrics,
                        isChorus = currentSection.isChorus,
                        modifier = Modifier.padding(top = 24.dp, bottom = 8.dp)
                    )
                }
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
            )
        }
    }
}

@Preview(name = "Acordes del canto", showBackground = true, widthDp = 428, heightDp = 1020)
@Composable
private fun SongChordsScreenPreview() {
    RepertoireTheme {
        SongChordsScreen(
            draft = SongDraftState(),
            onDraftChange = {},
            onBackClick = {},
            onSaveSongClick = {},
            onNavigateHome = {}
        )
    }
}
