package de.thm.mni.tuthor.testData

import de.thm.mni.tuthor.api.UserApi
import de.thm.mni.tuthor.dto.CreateUserDTO
import de.thm.mni.tuthor.dto.SessionResponseDTO
import de.thm.mni.tuthor.dto.UpdateUserDTO
import de.thm.mni.tuthor.dto.UserDTO
import de.thm.mni.tuthor.dto.UserProfileDTO
import de.thm.mni.tuthor.dto.UserProfileFilterDTO
import de.thm.mni.tuthor.types.FieldOfStudy
import de.thm.mni.tuthor.types.University
import kotlinx.coroutines.delay

class FakeUserApi : UserApi {

    private var testUser = UserDTO(
        id = 1,
        name = "Max Mustermann",
        email = "max@example.com",
        university = University(1, "THM"),
        fieldOfStudy = FieldOfStudy(1, "Informatik"),
        hourlyRate = 20
    )

    private var allUsers = (1..12).map { id ->
        testUser.copy(id = id)
    }

    override suspend fun getCurrentUser(): UserProfileDTO? {
        TODO("Not yet implemented")
    }

    override suspend fun getUser(id: Int): UserProfileDTO? {
        TODO("Not yet implemented")
    }

    override suspend fun searchUsers(
        query: String?, filters: UserProfileFilterDTO
    ): List<UserProfileDTO> {
        delay(500)
        TODO("Not yet implemented")
    }

    override suspend fun createUser(request: CreateUserDTO): UserProfileDTO {
        TODO("Not yet implemented")
    }

    override suspend fun updateUser(request: UpdateUserDTO): UserDTO? {
        TODO("Not yet implemented")
    }

    override suspend fun patchUserSkills(
        userId: Int,
        skills: List<Int>
    ): UserProfileDTO? {
        TODO("Not yet implemented")
    }

    override suspend fun patchUserCourses(
        userId: Int,
        courses: List<Int>
    ): UserProfileDTO? {
        TODO("Not yet implemented")
    }

    override suspend fun deleteUser(id: Int): Boolean {
        TODO("Not yet implemented")
    }

    override suspend fun getFreeSessions(userId: Int): List<SessionResponseDTO> {
        TODO("Not yet implemented")
    }
}