package dev.aleosh.repertoire.features.songs.presentation.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.aleosh.repertoire.core.theme.RepertoireTheme
import dev.aleosh.repertoire.core.ui.components.ChordLineParser
import dev.aleosh.repertoire.core.ui.components.RepertoireSectionHeader
import dev.aleosh.repertoire.features.songs.presentation.components.AddSongWizardScaffold
import dev.aleosh.repertoire.features.songs.presentation.components.ChordLivePreviewCard
import dev.aleosh.repertoire.features.songs.presentation.components.ChordSyntaxHelpToggle
import dev.aleosh.repertoire.features.songs.presentation.components.ChordTextFieldEditor
import dev.aleosh.repertoire.features.songs.presentation.components.QuickChordToolbar
import dev.aleosh.repertoire.features.songs.presentation.components.SectionNavigationControls
import dev.aleosh.repertoire.features.songs.presentation.components.SectionSelectorChipsRow
import dev.aleosh.repertoire.features.songs.presentation.model.AutoSaveStatus
import dev.aleosh.repertoire.features.songs.presentation.model.SongDraftHelpers
import dev.aleosh.repertoire.features.songs.presentation.model.SongDraftState
import dev.aleosh.repertoire.features.songs.presentation.model.SongMockData

@Composable
fun SongChordsScreen(
    draft: SongDraftState,
    autoSaveStatus: AutoSaveStatus,
    onDraftChange: (SongDraftState) -> Unit,
    onManualSaveClick: () -> Unit,
    onBackClick: () -> Unit,
    onFinishSongClick: () -> Unit,
    onStepSelected: (Int) -> Unit = {}
) {
    val sections = draft.sections.ifEmpty { SongMockData.defaultDraftSections }
    var currentSectionIndex by rememberSaveable { mutableIntStateOf(0) }
    var isHelpExpanded by rememberSaveable { mutableStateOf(false) }

    val safeIndex = currentSectionIndex.coerceIn(0, sections.lastIndex)
    val currentSection = sections[safeIndex]

    var textFieldValue by remember(currentSection.id) {
        mutableStateOf(
            TextFieldValue(
                text = currentSection.chordedLyrics,
                selection = TextRange(currentSection.chordedLyrics.length)
            )
        )
    }

    val syntaxErrorRanges = remember(textFieldValue.text) {
        ChordLineParser.findSyntaxErrorRanges(textFieldValue.text)
    }
    val isSyntaxValid = syntaxErrorRanges.isEmpty()
    val suggestedChords = remember(draft.musicalKey) {
        SongMockData.suggestedChordsForKey(draft.musicalKey)
    }
    val sectionBadge = remember(sections, safeIndex) {
        var chorusCount = 0
        var verseCount = 0
        var result = "Sección"
        sections.forEachIndexed { idx, sec ->
            val label = if (sec.isChorus) {
                chorusCount++
                if (chorusCount == 1) "CORO" else "CORO $chorusCount"
            } else {
                verseCount++
                "ESTROFA $verseCount"
            }
            if (idx == safeIndex) result = label
        }
        result
    }

    fun updateCurrentSectionText(newValue: TextFieldValue) {
        textFieldValue = newValue
        if (newValue.text != currentSection.chordedLyrics) {
            val updatedSections = sections.mapIndexed { idx, section ->
                if (idx == safeIndex) section.copy(chordedLyrics = newValue.text) else section
            }
            onDraftChange(draft.copy(sections = updatedSections))
        }
    }

    fun transposeSong(semitones: Int) {
        val syncedSections = sections.mapIndexed { idx, section ->
            if (idx == safeIndex) section.copy(chordedLyrics = textFieldValue.text) else section
        }
        val transposedDraft = SongDraftHelpers.transposeDraft(
            draft = draft.copy(sections = syncedSections),
            semitones = semitones
        )
        val transposedText = transposedDraft.sections[safeIndex].chordedLyrics
        val clampedStart = textFieldValue.selection.start.coerceIn(0, transposedText.length)
        val clampedEnd = textFieldValue.selection.end.coerceIn(0, transposedText.length)
        textFieldValue = textFieldValue.copy(
            text = transposedText,
            selection = TextRange(clampedStart, clampedEnd)
        )
        onDraftChange(transposedDraft)
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    fun validateBeforeSave(onValid: () -> Unit) {
        val invalidIndex = sections.indexOfFirst { !ChordLineParser.isValidSyntax(it.chordedLyrics) }
        if (invalidIndex != -1 || !isSyntaxValid) {
            if (invalidIndex != -1) {
                currentSectionIndex = invalidIndex
            }
            coroutineScope.launch {
                snackbarHostState.showSnackbar(
                    "No se puede guardar: corrige la sintaxis de acordes en esta sección"
                )
            }
        } else {
            onValid()
        }
    }

    AddSongWizardScaffold(
        currentStep = 3,
        autoSaveStatus = autoSaveStatus,
        primaryActionText = "Finalizar canto",
        showPrimaryArrow = false,
        showPrimaryCheck = true,
        onBackClick = onBackClick,
        onManualSaveClick = { validateBeforeSave(onManualSaveClick) },
        onPrimaryActionClick = { validateBeforeSave(onFinishSongClick) },
        onStepSelected = onStepSelected,
        snackbarHostState = snackbarHostState
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
            ) {
                RepertoireSectionHeader(
                    title = "Acordes del canto",
                    subtitle = "Toca en la letra y elige un acorde en la barra rápida"
                )
                SectionSelectorChipsRow(
                    sections = sections,
                    selectedIndex = safeIndex,
                    onSectionSelected = { currentSectionIndex = it },
                    modifier = Modifier.padding(top = 14.dp)
                )
                ChordSyntaxHelpToggle(
                    isExpanded = isHelpExpanded,
                    onToggle = { isHelpExpanded = !isHelpExpanded },
                    modifier = Modifier.padding(top = 8.dp)
                )
                ChordLivePreviewCard(
                    rawText = textFieldValue.text,
                    sectionBadge = sectionBadge,
                    isChorus = currentSection.isChorus,
                    isSyntaxValid = isSyntaxValid,
                    modifier = Modifier.padding(top = 8.dp)
                )
                QuickChordToolbar(
                    suggestedChords = suggestedChords,
                    musicalKey = draft.musicalKey,
                    onInsertBracketsClick = {
                        updateCurrentSectionText(
                            SongDraftHelpers.insertChordAtSelection(textFieldValue, chord = null)
                        )
                    },
                    onInsertChordClick = { chord ->
                        updateCurrentSectionText(
                            SongDraftHelpers.insertChordAtSelection(textFieldValue, chord = chord)
                        )
                    },
                    onTransposeDownClick = { transposeSong(-1) },
                    onTransposeUpClick = { transposeSong(1) },
                    modifier = Modifier.padding(top = 12.dp)
                )
                ChordTextFieldEditor(
                    value = textFieldValue,
                    onValueChange = { updateCurrentSectionText(it) },
                    errorRanges = syntaxErrorRanges,
                    modifier = Modifier.padding(top = 10.dp)
                )
                SectionNavigationControls(
                    currentIndex = safeIndex,
                    totalSections = sections.size,
                    onPreviousClick = {
                        if (safeIndex > 0) currentSectionIndex = safeIndex - 1
                    },
                    onNextClick = {
                        if (safeIndex < sections.lastIndex) currentSectionIndex = safeIndex + 1
                    },
                    modifier = Modifier.padding(top = 6.dp, bottom = 12.dp)
                )
            }
        }
    }
}

@Preview(name = "Acordes del canto - Paso 3", showBackground = true, widthDp = 412, heightDp = 920)
@Composable
private fun SongChordsScreenPreview() {
    RepertoireTheme {
        SongChordsScreen(
            draft = SongDraftState(),
            autoSaveStatus = AutoSaveStatus.Idle,
            onDraftChange = {},
            onManualSaveClick = {},
            onBackClick = {},
            onFinishSongClick = {}
        )
    }
}
