package dev.aleosh.repertoire.core.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

data class PositionedChord(
    val chord: String,
    val charIndex: Int
)

data class ParsedChordLine(
    val lyrics: String,
    val chords: List<PositionedChord>
)

object ChordLineParser {
    private val chordRegex = Regex("\\[([^\\[\\]]+)\\]")
    private val validChordNameRegex = Regex(
        "^[A-G](#|b)?(m|maj|min|dim|aug|sus|add)?([0-9]{1,2})?(sus[24]|add[0-9]{1,2}|maj[0-9]{1,2}|b5|#5|b9|#9|dim|aug)?(/[A-G](#|b)?)?$"
    )

    fun parse(rawLine: String): ParsedChordLine {
        val lyricsBuilder = StringBuilder()
        val chords = mutableListOf<PositionedChord>()
        var cursor = 0

        for (match in chordRegex.findAll(rawLine)) {
            if (match.range.first > cursor) {
                lyricsBuilder.append(rawLine.substring(cursor, match.range.first))
            }
            val chordText = match.groupValues[1].trim()
            if (chordText.isNotEmpty()) {
                chords.add(
                    PositionedChord(
                        chord = chordText,
                        charIndex = lyricsBuilder.length
                    )
                )
            }
            cursor = match.range.last + 1
        }

        if (cursor < rawLine.length) {
            lyricsBuilder.append(rawLine.substring(cursor))
        }

        return ParsedChordLine(
            lyrics = lyricsBuilder.toString(),
            chords = chords
        )
    }

    fun findSyntaxErrorRanges(rawText: String): List<IntRange> {
        val errors = mutableListOf<IntRange>()
        var openIndex = -1

        for (i in rawText.indices) {
            when (rawText[i]) {
                '[' -> {
                    if (openIndex != -1) {
                        errors.add(openIndex until i)
                    }
                    openIndex = i
                }
                ']' -> {
                    if (openIndex == -1) {
                        errors.add(i..i)
                    } else {
                        val token = rawText.substring(openIndex + 1, i).trim()
                        if (token.isEmpty() || !validChordNameRegex.matches(token)) {
                            errors.add(openIndex..i)
                        }
                        openIndex = -1
                    }
                }
                '\n', '\r' -> {
                    if (openIndex != -1) {
                        val end = (i - 1).coerceAtLeast(openIndex)
                        errors.add(openIndex..end)
                        openIndex = -1
                    }
                }
            }
        }

        if (openIndex != -1) {
            errors.add(openIndex until rawText.length)
        }

        return errors
    }

    fun findValidChordRanges(rawText: String): List<IntRange> {
        val validRanges = mutableListOf<IntRange>()
        var openIndex = -1

        for (i in rawText.indices) {
            when (rawText[i]) {
                '[' -> openIndex = i
                ']' -> {
                    if (openIndex != -1) {
                        val token = rawText.substring(openIndex + 1, i).trim()
                        if (token.isNotEmpty() && validChordNameRegex.matches(token)) {
                            validRanges.add(openIndex..i)
                        }
                        openIndex = -1
                    }
                }
                '\n', '\r' -> openIndex = -1
            }
        }
        return validRanges
    }

    fun isValidSyntax(rawText: String): Boolean = findSyntaxErrorRanges(rawText).isEmpty()
}

@Composable
fun ChordLyricLine(
    rawLine: String,
    isChorus: Boolean,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 19.sp
) {
    val parsed = remember(rawLine) { ChordLineParser.parse(rawLine) }
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current

    val lyricStyle = MaterialTheme.typography.titleMedium.copy(
        fontSize = fontSize,
        lineHeight = fontSize * 1.35f,
        fontWeight = if (isChorus) FontWeight.Bold else FontWeight.Normal,
        color = MaterialTheme.colorScheme.onBackground
    )
    val chordStyle = MaterialTheme.typography.titleMedium.copy(
        fontSize = fontSize,
        lineHeight = fontSize * 1.25f,
        fontWeight = FontWeight.Normal,
        color = MaterialTheme.colorScheme.primary
    )

    val chordRowHeight = with(density) { (fontSize * 1.25f).toDp() }
    val minChordGapPx = with(density) { 10.dp.roundToPx() }

    val chordPlacements = remember(parsed, lyricStyle, chordStyle, minChordGapPx) {
        if (parsed.chords.isEmpty()) {
            emptyList()
        } else {
            val lyricLayout = if (parsed.lyrics.isNotEmpty()) {
                textMeasurer.measure(text = parsed.lyrics, style = lyricStyle)
            } else {
                null
            }
            var nextMinX = 0
            parsed.chords.map { item ->
                val chordWidth = textMeasurer.measure(text = item.chord, style = chordStyle).size.width
                val rawX = when {
                    lyricLayout == null -> nextMinX
                    item.charIndex >= parsed.lyrics.length ->
                        (lyricLayout.size.width - chordWidth).coerceAtLeast(0)
                    else -> lyricLayout.getHorizontalPosition(
                        offset = item.charIndex.coerceIn(0, parsed.lyrics.length),
                        usePrimaryDirection = true
                    ).roundToInt()
                }
                val placedX = maxOf(rawX, nextMinX)
                nextMinX = placedX + chordWidth + minChordGapPx
                item.chord to placedX
            }
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        if (chordPlacements.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(chordRowHeight)
            ) {
                chordPlacements.forEach { (chord, xOffset) ->
                    Text(
                        text = chord,
                        style = chordStyle,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.offset { IntOffset(x = xOffset, y = 0) }
                    )
                }
            }
        }
        Text(
            text = parsed.lyrics,
            style = lyricStyle
        )
    }
}
