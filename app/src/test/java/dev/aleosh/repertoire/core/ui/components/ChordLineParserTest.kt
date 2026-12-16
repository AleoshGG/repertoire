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
    fun `isValidSyntax validates balanced and non-empty chord brackets`() {
        assertTrue(ChordLineParser.isValidSyntax("J[G]erusal[Dm]én c[C]iudad Santa[G]"))
        assertTrue(ChordLineParser.isValidSyntax("Línea sin acordes"))
        assertFalse(ChordLineParser.isValidSyntax("J[G]erusal[Dén"))
        assertFalse(ChordLineParser.isValidSyntax("J[]erusalén"))
        assertFalse(ChordLineParser.isValidSyntax("J[G]]erusalén"))
    }
}
