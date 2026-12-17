package dev.aleosh.repertoire.features.songs.presentation.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.aleosh.repertoire.core.theme.RepertoireTheme
import dev.aleosh.repertoire.core.ui.components.RepertoireSectionHeader
import dev.aleosh.repertoire.features.songs.presentation.components.ActiveLyricEditorCard
import dev.aleosh.repertoire.features.songs.presentation.components.AddSongWizardScaffold
import dev.aleosh.repertoire.features.songs.presentation.components.NextLyricSlotPrompt
import dev.aleosh.repertoire.features.songs.presentation.components.PasteFullLyricsDialog
import dev.aleosh.repertoire.features.songs.presentation.components.PasteLyricsActionChip
import dev.aleosh.repertoire.features.songs.presentation.components.SavedLyricSectionCard
import dev.aleosh.repertoire.features.songs.presentation.model.AutoSaveStatus
import dev.aleosh.repertoire.features.songs.presentation.model.SongDraftHelpers
import dev.aleosh.repertoire.features.songs.presentation.model.SongDraftState
import dev.aleosh.repertoire.features.songs.presentation.model.SongMockData
import dev.aleosh.repertoire.features.songs.presentation.model.SongSection
import kotlinx.coroutines.launch

@Composable
fun SongLyricsScreen(
    draft: SongDraftState,
    autoSaveStatus: AutoSaveStatus,
    onDraftChange: (SongDraftState) -> Unit,
    onManualSaveClick: () -> Unit,
    onBackClick: () -> Unit,
    onGoToChordsClick: () -> Unit,
    onStepSelected: (Int) -> Unit = {}
) {
    var editorText by rememberSaveable { mutableStateOf("") }
    var isChorus by rememberSaveable { mutableStateOf(draft.sections.isEmpty()) }
    var editingSectionId by rememberSaveable { mutableStateOf<String?>(null) }
    var isEditorOpen by rememberSaveable { mutableStateOf(true) }
    var pendingFocusRequest by remember { mutableStateOf(false) }
    var showPasteDialog by rememberSaveable { mutableStateOf(false) }

    val focusRequester = remember { FocusRequester() }
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(isEditorOpen, pendingFocusRequest) {
        if (isEditorOpen && pendingFocusRequest) {
            focusRequester.requestFocus()
            pendingFocusRequest = false
        }
    }

    val showNextSlotPrompt = !isEditorOpen || (editingSectionId == null && editorText.isNotBlank())

    fun commitActiveEditor(keepOpenForNext: Boolean = false): SongDraftState {
        val trimmed = editorText.trim()
        if (trimmed.isEmpty()) return draft

        val updatedSections = if (editingSectionId != null) {
            draft.sections.map { existing ->
                if (existing.id == editingSectionId) {
                    val updatedChorded = if (existing.lyrics == trimmed) {
                        existing.chordedLyrics
                    } else {
                        trimmed
                    }
                    existing.copy(
                        isChorus = isChorus,
                        lyrics = trimmed,
                        chordedLyrics = updatedChorded
                    )
                } else {
                    existing
                }
            }
        } else {
            draft.sections + SongSection(
                id = "sec_${System.currentTimeMillis()}_${draft.sections.size + 1}",
                isChorus = isChorus,
                lyrics = trimmed,
                chordedLyrics = trimmed
            )
        }
        val updatedDraft = draft.copy(sections = updatedSections)
        onDraftChange(updatedDraft)
        editingSectionId = null
        editorText = ""
        isChorus = false
        isEditorOpen = keepOpenForNext
        return updatedDraft
    }

    if (showPasteDialog) {
        PasteFullLyricsDialog(
            onDismiss = { showPasteDialog = false },
            onConfirmPaste = { rawText ->
                val newSections = SongDraftHelpers.splitPastedLyrics(
                    rawText = rawText,
                    existingCount = draft.sections.size
                )
                if (newSections.isNotEmpty()) {
                    onDraftChange(draft.copy(sections = draft.sections + newSections))
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar(
                            "Se agregaron ${newSections.size} bloques de letra"
                        )
                    }
                }
            }
        )
    }

    AddSongWizardScaffold(
        currentStep = 2,
        autoSaveStatus = autoSaveStatus,
        primaryActionText = "Continuar a Acordes",
        primaryActionEnabled = draft.sections.isNotEmpty() || editorText.isNotBlank(),
        onBackClick = onBackClick,
        onManualSaveClick = onManualSaveClick,
        onPrimaryActionClick = {
            commitActiveEditor()
            onGoToChordsClick()
        },
        onStepSelected = { step ->
            commitActiveEditor()
            onStepSelected(step)
        },
        snackbarHostState = snackbarHostState
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    RepertoireSectionHeader(
                        title = "Letra del canto",
                        subtitle = "Organiza el coro y las estrofas en orden",
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    PasteLyricsActionChip(
                        onClick = { showPasteDialog = true }
                    )
                }

                if (draft.sections.isNotEmpty()) {
                    var verseCounter = 0
                    var chorusCounter = 0
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        draft.sections.forEachIndexed { index, section ->
                            val badge = if (section.isChorus) {
                                chorusCounter++
                                if (chorusCounter == 1) "CORO" else "CORO $chorusCounter"
                            } else {
                                verseCounter++
                                "ESTROFA $verseCounter"
                            }

                            key(section.id) {
                                SavedLyricSectionCard(
                                    section = section,
                                    badgeLabel = badge,
                                    canMoveUp = index > 0,
                                    canMoveDown = index < draft.sections.lastIndex,
                                    isBeingEdited = editingSectionId == section.id,
                                    onMoveUp = {
                                        val mutable = draft.sections.toMutableList()
                                        val item = mutable.removeAt(index)
                                        mutable.add(index - 1, item)
                                        onDraftChange(draft.copy(sections = mutable))
                                    },
                                    onMoveDown = {
                                        val mutable = draft.sections.toMutableList()
                                        val item = mutable.removeAt(index)
                                        mutable.add(index + 1, item)
                                        onDraftChange(draft.copy(sections = mutable))
                                    },
                                    onEditClick = {
                                        editingSectionId = section.id
                                        editorText = section.lyrics
                                        isChorus = section.isChorus
                                        isEditorOpen = true
                                        pendingFocusRequest = true
                                    },
                                    onDeleteClick = {
                                        val previousSections = draft.sections
                                        if (editingSectionId == section.id) {
                                            editingSectionId = null
                                            editorText = ""
                                        }
                                        onDraftChange(
                                            draft.copy(sections = draft.sections.filterNot { it.id == section.id })
                                        )
                                        coroutineScope.launch {
                                            val result = snackbarHostState.showSnackbar(
                                                message = "$badge eliminado",
                                                actionLabel = "Deshacer",
                                                duration = SnackbarDuration.Short
                                            )
                                            if (result == SnackbarResult.ActionPerformed) {
                                                onDraftChange(draft.copy(sections = previousSections))
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    }
                }

                AnimatedVisibility(
                    visible = isEditorOpen,
                    enter = expandVertically(tween(220)) + fadeIn(tween(180)),
                    exit = shrinkVertically(tween(200)) + fadeOut(tween(150))
                ) {
                    ActiveLyricEditorCard(
                        draftText = editorText,
                        onDraftTextChange = { editorText = it },
                        isChorus = isChorus,
                        onIsChorusChange = { isChorus = it },
                        isEditingExisting = editingSectionId != null,
                        focusRequester = focusRequester,
                        onSaveBlockClick = { commitActiveEditor(keepOpenForNext = false) },
                        onCancelEditClick = {
                            editingSectionId = null
                            editorText = ""
                            isChorus = false
                            isEditorOpen = false
                        },
                        modifier = Modifier.padding(top = 18.dp)
                    )
                }

                AnimatedVisibility(
                    visible = showNextSlotPrompt,
                    enter = expandVertically(tween(220)) + fadeIn(tween(180)),
                    exit = shrinkVertically(tween(200)) + fadeOut(tween(150))
                ) {
                    NextLyricSlotPrompt(
                        hasDraftText = isEditorOpen && editorText.isNotBlank(),
                        onClick = {
                            if (isEditorOpen && editorText.isNotBlank()) {
                                commitActiveEditor(keepOpenForNext = true)
                            } else {
                                editingSectionId = null
                                editorText = ""
                                isChorus = draft.sections.isEmpty()
                                isEditorOpen = true
                            }
                            pendingFocusRequest = true
                        },
                        modifier = Modifier.padding(top = 12.dp, bottom = 12.dp)
                    )
                }
            }
        }
    }
}

@Preview(name = "Letras del canto - Paso 2", showBackground = true, widthDp = 412, heightDp = 900)
@Composable
private fun SongLyricsScreenPreview() {
    RepertoireTheme {
        SongLyricsScreen(
            draft = SongDraftState(sections = SongMockData.defaultDraftSections.take(1)),
            autoSaveStatus = AutoSaveStatus.Saving,
            onDraftChange = {},
            onManualSaveClick = {},
            onBackClick = {},
            onGoToChordsClick = {}
        )
    }
}
