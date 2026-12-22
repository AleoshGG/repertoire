package dev.aleosh.repertoire.features.songs.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.aleosh.repertoire.core.theme.RepertoireBackgroundBox
import dev.aleosh.repertoire.core.theme.RepertoireTheme
import dev.aleosh.repertoire.core.ui.components.RepertoireBackTopBar
import dev.aleosh.repertoire.core.ui.components.RepertoirePrimaryButton
import dev.aleosh.repertoire.features.songs.presentation.components.ActiveSectionEditorBlock
import dev.aleosh.repertoire.features.songs.presentation.components.ChordKeyboardAccessoryBar
import dev.aleosh.repertoire.features.songs.presentation.components.EditorAutoSavePill
import dev.aleosh.repertoire.features.songs.presentation.components.FinishedSectionSubCard
import dev.aleosh.repertoire.features.songs.presentation.components.InlineChordEditDialog
import dev.aleosh.repertoire.features.songs.presentation.components.MusicalKeySelectorRow
import dev.aleosh.repertoire.features.songs.presentation.components.SectionKind
import dev.aleosh.repertoire.features.songs.presentation.components.SongEditorAudioAndTransposeRow
import dev.aleosh.repertoire.features.songs.presentation.components.SongEditorTitleRow
import dev.aleosh.repertoire.features.songs.presentation.components.SongEditorTwoStepBar
import dev.aleosh.repertoire.features.songs.presentation.model.AutoSaveStatus
import dev.aleosh.repertoire.features.songs.presentation.model.InlineChordAnchor
import dev.aleosh.repertoire.features.songs.presentation.model.SongDraftHelpers
import dev.aleosh.repertoire.features.songs.presentation.model.SongDraftState
import dev.aleosh.repertoire.features.songs.presentation.model.SongMockData
import dev.aleosh.repertoire.features.songs.presentation.model.SongSection
import dev.aleosh.repertoire.features.songs.presentation.model.WysiwygChordDocument
import kotlinx.coroutines.launch

/**
 * Unified Step 1 live WYSIWYG Song Editor matching `EDITAR CANTO 01`
 * (Vacío `48:1149`, Escribiendo `48:1248`, and Terminado `49:1213`):
 * - Single live canvas where chords float directly above their exact lyric positions as you type.
 * - Keyboard chord bar visible ONLY while the software keyboard (IME) is open.
 * - "Siguiente" CTA always anchored cleanly at the true bottom of the page.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SongLyricsScreen(
    draft: SongDraftState,
    autoSaveStatus: AutoSaveStatus,
    onDraftChange: (SongDraftState) -> Unit,
    onManualSaveClick: () -> Unit,
    onBackClick: () -> Unit,
    onNextStepClick: () -> Unit,
    onStepSelected: (Int) -> Unit = {}
) {
    val colors = RepertoireTheme.colors
    val shapes = RepertoireTheme.shapes
    val dimens = RepertoireTheme.dimens
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val isImeVisible = WindowInsets.isImeVisible
    val isCompactPhone = LocalConfiguration.current.screenWidthDp < 600
    val footerHorizontalPadding = if (isCompactPhone) 16.dp else dimens.screenHorizontal

    var hasAttachedAudio by rememberSaveable { mutableStateOf(false) }
    var isEditingSection by rememberSaveable(draft.sections.isEmpty()) {
        mutableStateOf(draft.sections.isEmpty())
    }
    var editingSectionId by rememberSaveable { mutableStateOf<String?>(null) }
    var activeSectionKind by rememberSaveable { mutableStateOf(SectionKind.Verse) }
    var activeDoc by remember { mutableStateOf(WysiwygChordDocument()) }
    var lyricsFieldValue by remember { mutableStateOf(TextFieldValue("")) }
    var isLyricsFieldFocused by remember { mutableStateOf(false) }
    var highlightedAnchorId by remember { mutableStateOf<String?>(null) }
    var lastInsertedChord by remember { mutableStateOf<String?>(null) }
    var showCustomChordDialog by remember { mutableStateOf(false) }
    var editingAnchor by remember { mutableStateOf<InlineChordAnchor?>(null) }

    val suggestedChords = remember(draft.musicalKey) {
        SongMockData.suggestedChordsForKey(draft.musicalKey.ifBlank { "G" })
    }

    fun commitActiveSection(): SongDraftState {
        val rawChorded = activeDoc.toChordedLyrics().trimEnd()
        val plainLyrics = activeDoc.lyrics.trimEnd()
        if (rawChorded.isBlank()) return draft
        val isChorus = activeSectionKind == SectionKind.Chorus
        val updatedSections = if (editingSectionId != null) {
            draft.sections.map { section ->
                if (section.id == editingSectionId) {
                    section.copy(
                        isChorus = isChorus,
                        lyrics = plainLyrics,
                        chordedLyrics = rawChorded
                    )
                } else {
                    section
                }
            }
        } else {
            val newSection = SongSection(
                id = "sec_${System.currentTimeMillis()}_${draft.sections.size}",
                isChorus = isChorus,
                lyrics = plainLyrics,
                chordedLyrics = rawChorded
            )
            draft.sections + newSection
        }
        val updatedDraft = draft.copy(sections = updatedSections)
        onDraftChange(updatedDraft)
        return updatedDraft
    }

    fun startNewSection() {
        commitActiveSection()
        editingSectionId = null
        activeSectionKind = if (draft.sections.none { it.isChorus }) SectionKind.Chorus else SectionKind.Verse
        activeDoc = WysiwygChordDocument()
        lyricsFieldValue = TextFieldValue("")
        highlightedAnchorId = null
        lastInsertedChord = null
        isEditingSection = true
    }

    fun openSectionForEdit(section: SongSection) {
        val parsed = WysiwygChordDocument.fromChordedLyrics(section.chordedLyrics)
        editingSectionId = section.id
        activeSectionKind = if (section.isChorus) SectionKind.Chorus else SectionKind.Verse
        activeDoc = parsed
        lyricsFieldValue = TextFieldValue(
            text = parsed.lyrics,
            selection = TextRange(parsed.lyrics.length)
        )
        highlightedAnchorId = null
        isEditingSection = true
    }

    fun insertChordAtCursor(chord: String) {
        val cursorPos = minOf(lyricsFieldValue.selection.start, lyricsFieldValue.selection.end)
            .coerceIn(0, activeDoc.lyrics.length)
        val anchorId = "ch_${System.nanoTime()}"
        activeDoc = activeDoc.upsertChordAt(cursorIndex = cursorPos, chord = chord, anchorId = anchorId)
        highlightedAnchorId = anchorId
        lastInsertedChord = chord
    }

    fun validateAndContinue() {
        val latest = if (isEditingSection && (activeDoc.lyrics.isNotBlank() || activeDoc.anchors.isNotEmpty())) {
            commitActiveSection()
        } else {
            draft
        }
        if (!latest.hasValidChordsSyntax()) {
            coroutineScope.launch {
                snackbarHostState.showSnackbar("Corrige la sintaxis de acordes antes de continuar")
            }
            return
        }
        onNextStepClick()
    }

    if (showCustomChordDialog) {
        InlineChordEditDialog(
            initialChord = "",
            isExisting = false,
            onDismiss = { showCustomChordDialog = false },
            onConfirm = { newChord ->
                showCustomChordDialog = false
                insertChordAtCursor(newChord)
            }
        )
    }

    editingAnchor?.let { target ->
        InlineChordEditDialog(
            initialChord = target.chord,
            isExisting = true,
            onDismiss = { editingAnchor = null },
            onConfirm = { updatedChord ->
                editingAnchor = null
                activeDoc = activeDoc.updateAnchorChord(target.id, updatedChord)
                highlightedAnchorId = target.id
                lastInsertedChord = updatedChord
            },
            onDelete = {
                editingAnchor = null
                activeDoc = activeDoc.removeAnchor(target.id)
                if (highlightedAnchorId == target.id) highlightedAnchorId = null
            }
        )
    }

    RepertoireBackgroundBox(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        // Main scrollable content + fixed bottom footer ("Siguiente" stays at true page bottom)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = dimens.contentMaxWidth)
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = dimens.screenHorizontal, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                RepertoireBackTopBar(
                    title = "Editar",
                    onBackClick = onBackClick,
                    trailingAction = {
                        EditorAutoSavePill(
                            status = autoSaveStatus,
                            onClick = onManualSaveClick
                        )
                    }
                )

                SongEditorTwoStepBar(
                    currentStep = 1,
                    onStepSelected = { step ->
                        if (step == 2) validateAndContinue() else onStepSelected(step)
                    }
                )

                MusicalKeySelectorRow(
                    selectedKey = draft.musicalKey,
                    onKeySelected = { newKey ->
                        onDraftChange(draft.copy(musicalKey = newKey))
                    }
                )

                SongEditorAudioAndTransposeRow(
                    hasAttachedAudio = hasAttachedAudio,
                    musicalKey = draft.musicalKey,
                    onToggleAttachAudio = {
                        hasAttachedAudio = !hasAttachedAudio
                        coroutineScope.launch {
                            val msg = if (hasAttachedAudio) {
                                "Audio de referencia adjuntado"
                            } else {
                                "Audio de referencia retirado"
                            }
                            snackbarHostState.showSnackbar(msg)
                        }
                    },
                    onTransposeDown = {
                        val transposed = SongDraftHelpers.transposeDraft(draft, -1)
                        onDraftChange(transposed)
                        if (isEditingSection) {
                            activeDoc = activeDoc.transpose(-1)
                        }
                    },
                    onTransposeUp = {
                        val transposed = SongDraftHelpers.transposeDraft(draft, +1)
                        onDraftChange(transposed)
                        if (isEditingSection) {
                            activeDoc = activeDoc.transpose(+1)
                        }
                    }
                )

                // Main unified editor card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shapes.card)
                        .background(colors.cardSurface)
                        .border(dimens.borderThin, colors.borderSubtle, shapes.card)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    SongEditorTitleRow(
                        title = draft.title,
                        onTitleChange = { onDraftChange(draft.copy(title = it)) }
                    )

                    HorizontalDivider(thickness = dimens.dividerThickness, color = colors.divider)

                    if (isEditingSection) {
                        ActiveSectionEditorBlock(
                            sectionKind = activeSectionKind,
                            document = activeDoc,
                            lyricsFieldValue = lyricsFieldValue,
                            highlightedAnchorId = highlightedAnchorId,
                            canCancel = draft.sections.isNotEmpty(),
                            onKindChange = { activeSectionKind = it },
                            onLyricsFieldValueChange = { updatedField ->
                                if (updatedField.text != activeDoc.lyrics) {
                                    activeDoc = activeDoc.applyLyricsEdit(updatedField.text)
                                }
                                lyricsFieldValue = updatedField
                            },
                            onLyricsFocusChanged = { isLyricsFieldFocused = it },
                            onAnchorClick = { anchor -> editingAnchor = anchor },
                            onCommitAndNewSection = { startNewSection() },
                            onDoneEditing = {
                                commitActiveSection()
                                editingSectionId = null
                                highlightedAnchorId = null
                                isEditingSection = false
                            },
                            onCancelEditing = {
                                editingSectionId = null
                                activeDoc = WysiwygChordDocument()
                                lyricsFieldValue = TextFieldValue("")
                                highlightedAnchorId = null
                                isEditingSection = false
                            }
                        )
                    } else {
                        var verseCounter = 0
                        var chorusCounter = 0
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            draft.sections.forEach { section ->
                                val badge = if (section.isChorus) {
                                    chorusCounter++
                                    if (chorusCounter == 1) "CORO" else "CORO $chorusCounter"
                                } else {
                                    verseCounter++
                                    "ESTROFA $verseCounter"
                                }
                                FinishedSectionSubCard(
                                    section = section,
                                    badgeLabel = badge,
                                    onEditClick = { openSectionForEdit(section) }
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(colors.inputSurface)
                                    .border(1.dp, colors.borderStrong, RoundedCornerShape(12.dp))
                                    .clickable { startNewSection() }
                                    .padding(vertical = 12.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Agregar sección",
                                    modifier = Modifier.padding(start = 6.dp),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = colors.textPrimary
                                )
                            }
                        }
                    }
                }

                // Keep typing area scrollable above keyboard + chord bar when IME is open
                if (isImeVisible) {
                    Spacer(modifier = Modifier.height(60.dp))
                    Spacer(modifier = Modifier.windowInsetsBottomHeight(WindowInsets.ime))
                }
            }

            // Fixed bottom CTA ("Siguiente" always anchored to bottom of screen)
            Box(
                modifier = Modifier
                    .widthIn(max = dimens.contentMaxWidth)
                    .fillMaxWidth()
                    .padding(horizontal = footerHorizontalPadding, vertical = 12.dp)
            ) {
                RepertoirePrimaryButton(
                    text = "Siguiente",
                    onClick = { validateAndContinue() }
                )
            }
        }

        // Chord bar docked directly above the active IME keyboard ONLY when editing lyrics (not title)
        if (isImeVisible && isEditingSection && isLyricsFieldFocused) {
            ChordKeyboardAccessoryBar(
                chords = suggestedChords,
                lastInsertedChord = lastInsertedChord,
                onInsertCustomChordClick = { showCustomChordDialog = true },
                onInsertChord = { chord -> insertChordAtCursor(chord) },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .imePadding()
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 80.dp, start = 16.dp, end = 16.dp)
        )
    }
}

@Preview(name = "EDITAR CANTO 01 - Vacío", showBackground = true, widthDp = 430, heightDp = 932)
@Composable
private fun SongLyricsEmptyPreview() {
    RepertoireTheme {
        SongLyricsScreen(
            draft = SongDraftState(title = "", sections = emptyList()),
            autoSaveStatus = AutoSaveStatus.Idle,
            onDraftChange = {},
            onManualSaveClick = {},
            onBackClick = {},
            onNextStepClick = {}
        )
    }
}

@Preview(name = "EDITAR CANTO 01 - Terminado", showBackground = true, widthDp = 430, heightDp = 932)
@Composable
private fun SongLyricsFinishedPreview() {
    RepertoireTheme {
        SongLyricsScreen(
            draft = SongDraftState(),
            autoSaveStatus = AutoSaveStatus.Saved,
            onDraftChange = {},
            onManualSaveClick = {},
            onBackClick = {},
            onNextStepClick = {}
        )
    }
}
