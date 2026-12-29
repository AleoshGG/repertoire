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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.aleosh.repertoire.core.theme.FiraCodeFontFamily
import dev.aleosh.repertoire.core.theme.RepertoireTheme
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
    private val chromaticScale = listOf(
        "C", "C#", "D", "Eb", "E", "F", "F#", "G", "G#", "A", "Bb", "B"
    )
    private val noteToSemitone = mapOf(
        "C" to 0, "B#" to 0,
        "C#" to 1, "Db" to 1,
        "D" to 2,
        "D#" to 3, "Eb" to 3,
        "E" to 4, "Fb" to 4,
        "F" to 5, "E#" to 5,
        "F#" to 6, "Gb" to 6,
        "G" to 7,
        "G#" to 8, "Ab" to 8,
        "A" to 9,
        "A#" to 10, "Bb" to 10,
        "B" to 11, "Cb" to 11
    )
    private val rootTokenRegex = Regex("^([A-G](?:#|b)?)(.*)$")

    fun transposeChord(chord: String, semitones: Int): String {
        val trimmed = chord.trim()
        if (semitones == 0 || trimmed.isEmpty()) return trimmed

        val slashIndex = trimmed.indexOf('/')
        return if (slashIndex != -1) {
            val mainPart = transposeSingleRoot(trimmed.substring(0, slashIndex), semitones)
            val bassPart = transposeSingleRoot(trimmed.substring(slashIndex + 1), semitones)
            "$mainPart/$bassPart"
        } else {
            transposeSingleRoot(trimmed, semitones)
        }
    }

    fun isValidChordName(chord: String): Boolean {
        val trimmed = chord.trim()
        return trimmed.isNotEmpty() && validChordNameRegex.matches(trimmed)
    }

    fun transposeLine(rawLine: String, semitones: Int): String {
        if (semitones == 0) return rawLine
        return chordRegex.replace(rawLine) { match ->
            val token = match.groupValues[1]
            if (isValidChordName(token)) {
                "[${transposeChord(token, semitones)}]"
            } else {
                match.value
            }
        }
    }

    private fun transposeSingleRoot(token: String, semitones: Int): String {
        val match = rootTokenRegex.matchEntire(token) ?: return token
        val root = match.groupValues[1]
        val suffix = match.groupValues[2]
        val baseIndex = noteToSemitone[root] ?: return token
        val shiftedIndex = ((baseIndex + semitones) % 12 + 12) % 12
        return chromaticScale[shiftedIndex] + suffix
    }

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

internal fun measureChordLineRequiredWidthPx(
    rawLine: String,
    lyricStyle: TextStyle,
    chordStyle: TextStyle,
    minChordGapPx: Int,
    textMeasurer: TextMeasurer
): Int {
    val parsed = ChordLineParser.parse(rawLine)
    val lyricLayout = if (parsed.lyrics.isNotEmpty()) {
        textMeasurer.measure(text = parsed.lyrics, style = lyricStyle, maxLines = 1, softWrap = false)
    } else {
        null
    }
    var maxWidth = lyricLayout?.size?.width ?: 0
    if (parsed.chords.isEmpty()) return maxWidth

    var nextMinX = 0
    parsed.chords.forEach { item ->
        val chordWidth = textMeasurer.measure(
            text = item.chord,
            style = chordStyle,
            maxLines = 1,
            softWrap = false
        ).size.width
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
        maxWidth = maxOf(maxWidth, placedX + chordWidth)
        nextMinX = placedX + chordWidth + minChordGapPx
    }
    return maxWidth
}

@Composable
fun ChordLyricLine(
    rawLine: String,
    isChorus: Boolean,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 19.sp,
    lyricColor: Color = RepertoireTheme.colors.textPrimary,
    chordColor: Color = RepertoireTheme.colors.chordAccent
) {
    val parsed = remember(rawLine) { ChordLineParser.parse(rawLine) }
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current

    val lyricStyle = MaterialTheme.typography.titleMedium.copy(
        fontSize = fontSize,
        lineHeight = fontSize * 1.35f,
        fontWeight = if (isChorus) FontWeight.Bold else FontWeight.Normal,
        color = lyricColor
    )
    val chordFontSize = fontSize * 0.88f
    val chordStyle = MaterialTheme.typography.titleMedium.copy(
        fontFamily = FiraCodeFontFamily,
        fontSize = chordFontSize,
        lineHeight = chordFontSize * 1.25f,
        fontWeight = FontWeight.Bold,
        color = chordColor
    )

    val chordRowHeight = with(density) { (chordFontSize * 1.32f).toDp() }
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
