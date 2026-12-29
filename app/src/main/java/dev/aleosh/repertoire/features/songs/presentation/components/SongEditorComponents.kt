package dev.aleosh.repertoire.features.songs.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.aleosh.repertoire.core.theme.FiraCodeFontFamily
import dev.aleosh.repertoire.core.theme.RepertoireTheme
import dev.aleosh.repertoire.core.ui.components.ChordLineParser
import dev.aleosh.repertoire.core.ui.components.ChordLyricLine
import dev.aleosh.repertoire.core.ui.components.RepertoireGlassPillButton
import dev.aleosh.repertoire.core.ui.components.RepertoireGlassSegmentedTabs
import dev.aleosh.repertoire.core.ui.components.RepertoireGlassVariant
import dev.aleosh.repertoire.core.ui.components.RepertoireOutlinedTextField
import dev.aleosh.repertoire.core.ui.components.RepertoireTransposeControl
import dev.aleosh.repertoire.core.ui.components.clearFocusOnKeyboardDismiss
import dev.aleosh.repertoire.features.songs.presentation.model.AutoSaveStatus
import dev.aleosh.repertoire.features.songs.presentation.model.InlineChordAnchor
import dev.aleosh.repertoire.features.songs.presentation.model.SongSection
import dev.aleosh.repertoire.features.songs.presentation.model.WysiwygChordDocument
import kotlin.math.roundToInt

/**
 * Header status pill matching `EDITAR CANTO 01`: `✓ Borrador`, `● Guardando...`, `✓ Guardado`, `! Sintaxis`.
 */
@Composable
fun EditorAutoSavePill(
    status: AutoSaveStatus,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = RepertoireTheme.colors

    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(colors.cardSurface)
            .border(1.dp, colors.borderSubtle, CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        when (status) {
            AutoSaveStatus.Idle -> {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = colors.success
                )
                Text(
                    text = "Borrador",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary
                )
            }
            AutoSaveStatus.Saving -> {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                )
                Text(
                    text = "Guardando...",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary
                )
            }
            AutoSaveStatus.Saved -> {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = colors.success
                )
                Text(
                    text = "Guardado",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary
                )
            }
            AutoSaveStatus.InvalidSyntax -> {
                Icon(
                    imageVector = Icons.Rounded.ErrorOutline,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = colors.destructive
                )
                Text(
                    text = "Sintaxis",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.destructive
                )
            }
        }
    }
}

/**
 * 2-step horizontal indicator matching `EDITAR CANTO 01`:
 * `(1) Letras y acordes ──── (2) Información`.
 */
@Composable
fun SongEditorTwoStepBar(
    currentStep: Int,
    onStepSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = RepertoireTheme.colors
    val primary = MaterialTheme.colorScheme.primary

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        StepItem(
            stepNumber = 1,
            label = "Letras y acordes",
            isActive = currentStep == 1,
            isCompleted = currentStep > 1,
            onClick = { onStepSelected(1) }
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.5.dp)
                .background(if (currentStep > 1) primary else colors.borderSubtle)
        )

        StepItem(
            stepNumber = 2,
            label = "Información",
            isActive = currentStep == 2,
            isCompleted = false,
            onClick = { onStepSelected(2) }
        )
    }
}

@Composable
private fun StepItem(
    stepNumber: Int,
    label: String,
    isActive: Boolean,
    isCompleted: Boolean,
    onClick: () -> Unit
) {
    val colors = RepertoireTheme.colors
    val primary = MaterialTheme.colorScheme.primary

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(if (isActive || isCompleted) primary else colors.inputSurface)
                .border(
                    width = 1.dp,
                    color = if (isActive || isCompleted) primary else colors.borderStrong,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isCompleted) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    modifier = Modifier.size(13.dp),
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text(
                    text = stepNumber.toString(),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (isActive) MaterialTheme.colorScheme.onPrimary else colors.textMuted
                )
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Medium
            ),
            color = if (isActive) colors.textPrimary else colors.textMuted
        )
    }
}

/**
 * Horizontal musical key selector matching `EDITAR CANTO 01`: `G C D E A Em F + Otra`.
 */
@Composable
fun MusicalKeySelectorRow(
    selectedKey: String,
    onKeySelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = RepertoireTheme.colors
    val glassPrimary = RepertoireTheme.glass.primaryPill
    val sheen = glassPrimary.sheenBrush()
    val commonKeys = remember { listOf("G", "C", "D", "E", "A", "Em", "F") }
    var showCustomKeyDialog by remember { mutableStateOf(false) }

    if (showCustomKeyDialog) {
        CustomKeyInputDialog(
            initialKey = selectedKey,
            onDismiss = { showCustomKeyDialog = false },
            onConfirm = { newKey ->
                showCustomKeyDialog = false
                if (newKey.isNotBlank()) onKeySelected(newKey)
            }
        )
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Tonalidad",
                style = MaterialTheme.typography.labelMedium,
                color = colors.textSecondary
            )
            Text(
                text = if (selectedKey.isNotBlank()) "Seleccionada: $selectedKey" else "Elige o introduce",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                color = if (selectedKey.isNotBlank()) colors.chordAccent else colors.textMuted
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val keysToDisplay = if (selectedKey.isNotBlank() && selectedKey !in commonKeys) {
                listOf(selectedKey) + commonKeys
            } else {
                commonKeys
            }

            keysToDisplay.forEach { keyItem ->
                val isSelected = keyItem.equals(selectedKey, ignoreCase = true)
                val pillShape = RoundedCornerShape(10.dp)
                Box(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 38.dp)
                        .height(36.dp)
                        .clip(pillShape)
                        .then(
                            if (isSelected) {
                                Modifier
                                    .background(glassPrimary.fillBrush())
                                    .then(if (sheen != null) Modifier.background(sheen) else Modifier)
                                    .border(glassPrimary.borderWidth, glassPrimary.borderBrush(), pillShape)
                            } else {
                                Modifier
                                    .background(colors.inputSurface)
                                    .border(1.dp, colors.borderSubtle, pillShape)
                            }
                        )
                        .clickable { onKeySelected(keyItem) }
                        .padding(horizontal = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = keyItem,
                        style = RepertoireTheme.typography.keyBadge.copy(fontSize = 13.sp),
                        color = if (isSelected) glassPrimary.contentColor else colors.textSecondary
                    )
                }
            }

            Row(
                modifier = Modifier
                    .height(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.inputSurface)
                    .border(1.dp, colors.borderStrong, RoundedCornerShape(10.dp))
                    .clickable { showCustomKeyDialog = true }
                    .padding(horizontal = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = colors.chordAccent
                )
                Text(
                    text = "Otra",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.textPrimary
                )
            }
        }
    }
}

@Composable
private fun CustomKeyInputDialog(
    initialKey: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val colors = RepertoireTheme.colors
    var value by remember { mutableStateOf(initialKey) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.cardSurfaceSolid,
        title = {
            Text(
                text = "Introducir tonalidad",
                style = MaterialTheme.typography.titleLarge,
                color = colors.textPrimary
            )
        },
        text = {
            RepertoireOutlinedTextField(
                value = value,
                onValueChange = { value = it.take(5) },
                placeholder = "Ej. Bb, F#m, Ab"
            )
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(value.trim()) }) {
                Text(
                    text = "Aplicar",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Cancelar", color = colors.textSecondary)
            }
        }
    )
}

/**
 * Audio attach + live transpose row matching `EDITAR CANTO 01`.
 */
@Composable
fun SongEditorAudioAndTransposeRow(
    hasAttachedAudio: Boolean,
    musicalKey: String,
    onToggleAttachAudio: () -> Unit,
    onTransposeDown: () -> Unit,
    onTransposeUp: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = RepertoireTheme.colors

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        RepertoireGlassPillButton(
            onClick = onToggleAttachAudio,
            variant = if (hasAttachedAudio) {
                RepertoireGlassVariant.PrimaryPill
            } else {
                RepertoireGlassVariant.Neutral
            },
            height = 40.dp,
            contentPadding = PaddingValues(horizontal = 12.dp)
        ) { contentColor ->
            Icon(
                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = if (hasAttachedAudio) contentColor else colors.chordAccent
            )
            Text(
                text = if (hasAttachedAudio) "Audio adjunto" else "Adjuntar audio",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = contentColor
            )
        }

        RepertoireTransposeControl(
            currentKeyLabel = musicalKey.ifBlank { "G" },
            onTransposeDown = onTransposeDown,
            onTransposeUp = onTransposeUp
        )
    }
}

/**
 * Editable song title row inside the main editor card with inline edit pencil button.
 */
@Composable
fun SongEditorTitleRow(
    title: String,
    onTitleChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = RepertoireTheme.colors
    val focusRequester = remember { FocusRequester() }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart
        ) {
            if (title.isEmpty()) {
                Text(
                    text = "Título del canto",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = colors.textHint
                )
            }
            BasicTextField(
                value = title,
                onValueChange = onTitleChange,
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester)
                    .clearFocusOnKeyboardDismiss(),
                textStyle = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary)
            )
        }

        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(colors.inputSurface)
                .border(1.dp, colors.borderStrong, RoundedCornerShape(10.dp))
                .clickable { focusRequester.requestFocus() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Edit,
                contentDescription = "Editar título",
                modifier = Modifier.size(16.dp),
                tint = colors.textSecondary
            )
        }
    }
}

enum class SectionKind(val label: String) {
    Verse("Estrofa"),
    Chorus("Coro")
}

/**
 * Completed section sub-card matching `EDITAR CANTO 01 - Terminado` (`49:1213`):
 * `ESTROFA 1` / `CORO` badge, `Editar` button, and chords rendered directly above lyrics.
 */
@Composable
fun FinishedSectionSubCard(
    section: SongSection,
    badgeLabel: String,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = RepertoireTheme.colors
    val primary = MaterialTheme.colorScheme.primary
    val hasError = !ChordLineParser.isValidSyntax(section.chordedLyrics)
    val cardShape = RoundedCornerShape(14.dp)
    val bgColor = if (section.isChorus) colors.chorusSurface else colors.inputSurface
    val borderColor = when {
        hasError -> colors.destructive
        section.isChorus -> primary.copy(alpha = 0.45f)
        else -> colors.borderSubtle
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(bgColor)
            .border(1.dp, borderColor, cardShape)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (section.isChorus) colors.selectedSurface else colors.cardSurface)
                    .border(
                        width = 1.dp,
                        color = if (section.isChorus) primary.copy(alpha = 0.55f) else colors.borderSubtle,
                        shape = RoundedCornerShape(6.dp)
                    )
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = badgeLabel,
                    style = RepertoireTheme.typography.tagBadge,
                    color = if (section.isChorus) primary else colors.textSecondary
                )
            }

            Text(
                text = if (hasError) "Corregir" else "Editar",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                color = if (hasError) colors.destructive else colors.textMuted,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable(onClick = onEditClick)
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }

        val lines = remember(section.chordedLyrics) {
            section.chordedLyrics.lines().filter { it.isNotBlank() }
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            lines.forEach { rawLine ->
                ChordLyricLine(
                    rawLine = rawLine,
                    isChorus = section.isChorus,
                    fontSize = 14.5.sp,
                    lyricColor = colors.textPrimary,
                    chordColor = colors.chordAccent
                )
            }
        }
    }
}

private data class RenderedInlineChord(
    val anchor: InlineChordAnchor,
    val xPx: Int,
    val yPx: Int
)

/**
 * Single unified live WYSIWYG section editor matching `EDITAR CANTO 01 - Vacío / Escribiendo`:
 * NO separate preview vs raw text box — chords render directly above their exact words inside
 * the active text canvas as you type and insert chords from the keyboard chord bar.
 */
@Composable
fun ActiveSectionEditorBlock(
    sectionKind: SectionKind,
    document: WysiwygChordDocument,
    lyricsFieldValue: TextFieldValue,
    highlightedAnchorId: String?,
    canCancel: Boolean,
    onKindChange: (SectionKind) -> Unit,
    onLyricsFieldValueChange: (TextFieldValue) -> Unit,
    onLyricsFocusChanged: (Boolean) -> Unit,
    onAnchorClick: (InlineChordAnchor) -> Unit,
    onCommitAndNewSection: () -> Unit,
    onDoneEditing: () -> Unit,
    onCancelEditing: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = RepertoireTheme.colors
    val primary = MaterialTheme.colorScheme.primary
    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()
    var textLayoutResult by remember { mutableStateOf<TextLayoutResult?>(null) }

    val lyricStyle = MaterialTheme.typography.bodyLarge.copy(
        fontSize = 16.sp,
        lineHeight = 46.sp,
        fontWeight = if (sectionKind == SectionKind.Chorus) FontWeight.SemiBold else FontWeight.Normal,
        color = colors.textPrimary,
        lineHeightStyle = LineHeightStyle(
            alignment = LineHeightStyle.Alignment.Bottom,
            trim = LineHeightStyle.Trim.None
        )
    )
    val chordStyle = RepertoireTheme.typography.chord.copy(
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold
    )

    val minChordGapPx = with(density) { 8.dp.roundToPx() }
    val chordTopInsetPx = with(density) { 2.dp.roundToPx() }
    val chordPillHorizontalExtraPx = with(density) { 10.dp.roundToPx() }

    val placedChords = remember(
        document.anchors,
        document.lyrics,
        textLayoutResult,
        chordStyle,
        minChordGapPx,
        chordTopInsetPx
    ) {
        if (document.anchors.isEmpty()) {
            emptyList()
        } else {
            val layout = textLayoutResult
            val text = document.lyrics

            // Resolve each anchor's target line and ideal X coordinate
            data class RawPlacement(
                val anchor: InlineChordAnchor,
                val line: Int,
                val rawX: Int,
                val lineTop: Float
            )

            val rawPlacements = document.anchors
                .sortedBy { it.charIndex }
                .map { anchor ->
                    val clamped = anchor.charIndex.coerceIn(0, text.length)
                    if (layout == null || text.isEmpty()) {
                        RawPlacement(anchor = anchor, line = 0, rawX = 0, lineTop = 0f)
                    } else if (clamped >= text.length) {
                        if (text.endsWith("\n")) {
                            val lastLine = (layout.lineCount - 1).coerceAtLeast(0)
                            RawPlacement(
                                anchor = anchor,
                                line = lastLine,
                                rawX = 0,
                                lineTop = layout.getLineTop(lastLine)
                            )
                        } else {
                            val lastLine = layout.getLineForOffset((text.length - 1).coerceAtLeast(0))
                            RawPlacement(
                                anchor = anchor,
                                line = lastLine,
                                rawX = layout.getLineRight(lastLine).roundToInt(),
                                lineTop = layout.getLineTop(lastLine)
                            )
                        }
                    } else {
                        val line = layout.getLineForOffset(clamped)
                        val x = layout.getHorizontalPosition(clamped, usePrimaryDirection = true).roundToInt()
                        RawPlacement(
                            anchor = anchor,
                            line = line,
                            rawX = x,
                            lineTop = layout.getLineTop(line)
                        )
                    }
                }

            // Prevent chord collisions per line
            val result = mutableListOf<RenderedInlineChord>()
            rawPlacements.groupBy { it.line }.forEach { (_, itemsInLine) ->
                var nextMinX = 0
                itemsInLine.sortedBy { it.rawX }.forEach { item ->
                    val chordWidth = textMeasurer.measure(
                        text = item.anchor.chord,
                        style = chordStyle,
                        maxLines = 1,
                        softWrap = false
                    ).size.width + chordPillHorizontalExtraPx
                    val placedX = maxOf(item.rawX, nextMinX)
                    nextMinX = placedX + chordWidth + minChordGapPx
                    result.add(
                        RenderedInlineChord(
                            anchor = item.anchor,
                            xPx = placedX,
                            yPx = (item.lineTop + chordTopInsetPx).roundToInt()
                        )
                    )
                }
            }
            result
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            RepertoireGlassSegmentedTabs(
                options = SectionKind.entries,
                selectedOption = sectionKind,
                labelForOption = { it.label },
                onOptionSelected = onKindChange,
                height = 38.dp,
                modifier = Modifier.weight(1f)
            )

            Row(
                modifier = Modifier
                    .height(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.inputSurface)
                    .border(1.dp, colors.borderStrong, RoundedCornerShape(10.dp))
                    .clickable(onClick = onCommitAndNewSection)
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    modifier = Modifier.size(15.dp),
                    tint = colors.textPrimary
                )
                Text(
                    text = "Sección",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.textPrimary
                )
            }
        }

        // Single unified inline WYSIWYG canvas (lyrics + live chords floating above each line)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 200.dp)
                .padding(top = 4.dp)
        ) {
            BasicTextField(
                value = lyricsFieldValue,
                onValueChange = onLyricsFieldValueChange,
                onTextLayout = { textLayoutResult = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 200.dp)
                    .onFocusChanged { onLyricsFocusChanged(it.isFocused) }
                    .clearFocusOnKeyboardDismiss(),
                textStyle = lyricStyle,
                cursorBrush = SolidColor(primary),
                decorationBox = { innerTextField ->
                    Box(modifier = Modifier.fillMaxWidth()) {
                        // Rendered inline chords directly above their exact lyric positions
                        placedChords.forEach { item ->
                            val isHighlighted = item.anchor.id == highlightedAnchorId
                            val badgeShape = RoundedCornerShape(6.dp)
                            Box(
                                modifier = Modifier
                                    .offset { IntOffset(x = item.xPx, y = item.yPx) }
                                    .clip(badgeShape)
                                    .then(
                                        if (isHighlighted) {
                                            Modifier
                                                .background(colors.selectedSurface)
                                                .border(1.dp, primary, badgeShape)
                                                .padding(horizontal = 5.dp, vertical = 1.dp)
                                        } else {
                                            Modifier.padding(horizontal = 2.dp, vertical = 1.dp)
                                        }
                                    )
                                    .clickable { onAnchorClick(item.anchor) }
                            ) {
                                Text(
                                    text = item.anchor.chord,
                                    style = chordStyle,
                                    color = colors.chordAccent,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }

                        if (lyricsFieldValue.text.isEmpty() && document.anchors.isEmpty()) {
                            Text(
                                text = "Toca aquí para escribir la letra y añadir acordes...",
                                modifier = Modifier.padding(top = 18.dp),
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.textHint
                            )
                        }

                        innerTextField()
                    }
                }
            )
        }

        if (canCancel || lyricsFieldValue.text.isNotBlank() || document.anchors.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (canCancel) {
                    TextButton(onClick = onCancelEditing) {
                        Text(
                            text = "Cancelar",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.textMuted
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                }
                if (lyricsFieldValue.text.isNotBlank() || document.anchors.isNotEmpty()) {
                    TextButton(onClick = onDoneEditing) {
                        Text(
                            text = "Listo",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = primary
                        )
                    }
                }
            }
        }
    }
}

/**
 * Dialog for inserting a custom chord via `[ ]` or editing/removing a tapped inline chord.
 */
@Composable
fun InlineChordEditDialog(
    initialChord: String,
    isExisting: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    val colors = RepertoireTheme.colors
    var chordText by remember(initialChord) { mutableStateOf(initialChord) }
    var showError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.cardSurfaceSolid,
        title = {
            Text(
                text = if (isExisting) "Editar acorde" else "Insertar acorde",
                style = MaterialTheme.typography.titleLarge,
                color = colors.textPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                RepertoireOutlinedTextField(
                    value = chordText,
                    onValueChange = {
                        chordText = it.take(10)
                        showError = false
                    },
                    placeholder = "Ej. G, Em7, D/F#, B7"
                )
                if (showError) {
                    Text(
                        text = "Introduce un acorde válido (ej. C, Dm, F#m7, G/B)",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.destructive
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val trimmed = chordText.trim()
                    if (ChordLineParser.isValidChordName(trimmed)) {
                        onConfirm(trimmed)
                    } else {
                        showError = true
                    }
                }
            ) {
                Text(
                    text = if (isExisting) "Actualizar" else "Insertar",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (isExisting && onDelete != null) {
                    TextButton(onClick = onDelete) {
                        Text(
                            text = "Eliminar",
                            color = colors.destructive,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text(text = "Cancelar", color = colors.textSecondary)
                }
            }
        }
    )
}

/**
 * Keyboard extension chord bar matching `EDITAR CANTO 01 - Escribiendo` (`48:1248`):
 * `[ ]` custom chord button + diatonic chord pills for one-tap insertion directly above cursor.
 * Shown ONLY while the software keyboard (IME) is active.
 */
@Composable
fun ChordKeyboardAccessoryBar(
    chords: List<String>,
    lastInsertedChord: String?,
    onInsertCustomChordClick: () -> Unit,
    onInsertChord: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = RepertoireTheme.colors
    val primary = MaterialTheme.colorScheme.primary
    val glassPrimary = RepertoireTheme.glass.primaryPill
    val sheen = glassPrimary.sheenBrush()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.navBarSurface)
    ) {
        HorizontalDivider(thickness = 1.dp, color = colors.borderSubtle)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .height(36.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(colors.selectedSurface)
                    .border(1.2.dp, primary, RoundedCornerShape(9.dp))
                    .clickable(onClick = onInsertCustomChordClick)
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "[ ]",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = FiraCodeFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = primary
                )
            }

            chords.forEach { chord ->
                val isRecent = chord == lastInsertedChord
                val chipShape = RoundedCornerShape(9.dp)
                Box(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 42.dp)
                        .height(36.dp)
                        .clip(chipShape)
                        .then(
                            if (isRecent) {
                                Modifier
                                    .background(glassPrimary.fillBrush())
                                    .then(if (sheen != null) Modifier.background(sheen) else Modifier)
                                    .border(glassPrimary.borderWidth, glassPrimary.borderBrush(), chipShape)
                            } else {
                                Modifier
                                    .background(colors.inputSurface)
                                    .border(1.dp, colors.borderStrong, chipShape)
                            }
                        )
                        .clickable { onInsertChord(chord) }
                        .padding(horizontal = 11.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = chord,
                        style = RepertoireTheme.typography.keyBadge.copy(fontSize = 13.sp),
                        color = if (isRecent) glassPrimary.contentColor else colors.textPrimary
                    )
                }
            }
        }
    }
}
