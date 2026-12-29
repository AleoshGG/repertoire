package dev.aleosh.repertoire.features.profiles.presentation.model

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
data class GroupMember(
    val id: String,
    val name: String,
    val hash: String,
    val initials: String,
    val avatarColor: Color,
    val isAdmin: Boolean,
    val avatarUri: String? = null
)

@Immutable
data class GroupProfile(
    val id: String,
    val name: String,
    val inviteCode: String,
    val members: List<GroupMember>,
    val avatarUri: String? = null
) {
    val admins: List<GroupMember>
        get() = members.filter { it.isAdmin }

    val regularMembers: List<GroupMember>
        get() = members.filterNot { it.isAdmin }
}

object ProfileMockData {
    val defaultGroup: GroupProfile = GroupProfile(
        id = "group_san_jose",
        name = "Coro San José",
        inviteCode = "CORO-SANJOSE-42",
        members = listOf(
            GroupMember(
                id = "m_1",
                name = "Alexis Guzmán",
                hash = "#7F3A-92C4",
                initials = "AG",
                avatarColor = Color(0xFF2C131A),
                isAdmin = true
            ),
            GroupMember(
                id = "m_2",
                name = "María Fernanda",
                hash = "#4B2E-11D8",
                initials = "MF",
                avatarColor = Color(0xFF2D1B30),
                isAdmin = true
            ),
            GroupMember(
                id = "m_3",
                name = "Carlos Méndez",
                hash = "#9C14-58A2",
                initials = "CM",
                avatarColor = Color(0xFF1F2633),
                isAdmin = false
            ),
            GroupMember(
                id = "m_4",
                name = "Sofía Ramírez",
                hash = "#2E7B-63F0",
                initials = "SR",
                avatarColor = Color(0xFF2A1F2D),
                isAdmin = false
            ),
            GroupMember(
                id = "m_5",
                name = "Diego Herrera",
                hash = "#8A41-09E5",
                initials = "DH",
                avatarColor = Color(0xFF1D2A28),
                isAdmin = false
            ),
            GroupMember(
                id = "m_6",
                name = "Valeria Cruz",
                hash = "#5D90-74B1",
                initials = "VC",
                avatarColor = Color(0xFF2B241D),
                isAdmin = false
            ),
            GroupMember(
                id = "m_7",
                name = "Mateo López",
                hash = "#1F63-88C9",
                initials = "ML",
                avatarColor = Color(0xFF242230),
                isAdmin = false
            )
        )
    )
}
