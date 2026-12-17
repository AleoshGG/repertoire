package dev.aleosh.repertoire.features.songs.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.aleosh.repertoire.core.ui.components.ChordLineParser
import dev.aleosh.repertoire.core.ui.components.ChordLyricLine
import dev.aleosh.repertoire.core.ui.components.clearFocusOnKeyboardDismiss
import dev.aleosh.repertoire.features.songs.presentation.model.SongSection

@Composable
fun SectionSelectorChipsRow(
    sections: List<SongSection>,
    selectedIndex: Int,
    onSectionSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var chorusCount = 0
    var verseCount = 0

    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        sections.forEachIndexed { index, section ->
            val label = if (section.isChorus) {
                chorusCount++
                if (chorusCount == 1) "Coro" else "Coro $chorusCount"
            } else {
                verseCount++
                "Estrofa $verseCount"
            }
            val isSelected = index == selectedIndex
            val isSectionValid = ChordLineParser.isValidSyntax(section.chordedLyrics)
            val hasChords = isSectionValid && section.chordedLyrics.contains('[')
            val bgColor by animateColorAsState(
                targetValue = if (isSelected) MaterialTheme.colorScheme.primary else ChordCardSurface,
                animationSpec = tween(160),
                label = "section chip bg"
            )
            val borderColor = when {
                !isSectionValid -> MaterialTheme.colorScheme.error
                isSelected -> MaterialTheme.colorScheme.primary
                else -> ChordCardBorder
            }

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(bgColor)
                    .border(1.dp, borderColor, RoundedCornerShape(10.dp))
                    .clickable { onSectionSelected(index) }
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (!isSectionValid) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.error)
                    )
                } else if (hasChords) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
                            )
                    )
                }
                Text(
                    text = label,
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    fontSize = 12.sp,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun ChordSyntaxHelpToggle(
    isExpanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onToggle)
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.HelpOutline,
                contentDescription = null,
                modifier = Modifier.size(15.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Text(
                text = if (isExpanded) "Ocultar ayuda de sintaxis" else "¿Cómo insertar acordes?",
                color = MaterialTheme.colorScheme.primary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }

        AnimatedVisibility(
            visible = isExpanded,
            enter = expandVertically(tween(220)) + fadeIn(tween(180)),
            exit = shrinkVertically(tween(200)) + fadeOut(tween(140))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(ChordCardSurface)
                    .border(1.dp, ChordCardBorder, RoundedCornerShape(12.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Coloca el cursor en la sílaba y toca un acorde en la barra rápida, o usa [ ] para escribir cualquier acorde personalizado.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
                Text(
                    text = "Ejemplo: J[G]erusal[D]én c[C]iudad santa[G]",
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                ChordLyricLine(
                    rawLine = "J[G]erusal[D]én c[C]iudad santa[G]",
                    isChorus = true,
                    fontSize = 16.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}

@Composable
fun ChordLivePreviewCard(
    rawText: String,
    sectionBadge: String,
    isChorus: Boolean,
    isSyntaxValid: Boolean,
    modifier: Modifier = Modifier
) {
    val lines = rawText.lines().filter { it.isNotBlank() }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(ChordPreviewSurface)
            .border(1.dp, ChordPreviewBorder, RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 9.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Vista previa",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "• $sectionBadge",
                color = MaterialTheme.colorScheme.outline,
                fontSize = 10.sp
            )
            Spacer(modifier = Modifier.weight(1f))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = if (isSyntaxValid) {
                        Icons.Outlined.CheckCircle
                    } else {
                        Icons.Outlined.ErrorOutline
                    },
                    contentDescription = null,
                    modifier = Modifier.size(13.dp),
                    tint = if (isSyntaxValid) SyntaxValidBlue else SyntaxErrorWaveRed
                )
                Text(
                    text = if (isSyntaxValid) "Válido" else "Error",
                    color = if (isSyntaxValid) SyntaxValidBlue else SyntaxErrorWaveRed,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        if (lines.isEmpty()) {
            Text(
                text = "Sin contenido aún",
                modifier = Modifier.padding(top = 6.dp),
                color = MaterialTheme.colorScheme.outline,
                fontSize = 12.sp
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp)
                    .heightIn(max = 104.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                lines.forEach { line ->
                    ChordLyricLine(
                        rawLine = line,
                        isChorus = isChorus,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

@Composable
fun QuickChordToolbar(
    suggestedChords: List<String>,
    musicalKey: String,
    onInsertBracketsClick: () -> Unit,
    onInsertChordClick: (String) -> Unit,
    onTransposeDownClick: () -> Unit = {},
    onTransposeUpClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Tonalidad:",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .border(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(6.dp)
                        )
                        .padding(horizontal = 7.dp, vertical = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = musicalKey,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = QuickChordChipBg
            ) {
                Row(
                    modifier = Modifier
                        .border(1.dp, QuickChordChipBorder, RoundedCornerShape(8.dp)),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .clickable(onClick = onTransposeDownClick)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ArrowDownward,
                            contentDescription = "Bajar semitono",
                            modifier = Modifier.size(14.dp),
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "-½",
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(16.dp)
                            .background(ChordCardBorder)
                    )
                    Row(
                        modifier = Modifier
                            .clickable(onClick = onTransposeUpClick)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ArrowUpward,
                            contentDescription = "Subir semitono",
                            modifier = Modifier.size(14.dp),
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "+½",
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Botón destacado [ ] para escribir cualquier acorde manualmente
            Surface(
                onClick = onInsertBracketsClick,
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Box(
                    modifier = Modifier
                        .border(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.primary,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "[ ]",
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(22.dp)
                    .background(ChordCardBorder)
            )

            suggestedChords.forEach { chord ->
                Surface(
                    onClick = { onInsertChordClick(chord) },
                    shape = RoundedCornerShape(8.dp),
                    color = QuickChordChipBg
                ) {
                    Box(
                        modifier = Modifier
                            .border(
                                width = 1.dp,
                                color = QuickChordChipBorder,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 13.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = chord,
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ChordTextFieldEditor(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    errorRanges: List<IntRange>,
    modifier: Modifier = Modifier
) {
    val isSyntaxValid = errorRanges.isEmpty()
    var isFocused by remember { mutableStateOf(false) }
    var textLayoutResult by remember { mutableStateOf<TextLayoutResult?>(null) }

    val shape = RoundedCornerShape(12.dp)
    val primaryColor = MaterialTheme.colorScheme.primary
    val borderColor by animateColorAsState(
        targetValue = when {
            !isSyntaxValid -> SyntaxErrorWaveRed
            isFocused -> primaryColor
            else -> primaryColor.copy(alpha = 0.35f)
        },
        animationSpec = tween(durationMillis = 180),
        label = "chord editor border"
    )
    val backgroundColor by animateColorAsState(
        targetValue = if (isFocused) ChordEditorBg else ChordEditorInactiveBg,
        animationSpec = tween(durationMillis = 180),
        label = "chord editor bg"
    )

    val visualTransformation = remember(errorRanges, primaryColor) {
        ChordSyntaxVisualTransformation(
            chordColor = primaryColor,
            errorColor = SyntaxErrorWaveRed,
            errorBackgroundColor = SyntaxErrorHighlightBg,
            errorRanges = errorRanges
        )
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 230.dp)
                .clip(shape)
                .background(backgroundColor)
                .border(width = 1.dp, color = borderColor, shape = shape)
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            if (value.text.isEmpty()) {
                Text(
                    text = "J[G]erusal[D]én c[C]iudad Santa[G]",
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    fontSize = 15.sp,
                    lineHeight = 23.sp
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                onTextLayout = { textLayoutResult = it },
                visualTransformation = visualTransformation,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 200.dp)
                    .clearFocusOnKeyboardDismiss()
                    .onFocusChanged { focusState -> isFocused = focusState.isFocused }
                    .drawWithContent {
                        drawContent()
                        val layout = textLayoutResult ?: return@drawWithContent
                        val currentText = value.text
                        if (errorRanges.isEmpty() || currentText.isEmpty()) return@drawWithContent
                        if (layout.layoutInput.text.text != currentText) return@drawWithContent

                        val waveLength = 5.dp.toPx()
                        val waveAmplitude = 1.4.dp.toPx()
                        val strokeWidth = 1.5.dp.toPx()
                        val verticalOffset = 1.dp.toPx()

                        errorRanges.forEach { range ->
                            val start = range.first.coerceIn(0, currentText.lastIndex)
                            val end = range.last.coerceIn(start, currentText.lastIndex)
                            val startLine = layout.getLineForOffset(start)
                            val endLine = layout.getLineForOffset(end)

                            for (line in startLine..endLine) {
                                val segStart = if (line == startLine) start else layout.getLineStart(line)
                                val lineEndExclusive = layout.getLineEnd(line, visibleEnd = true)
                                val segEnd = if (line == endLine) {
                                    end
                                } else {
                                    (lineEndExclusive - 1).coerceAtLeast(segStart)
                                }.coerceIn(segStart, currentText.lastIndex)

                                val left = layout.getBoundingBox(segStart).left
                                val right = maxOf(
                                    layout.getBoundingBox(segEnd).right,
                                    left + waveLength
                                )
                                val baselineY = layout.getLineBottom(line) - verticalOffset

                                val path = Path().apply {
                                    moveTo(left, baselineY)
                                    var x = left
                                    var goingUp = true
                                    val halfWave = waveLength / 2f
                                    while (x < right) {
                                        val nextX = (x + halfWave).coerceAtMost(right)
                                        val nextY = if (goingUp) {
                                            baselineY - waveAmplitude
                                        } else {
                                            baselineY + waveAmplitude
                                        }
                                        lineTo(nextX, nextY)
                                        x = nextX
                                        goingUp = !goingUp
                                    }
                                }
                                drawPath(
                                    path = path,
                                    color = SyntaxErrorWaveRed,
                                    style = Stroke(
                                        width = strokeWidth,
                                        cap = StrokeCap.Round,
                                        join = StrokeJoin.Round
                                    )
                                )
                            }
                        }
                    },
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    color = if (isFocused) {
                        MaterialTheme.colorScheme.onBackground
                    } else {
                        MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
                    },
                    fontSize = 15.sp,
                    lineHeight = 23.sp
                ),
                cursorBrush = SolidColor(primaryColor)
            )
        }

        if (!isSyntaxValid) {
            Text(
                text = "Corrige la sintaxis subrayada en rojo (usa acordes válidos como [G], [Dm] o [F#m])",
                modifier = Modifier.padding(top = 6.dp),
                color = SyntaxErrorWaveRed,
                fontSize = 11.sp
            )
        }
    }
}

private class ChordSyntaxVisualTransformation(
    private val chordColor: Color,
    private val errorColor: Color,
    private val errorBackgroundColor: Color,
    private val errorRanges: List<IntRange>
) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text
        val validRanges = ChordLineParser.findValidChordRanges(raw)
        val styled = buildAnnotatedString {
            append(raw)
            validRanges.forEach { range ->
                val start = range.first.coerceIn(0, raw.length)
                val endExclusive = (range.last + 1).coerceIn(start, raw.length)
                if (start < endExclusive) {
                    addStyle(
                        style = SpanStyle(
                            color = chordColor,
                            fontWeight = FontWeight.SemiBold
                        ),
                        start = start,
                        end = endExclusive
                    )
                }
            }
            errorRanges.forEach { range ->
                val start = range.first.coerceIn(0, raw.length)
                val endExclusive = (range.last + 1).coerceIn(start, raw.length)
                if (start < endExclusive) {
                    addStyle(
                        style = SpanStyle(
                            color = errorColor,
                            background = errorBackgroundColor,
                            fontWeight = FontWeight.SemiBold
                        ),
                        start = start,
                        end = endExclusive
                    )
                }
            }
        }
        return TransformedText(styled, OffsetMapping.Identity)
    }
}

@Composable
fun SectionNavigationControls(
    currentIndex: Int,
    totalSections: Int,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (totalSections <= 1) return

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextButton(
            onClick = onPreviousClick,
            enabled = currentIndex > 0
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = if (currentIndex > 0) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                }
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "Anterior",
                color = if (currentIndex > 0) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                },
                fontSize = 13.sp
            )
        }

        Text(
            text = "Sección ${currentIndex + 1} de $totalSections",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 12.sp
        )

        TextButton(
            onClick = onNextClick,
            enabled = currentIndex < totalSections - 1
        ) {
            Text(
                text = "Siguiente",
                color = if (currentIndex < totalSections - 1) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                },
                fontSize = 13.sp
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = if (currentIndex < totalSections - 1) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                }
            )
        }
    }
}

private val ChordCardSurface = Color(0xFF17171B)
private val ChordCardBorder = Color(0xFF2B2A32)
private val ChordPreviewSurface = Color(0xFF141418)
private val ChordPreviewBorder = Color(0xFF23222A)
private val ChordEditorBg = Color(0xFF1E1E22)
private val ChordEditorInactiveBg = Color(0xFF161619)
private val QuickChordChipBg = Color(0xFF222129)
private val QuickChordChipBorder = Color(0xFF363541)
private val SyntaxValidBlue = Color(0xFF2196F3)
private val SyntaxErrorWaveRed = Color(0xFFFF453A)
private val SyntaxErrorHighlightBg = Color(0x26FF453A)
