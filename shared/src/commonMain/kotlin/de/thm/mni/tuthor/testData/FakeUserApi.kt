package de.thm.mni.tuthor.testData

import de.thm.mni.tuthor.api.UserApi
import de.thm.mni.tuthor.types.User
import kotlinx.coroutines.delay

class FakeUserApi : UserApi {

    private val allUsers = listOf(
        User(1),
        User(2, commonSkills = listOf("Schreiben")),
        User(3),
        User(4),
        User(5),
        User(6),
        User(7),
        User(8),
        User(9),
        User(10),
        User(11),
        User(12),
    )

    override suspend fun searchUsers(
        query: String?,
        page: Int,
        size: Int
    ): List<User> {
        delay(500)

        val filtered = query
            ?.takeIf { it.isNotBlank() }
            ?.let { q ->
                allUsers.filter { user ->
                    user.commonSkills.any { skill ->
                        skill.contains(q, ignoreCase = true)
                    }
                }
            }
            ?: allUsers

        val fromIndex = page * size
        val toIndex = minOf(fromIndex + size, filtered.size)

        if (fromIndex >= filtered.size) return emptyList()

        return filtered.subList(fromIndex, toIndex)
    }
}
