package de.thm.mni.tuthor.testData

/*
class FakeUserApi : UserApi {

    private var testUser = UserDTO(
        id = 1,
        name = "Max Mustermann",
        email = "max@example.com",
        password = "secret",
        university = 1,
        fieldOfStudy = 1,
        moduleIds = listOf(1, 2),
        skillIds = listOf(1, 2),
        hourlyRate = 20,
        profileImageUrl = null
    )

    private var allUsers = (1..12).map { id ->
        testUser.copy(id = id)
    }

    override suspend fun getCurrentUser(): UserDTO {
        return testUser
    }

    override suspend fun getUser(id: Int): UserDTO {
        return testUser
    }

    /*
    override suspend fun updateUser(userDTO: UserDTO): UserDTO {
        testUser = userDTO
        allUsers = (1..12).map { id ->
            testUser.copy(id = id)}
        delay(500)
        return testUser
    }*/

    override suspend fun searchUsers(
        query: String?,
        page: Int,
        size: Int,
        filters: UserProfileFilterDTO?
    ): List<UserDTO> {
        delay(500)

        val filtered = query
            ?.takeIf { it.isNotBlank() }
            ?.let { q ->
                allUsers.shuffled().take(4)
            }
            ?: allUsers

        val fromIndex = page * size
        val toIndex = minOf(fromIndex + size, filtered.size)

        if (fromIndex >= filtered.size) return emptyList()

        return filtered.subList(fromIndex, toIndex)
    }

    override suspend fun createUser(request: CreateUserDTO): UserDTO {
        TODO("Not yet implemented")
    }

    override suspend fun updateUser(request: UpdateUserDTO): UserDTO? {
        TODO("Not yet implemented")
    }

    override suspend fun patchUserSkills(
        userId: Int,
        skills: List<Int>
    ): UserDTO? {
        TODO("Not yet implemented")
    }

    override suspend fun patchUserCourses(
        userId: Int,
        courses: List<Int>
    ): UserDTO? {
        TODO("Not yet implemented")
    }

    override suspend fun deleteUser(id: Int): Boolean {
        TODO("Not yet implemented")
    }
}
*/