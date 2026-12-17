package dev.aleosh.repertoire.features.songs.presentation.model

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SongDraftHelpersTest {

    @Test
    fun `insertChordAtSelection inserts chord tag at cursor and advances selection after bracket`() {
        val initial = TextFieldValue(
            text = "Jerusalén ciudad santa",
            selection = TextRange(1)
        )

        val updated = SongDraftHelpers.insertChordAtSelection(initial, chord = "G")

        assertEquals("J[G]erusalén ciudad santa", updated.text)
        assertEquals(TextRange(4), updated.selection)
    }

    @Test
    fun `insertChordAtSelection with null inserts empty brackets and places cursor inside`() {
        val initial = TextFieldValue(
            text = "Jerusalén",
            selection = TextRange(0)
        )

        val updated = SongDraftHelpers.insertChordAtSelection(initial, chord = null)

        assertEquals("[]Jerusalén", updated.text)
        assertEquals(TextRange(1), updated.selection)
    }

    @Test
    fun `splitPastedLyrics splits paragraphs into chorus and verses`() {
        val raw = """
            Jerusalén ciudad santa
            Jerusalén celestial

            Por él somos pueblo reunido
            nación consagrada

            Sacerdocio real
            por él vivimos la unidad
        """.trimIndent()

        val sections = SongDraftHelpers.splitPastedLyrics(raw)

        assertEquals(3, sections.size)
        assertTrue(sections[0].isChorus)
        assertFalse(sections[1].isChorus)
        assertFalse(sections[2].isChorus)
        assertEquals("Jerusalén ciudad santa\nJerusalén celestial", sections[0].lyrics)
    }

    @Test
    fun `transposeDraft shifts musical key and all section chords up and down`() {
        val draft = SongDraftState(
            musicalKey = "G",
            sections = listOf(
                SongSection("s1", isChorus = true, lyrics = "Hola", chordedLyrics = "[G]Ho[D]la"),
                SongSection("s2", isChorus = false, lyrics = "Mundo", chordedLyrics = "[Em]Mun[C]do")
            )
        )

        val raised = SongDraftHelpers.transposeDraft(draft, semitones = 1)
        assertEquals("G#", raised.musicalKey)
        assertEquals("[G#]Ho[Eb]la", raised.sections[0].chordedLyrics)
        assertEquals("[Fm]Mun[C#]do", raised.sections[1].chordedLyrics)

        val loweredBack = SongDraftHelpers.transposeDraft(raised, semitones = -1)
        assertEquals("G", loweredBack.musicalKey)
        assertEquals("[G]Ho[D]la", loweredBack.sections[0].chordedLyrics)
        assertEquals("[Em]Mun[C]do", loweredBack.sections[1].chordedLyrics)
    }

    @Test
    fun `suggestedChordsForKey generates diatonic chords for transposed keys`() {
        val gSharpChords = SongMockData.suggestedChordsForKey("G#")
        assertEquals(listOf("G#", "C#", "Eb", "Fm", "Bbm", "Cm", "Eb7"), gSharpChords.take(7))

        val fmChords = SongMockData.suggestedChordsForKey("Fm")
        assertEquals(listOf("Fm", "Bbm", "C7", "G#", "Eb", "C#", "C"), fmChords.take(7))
    }
}
