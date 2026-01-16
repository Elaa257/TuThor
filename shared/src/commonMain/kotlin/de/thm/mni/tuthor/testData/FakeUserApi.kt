package de.thm.mni.tuthor.testData

import de.thm.mni.tuthor.api.UserApi
import de.thm.mni.tuthor.types.User
import kotlinx.coroutines.delay
import kotlin.Int

class FakeUserApi : UserApi {

    private val testUser = User(
        id = 1,
        name = "Max Mustermann",
        fieldOfStudy = "Master Informatik",
        university = "Technische Hochschule Mittelhessen",
        stars = 4.0f,/*TODO:remove*/
        numberOfReviews = 15,
        payPerHour = 20,
        commonSkills = listOf("Mathematik", "LaTex"),
        modules = listOf("LA", "Datenbanken")
    )

    private val allUsers = (1..12).map { id ->
        testUser.copy(id = id)
    }

    override suspend fun getCurrentUser(): User {
        return testUser
    }

    override suspend fun getUser(id: Int): User {
        return testUser
    }

    override suspend fun updateUser() {
        TODO("Not yet implemented")
    }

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
