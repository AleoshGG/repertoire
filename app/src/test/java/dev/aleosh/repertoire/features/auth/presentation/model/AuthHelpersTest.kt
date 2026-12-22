package dev.aleosh.repertoire.features.auth.presentation.model

import dev.aleosh.repertoire.features.profiles.presentation.model.ProfileMockData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthHelpersTest {

    @Test
    fun `generateHashFromSeed returns deterministic formatted hash`() {
        val hash1 = AuthHelpers.generateHashFromSeed("AlexisGuzman")
        val hash2 = AuthHelpers.generateHashFromSeed("AlexisGuzman")

        assertEquals(hash1, hash2)
        assertTrue(hash1.matches(Regex("^#[0-9A-F]{4}-[0-9A-F]{4}$")))
    }

    @Test
    fun `initialsFromNickname handles single, multi-word, and underscored names`() {
        assertEquals("AL", AuthHelpers.initialsFromNickname("Alexis"))
        assertEquals("AE", AuthHelpers.initialsFromNickname("Alexis_Ensayo"))
        assertEquals("AG", AuthHelpers.initialsFromNickname("Alexis Guzmán"))
        assertEquals("US", AuthHelpers.initialsFromNickname("   "))
    }

    @Test
    fun `defaultGroup separates admins and regular members cleanly`() {
        val group = ProfileMockData.defaultGroup

        assertEquals(7, group.members.size)
        assertEquals(2, group.admins.size)
        assertEquals(5, group.regularMembers.size)
        assertTrue(group.admins.all { it.isAdmin })
        assertTrue(group.regularMembers.none { it.isAdmin })
    }
}
