package dev.aleosh.repertoire.features.songs.presentation.components

import org.junit.Assert.assertEquals
import org.junit.Test

class RehearsalStateHelperTest {

    @Test
    fun `computeTransposedKey shifts major and minor keys correctly`() {
        assertEquals("G", RehearsalStateHelper.computeTransposedKey("G", 0))
        assertEquals("A", RehearsalStateHelper.computeTransposedKey("G", 2))
        assertEquals("F", RehearsalStateHelper.computeTransposedKey("G", -2))
        assertEquals("F#m", RehearsalStateHelper.computeTransposedKey("Em", 2))
    }

    @Test
    fun `stepSemitone wraps back to zero past eleven semitones`() {
        assertEquals(1, RehearsalStateHelper.stepSemitone(0, 1))
        assertEquals(0, RehearsalStateHelper.stepSemitone(11, 1))
        assertEquals(0, RehearsalStateHelper.stepSemitone(-11, -1))
    }

    @Test
    fun `clampBpm enforces safe tempo bounds`() {
        assertEquals(RehearsalStateHelper.MIN_BPM, RehearsalStateHelper.clampBpm(10))
        assertEquals(RehearsalStateHelper.MAX_BPM, RehearsalStateHelper.clampBpm(300))
        assertEquals(96, RehearsalStateHelper.clampBpm(96))
    }

    @Test
    fun `extractBaseKeyFromSections reads first valid chord root`() {
        assertEquals("Em", RehearsalStateHelper.extractBaseKeyFromSections("[Em]Señor ten [D]piedad"))
        assertEquals("G", RehearsalStateHelper.extractBaseKeyFromSections("Sin acordes aún"))
    }
}
