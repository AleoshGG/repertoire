package dev.aleosh.repertoire.core.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ChordLineParserTest {

    @Test
    fun `parse extracts clean lyrics and chord character indices`() {
        val parsed = ChordLineParser.parse("J[G]erusal[D]én c[C]iudad Santa[G]")

        assertEquals("Jerusalén ciudad Santa", parsed.lyrics)
        assertEquals(
            listOf(
                PositionedChord("G", 1),
                PositionedChord("D", 7),
                PositionedChord("C", 11),
                PositionedChord("G", 22)
            ),
            parsed.chords
        )
    }

    @Test
    fun `parse handles plain line without chords`() {
        val parsed = ChordLineParser.parse("Jerusalén celestial")

        assertEquals("Jerusalén celestial", parsed.lyrics)
        assertTrue(parsed.chords.isEmpty())
    }

    @Test
    fun `isValidSyntax validates brackets and musical chord names`() {
        assertTrue(ChordLineParser.isValidSyntax("J[G]erusal[Dm]én c[C]iudad Santa[G]"))
        assertTrue(ChordLineParser.isValidSyntax("[F#m7]Hola [Bb]mundo [G/B]con [Dsus4]acordes"))
        assertTrue(ChordLineParser.isValidSyntax("Línea sin acordes"))
        assertFalse(ChordLineParser.isValidSyntax("J[G]erusal[Dén"))
        assertFalse(ChordLineParser.isValidSyntax("J[]erusalén"))
        assertFalse(ChordLineParser.isValidSyntax("J[G]]erusalén"))
        assertFalse(ChordLineParser.isValidSyntax("J[hola]erusalén"))
        assertFalse(ChordLineParser.isValidSyntax("J[123]erusalén"))
        assertFalse(ChordLineParser.isValidSyntax("J[G\n]erusalén"))
    }

    @Test
    fun `findSyntaxErrorRanges locates exact invalid spans`() {
        assertEquals(
            listOf(1..6),
            ChordLineParser.findSyntaxErrorRanges("J[hola]erusalén")
        )
        assertEquals(
            listOf(10..13),
            ChordLineParser.findSyntaxErrorRanges("J[G]erusal[Dén")
        )
        assertEquals(
            listOf(4..4),
            ChordLineParser.findSyntaxErrorRanges("J[G]]erusalén")
        )
        assertEquals(
            listOf(1..1),
            ChordLineParser.findSyntaxErrorRanges("J[[G]erusalén")
        )
    }

    @Test
    fun `transposeChord shifts simple, extended, and slash chords accurately`() {
        assertEquals("G#", ChordLineParser.transposeChord("G", 1))
        assertEquals("A", ChordLineParser.transposeChord("G", 2))
        assertEquals("F#", ChordLineParser.transposeChord("G", -1))
        assertEquals("C", ChordLineParser.transposeChord("B", 1))
        assertEquals("B", ChordLineParser.transposeChord("C", -1))
        assertEquals("F#m7", ChordLineParser.transposeChord("Em7", 2))
        assertEquals("A/C#", ChordLineParser.transposeChord("G/B", 2))
        assertEquals("E/G#", ChordLineParser.transposeChord("D/F#", 2))
    }

    @Test
    fun `transposeLine preserves lyrics and shifts every bracketed chord`() {
        val transposed = ChordLineParser.transposeLine(
            "J[G]erusal[D]én c[C]iudad santa[G]",
            semitones = 2
        )
        assertEquals("J[A]erusal[E]én c[D]iudad santa[A]", transposed)
    }

    @Test
    fun `transposeLine leaves invalid bracket tokens untouched`() {
        val transposed = ChordLineParser.transposeLine(
            "J[G]erusal[hola]én [C]santa",
            semitones = 1
        )
        assertEquals("J[G#]erusal[hola]én [C#]santa", transposed)
    }
}
