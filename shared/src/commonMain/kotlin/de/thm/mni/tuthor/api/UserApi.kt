package de.thm.mni.tuthor.api

import de.thm.mni.tuthor.dto.CreateUserDTO
import de.thm.mni.tuthor.dto.UpdateUserDTO
import de.thm.mni.tuthor.dto.UserDTO

interface UserApi {

    suspend fun getCurrentUser(): UserDTO

    suspend fun getUser(id: Int): UserDTO?
    suspend fun searchUsers(
        query: String?,
        page: Int,
        size: Int
    ): List<UserDTO>
    suspend fun createUser(request: CreateUserDTO): UserDTO
    suspend fun updateUser(request: UpdateUserDTO): UserDTO?

    suspend fun deleteUser(id: Int): Boolean
}

