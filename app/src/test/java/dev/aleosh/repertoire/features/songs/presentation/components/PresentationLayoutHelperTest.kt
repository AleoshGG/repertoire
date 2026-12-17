package dev.aleosh.repertoire.features.songs.presentation.components

import dev.aleosh.repertoire.features.songs.presentation.model.SongSection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PresentationLayoutHelperTest {

    @Test
    fun `shouldUseTwoColumns returns false on phones even when width is sufficient`() {
        assertFalse(
            PresentationLayoutHelper.shouldUseTwoColumns(
                isTablet = false,
                availableWidthPx = 1000,
                columnGapPx = 32,
                maxLineWidthPx = 300,
                sectionCount = 3,
                totalLineCount = 12
            )
        )
    }

    @Test
    fun `shouldUseTwoColumns enables two columns on tablet when lines fit and falls back on overflow`() {
        // Available width 1000px, gap 32px -> each column 484px
        assertTrue(
            PresentationLayoutHelper.shouldUseTwoColumns(
                isTablet = true,
                availableWidthPx = 1000,
                columnGapPx = 32,
                maxLineWidthPx = 480,
                sectionCount = 3,
                totalLineCount = 14
            )
        )

        // Zoomed in so longest line exceeds 484px -> falls back to 1 column
        assertFalse(
            PresentationLayoutHelper.shouldUseTwoColumns(
                isTablet = true,
                availableWidthPx = 1000,
                columnGapPx = 32,
                maxLineWidthPx = 490,
                sectionCount = 3,
                totalLineCount = 14
            )
        )
    }

    @Test
    fun `splitSectionsIntoTwoColumns balances sections preserving reading order`() {
        val sections = listOf(
            SongSection("c1", isChorus = true, lyrics = "", chordedLyrics = "1\n2\n3\n4\n5\n6"),
            SongSection("v1", isChorus = false, lyrics = "", chordedLyrics = "1\n2\n3\n4"),
            SongSection("v2", isChorus = false, lyrics = "", chordedLyrics = "1\n2\n3\n4")
        )

        val (left, right) = PresentationLayoutHelper.splitSectionsIntoTwoColumns(sections)

        assertEquals(listOf("c1"), left.map { it.id })
        assertEquals(listOf("v1", "v2"), right.map { it.id })
    }

    @Test
    fun `splitSectionsIntoTwoColumns splits single long section in half`() {
        val longSection = SongSection(
            id = "long",
            isChorus = false,
            lyrics = "",
            chordedLyrics = "L1\nL2\nL3\nL4\nL5\nL6"
        )

        val (left, right) = PresentationLayoutHelper.splitSectionsIntoTwoColumns(listOf(longSection))

        assertEquals(1, left.size)
        assertEquals(1, right.size)
        assertEquals("L1\nL2\nL3", left.first().chordedLyrics)
        assertEquals("L4\nL5\nL6", right.first().chordedLyrics)
    }
}
