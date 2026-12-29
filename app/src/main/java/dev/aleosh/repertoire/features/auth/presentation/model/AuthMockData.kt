package dev.aleosh.repertoire.features.auth.presentation.model

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import kotlin.math.abs

@Immutable
data class UserAccount(
    val id: String,
    val nickname: String,
    val hash: String,
    val initials: String,
    val avatarColor: Color,
    val avatarUri: String? = null
)

object AuthHelpers {
    private const val HEX_CHARS = "0123456789ABCDEF"

    fun generateHashFromSeed(seed: String): String {
        val normalized = seed.trim().ifEmpty { "RepertoireUser" }
        var state = 0x5A17C3L
        for (ch in normalized) {
            state = ((state * 31L) xor ch.code.toLong()) and 0xFFFFFFFFL
        }
        val chars = CharArray(8) { index ->
            val shift = (7 - index) * 4
            val nibble = ((state ushr shift) and 0xFL).toInt()
            HEX_CHARS[abs(nibble) % HEX_CHARS.length]
        }
        return "#${chars.concatToString(0, 4)}-${chars.concatToString(4, 8)}"
    }

    fun initialsFromNickname(nickname: String): String {
        val parts = nickname
            .trim()
            .split(Regex("[\\s_.-]+"))
            .filter { it.isNotBlank() }
        return when {
            parts.isEmpty() -> "US"
            parts.size == 1 -> parts.first().take(2).uppercase()
            else -> "${parts[0].first().uppercaseChar()}${parts[1].first().uppercaseChar()}"
        }
    }
}

object AuthMockData {
    val avatarPalette: List<Color> = listOf(
        Color(0xFF2C131A),
        Color(0xFF1F2633),
        Color(0xFF2D1B30),
        Color(0xFF1D2A28),
        Color(0xFF2B241D)
    )

    val savedAccounts: List<UserAccount> = listOf(
        UserAccount(
            id = "acc_alexis",
            nickname = "Alexis Guzmán",
            hash = "#7F3A-92C4",
            initials = "AG",
            avatarColor = Color(0xFF2C131A)
        ),
        UserAccount(
            id = "acc_ensayo",
            nickname = "Alexis_Ensayo",
            hash = "#3C84-19F1",
            initials = "AE",
            avatarColor = Color(0xFF1F2633)
        ),
        UserAccount(
            id = "acc_director",
            nickname = "Director_Coro",
            hash = "#9B12-40E8",
            initials = "DC",
            avatarColor = Color(0xFF2D1B30)
        )
    )
}
