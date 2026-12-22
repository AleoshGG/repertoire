package dev.aleosh.repertoire.features.songs.presentation.model

import androidx.compose.runtime.Immutable
import dev.aleosh.repertoire.core.ui.components.ChordLineParser

/**
 * Anchored chord marker attached to an exact character index inside plain multiline lyrics.
 * Enables true inline WYSIWYG editing where chords remain positioned above their exact
 * letters as the user types, deletes, inserts chords, or transposes.
 */
@Immutable
data class InlineChordAnchor(
    val id: String,
    val chord: String,
    val charIndex: Int
)

@Immutable
data class WysiwygChordDocument(
    val lyrics: String = "",
    val anchors: List<InlineChordAnchor> = emptyList()
) {
    /**
     * Updates the plain lyric text after a user edit, shifting chord anchors automatically
     * so every chord stays directly above its intended syllable/word.
     */
    fun applyLyricsEdit(newLyrics: String): WysiwygChordDocument {
        if (newLyrics == lyrics) return this
        if (anchors.isEmpty()) return copy(lyrics = newLyrics)

        val oldLen = lyrics.length
        val newLen = newLyrics.length

        var prefixLen = 0
        val minLen = minOf(oldLen, newLen)
        while (prefixLen < minLen && lyrics[prefixLen] == newLyrics[prefixLen]) {
            prefixLen++
        }

        var suffixLen = 0
        while (
            suffixLen < (minLen - prefixLen) &&
            lyrics[oldLen - 1 - suffixLen] == newLyrics[newLen - 1 - suffixLen]
        ) {
            suffixLen++
        }

        val editStart = prefixLen
        val oldEditEnd = oldLen - suffixLen
        val delta = newLen - oldLen

        val shifted = anchors.mapNotNull { anchor ->
            val nextIndex = when {
                anchor.charIndex <= editStart -> anchor.charIndex
                anchor.charIndex >= oldEditEnd -> (anchor.charIndex + delta).coerceIn(0, newLen)
                else -> editStart.coerceIn(0, newLen)
            }
            anchor.copy(charIndex = nextIndex)
        }.sortedBy { it.charIndex }

        return WysiwygChordDocument(
            lyrics = newLyrics,
            anchors = shifted
        )
    }

    /**
     * Inserts or replaces a chord directly above [cursorIndex] in [lyrics].
     */
    fun upsertChordAt(cursorIndex: Int, chord: String, anchorId: String = "ch_${System.nanoTime()}"): WysiwygChordDocument {
        val cleanChord = chord.trim()
        if (cleanChord.isEmpty()) return this
        val clampedIndex = cursorIndex.coerceIn(0, lyrics.length)
        val filtered = anchors.filterNot { it.charIndex == clampedIndex }
        val updated = (filtered + InlineChordAnchor(id = anchorId, chord = cleanChord, charIndex = clampedIndex))
            .sortedBy { it.charIndex }
        return copy(anchors = updated)
    }

    /**
     * Updates the text of an existing chord anchor by [anchorId].
     */
    fun updateAnchorChord(anchorId: String, newChord: String): WysiwygChordDocument {
        val clean = newChord.trim()
        return if (clean.isEmpty()) {
            removeAnchor(anchorId)
        } else {
            copy(anchors = anchors.map { if (it.id == anchorId) it.copy(chord = clean) else it })
        }
    }

    /**
     * Removes a chord anchor by [anchorId].
     */
    fun removeAnchor(anchorId: String): WysiwygChordDocument =
        copy(anchors = anchors.filterNot { it.id == anchorId })

    /**
     * Transposes all anchored chords by [semitones].
     */
    fun transpose(semitones: Int): WysiwygChordDocument {
        if (semitones == 0) return this
        return copy(
            anchors = anchors.map { anchor ->
                if (ChordLineParser.isValidChordName(anchor.chord)) {
                    anchor.copy(chord = ChordLineParser.transposeChord(anchor.chord, semitones))
                } else {
                    anchor
                }
            }
        )
    }

    /**
     * Serializes back to Repertoire's bracket syntax (`[G]Por él [D]somos...`) for storage,
     * PresentationMode, RehearsalMode, and autosave compatibility.
     */
    fun toChordedLyrics(): String {
        if (anchors.isEmpty()) return lyrics
        val byIndex = anchors.sortedBy { it.charIndex }.groupBy { it.charIndex.coerceIn(0, lyrics.length) }
        val builder = StringBuilder(lyrics.length + anchors.size * 5)
        for (i in 0..lyrics.length) {
            byIndex[i]?.forEach { anchor ->
                builder.append('[').append(anchor.chord).append(']')
            }
            if (i < lyrics.length) {
                builder.append(lyrics[i])
            }
        }
        return builder.toString()
    }

    companion object {
        private val chordRegex = Regex("\\[([^\\[\\]]+)\\]")

        fun fromChordedLyrics(rawChordedLyrics: String): WysiwygChordDocument {
            val normalized = rawChordedLyrics.replace("\r\n", "\n").replace("\r", "\n")
            val plainBuilder = StringBuilder()
            val parsedAnchors = mutableListOf<InlineChordAnchor>()
            var cursor = 0
            var counter = 0

            for (match in chordRegex.findAll(normalized)) {
                if (match.range.first > cursor) {
                    plainBuilder.append(normalized.substring(cursor, match.range.first))
                }
                val chordText = match.groupValues[1].trim()
                if (chordText.isNotEmpty()) {
                    parsedAnchors.add(
                        InlineChordAnchor(
                            id = "parsed_${counter++}_${plainBuilder.length}",
                            chord = chordText,
                            charIndex = plainBuilder.length
                        )
                    )
                }
                cursor = match.range.last + 1
            }

            if (cursor < normalized.length) {
                plainBuilder.append(normalized.substring(cursor))
            }

            return WysiwygChordDocument(
                lyrics = plainBuilder.toString(),
                anchors = parsedAnchors
            )
        }
    }
}
