package de.thm.mni.tuthor.api

import de.thm.mni.tuthor.dto.UserDTO

interface UserApi {

    suspend fun getCurrentUser(): UserDTO

    suspend fun updateUser(userDTO: UserDTO): UserDTO

    suspend fun getUser(id: Int): UserDTO
    suspend fun searchUsers(
        query: String?,
        page: Int,
        size: Int
    ): List<UserDTO>
}
