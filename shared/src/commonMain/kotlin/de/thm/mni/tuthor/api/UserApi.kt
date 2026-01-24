package de.thm.mni.tuthor.api

import de.thm.mni.tuthor.dto.CreateUserDTO
import de.thm.mni.tuthor.dto.UpdateUserDTO
import de.thm.mni.tuthor.dto.UserDTO
import de.thm.mni.tuthor.dto.UserProfileDTO
import de.thm.mni.tuthor.dto.UserProfileFilterDTO

interface UserApi {

    suspend fun getCurrentUser(): UserProfileDTO?

    suspend fun getUser(id: Int): UserProfileDTO?
    suspend fun searchUsers(
        query: String?,
        page: Int,
        size: Int,
        filters: UserProfileFilterDTO?
    ): List<UserProfileDTO>?
    suspend fun createUser(request: CreateUserDTO): UserProfileDTO
    suspend fun updateUser(request: UpdateUserDTO): UserDTO?

    suspend fun patchUserSkills(userId: Int, skills: List<Int>): UserProfileDTO?

    suspend fun patchUserCourses(userId: Int, courses: List<Int>): UserProfileDTO?

    suspend fun deleteUser(id: Int): Boolean
}

