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
}
