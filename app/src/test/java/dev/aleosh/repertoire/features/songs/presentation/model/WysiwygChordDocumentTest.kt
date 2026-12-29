package dev.aleosh.repertoire.features.songs.presentation.model

import org.junit.Assert.assertEquals
import org.junit.Test

class WysiwygChordDocumentTest {

    @Test
    fun `round trip preserves multiline chorded lyrics`() {
        val raw = "[G]Por él so[D]mos pue[C]blo reunido[G]\n[Em]nación [C]consa[D]grada"
        val doc = WysiwygChordDocument.fromChordedLyrics(raw)

        assertEquals("Por él somos pueblo reunido\nnación consagrada", doc.lyrics)
        assertEquals(7, doc.anchors.size)
        assertEquals(raw, doc.toChordedLyrics())
    }

    @Test
    fun `typing text before a chord shifts its anchor automatically`() {
        val initial = WysiwygChordDocument.fromChordedLyrics("canta a tu [D]Señor")
        val edited = initial.applyLyricsEdit("Hoy canta a tu Señor")

        assertEquals("Hoy canta a tu [D]Señor", edited.toChordedLyrics())
    }

    @Test
    fun `typing after a chord keeps previous chord anchored in place`() {
        val initial = WysiwygChordDocument.fromChordedLyrics("[G]Por él")
        val edited = initial.applyLyricsEdit("Por él somos pueblo")

        assertEquals("[G]Por él somos pueblo", edited.toChordedLyrics())
    }

    @Test
    fun `upsertChordAt inserts and replaces chords cleanly`() {
        val doc = WysiwygChordDocument(lyrics = "canta a tu Señor")
            .upsertChordAt(0, "G", "a1")
            .upsertChordAt(11, "D", "a2")

        assertEquals("[G]canta a tu [D]Señor", doc.toChordedLyrics())

        val replaced = doc.upsertChordAt(11, "Em", "a3")
        assertEquals("[G]canta a tu [Em]Señor", replaced.toChordedLyrics())
    }

    @Test
    fun `transpose shifts all inline chords`() {
        val doc = WysiwygChordDocument.fromChordedLyrics("[G]Hola [D]mundo [Em]hoy")
        val transposed = doc.transpose(2)

        assertEquals("[A]Hola [E]mundo [F#m]hoy", transposed.toChordedLyrics())
    }
}
