package dev.aleosh.repertoire.features.songs.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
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
import dev.aleosh.repertoire.core.ui.components.RepertoireBackTopBar
import dev.aleosh.repertoire.core.ui.components.RepertoirePrimaryButton
import dev.aleosh.repertoire.core.ui.components.RepertoireSaveIconButton
import dev.aleosh.repertoire.core.ui.components.RepertoireSectionHeader
import dev.aleosh.repertoire.features.home.presentation.components.HomeAdaptiveNavigationLayout
import dev.aleosh.repertoire.features.home.presentation.components.HomeNavigationItem
import dev.aleosh.repertoire.features.songs.presentation.components.LyricEditorBlock
import dev.aleosh.repertoire.features.songs.presentation.components.SavedLyricSectionItem
import dev.aleosh.repertoire.features.songs.presentation.model.SongDraftState
import dev.aleosh.repertoire.features.songs.presentation.model.SongMockData
import dev.aleosh.repertoire.features.songs.presentation.model.SongSection
import kotlinx.coroutines.launch

@Composable
fun SongLyricsScreen(
    draft: SongDraftState,
    onDraftChange: (SongDraftState) -> Unit,
    onBackClick: () -> Unit,
    onGoToChordsClick: () -> Unit,
    onSaveSongClick: () -> Unit,
    onNavigateHome: () -> Unit
) {
    var selectedNavItem by rememberSaveable { mutableStateOf(HomeNavigationItem.Home) }
    var editorText by rememberSaveable { mutableStateOf(SongMockData.initialLyricsEditorDraft) }
    var isVerse by rememberSaveable { mutableStateOf(true) }
    var editingSectionId by rememberSaveable { mutableStateOf<String?>(null) }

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
                                            "Borrador de \"${draft.title}\" guardado"
                                        )
                                    }
                                }
                            )
                        }
                    )
                    RepertoireSectionHeader(
                        title = "Ingresa la letra del canto.",
                        subtitle = "Ingresa la estrofa o estribillo (coro)",
                        modifier = Modifier.padding(top = 18.dp)
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        draft.sections.forEach { section ->
                            key(section.id) {
                                SavedLyricSectionItem(
                                    section = section,
                                    onEditClick = {
                                        editingSectionId = section.id
                                        editorText = section.lyrics
                                        isVerse = !section.isChorus
                                    }
                                )
                            }
                        }
                    }

                    LyricEditorBlock(
                        draftText = editorText,
                        onDraftTextChange = { editorText = it },
                        isVerse = isVerse,
                        onIsVerseChange = { isVerse = it },
                        isEditingExisting = editingSectionId != null,
                        onSaveSectionClick = {
                            val trimmed = editorText.trim()
                            if (trimmed.isNotEmpty()) {
                                val updatedSections = if (editingSectionId != null) {
                                    draft.sections.map { existing ->
                                        if (existing.id == editingSectionId) {
                                            existing.copy(
                                                isChorus = !isVerse,
                                                lyrics = trimmed,
                                                chordedLyrics = trimmed
                                            )
                                        } else {
                                            existing
                                        }
                                    }
                                } else {
                                    draft.sections + SongSection(
                                        id = "sec_${draft.sections.size + 1}",
                                        isChorus = !isVerse,
                                        lyrics = trimmed,
                                        chordedLyrics = trimmed
                                    )
                                }
                                onDraftChange(draft.copy(sections = updatedSections))
                                editingSectionId = null
                                editorText = ""
                            }
                        },
                        onStartNewSectionClick = {
                            editingSectionId = null
                            editorText = ""
                            isVerse = true
                        },
                        modifier = Modifier.padding(top = 8.dp)
                    )

                    Spacer(modifier = Modifier.height(48.dp))

                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        RepertoirePrimaryButton(
                            text = "Acordes",
                            showArrow = true,
                            onClick = onGoToChordsClick,
                            modifier = Modifier.width(172.dp)
                        )
                    }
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

@Preview(name = "Letras del canto", showBackground = true, widthDp = 428, heightDp = 926)
@Composable
private fun SongLyricsScreenPreview() {
    RepertoireTheme {
        SongLyricsScreen(
            draft = SongDraftState(sections = SongMockData.defaultDraftSections.take(1)),
            onDraftChange = {},
            onBackClick = {},
            onGoToChordsClick = {},
            onSaveSongClick = {},
            onNavigateHome = {}
        )
    }
}
