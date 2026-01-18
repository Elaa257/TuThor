package de.thm.mni.tuthor.repositories

import de.thm.mni.tuthor.types.User

interface UserRepository {
    suspend fun searchUsers(query: String?): Any

    suspend fun getCurrentUser(): User

    suspend fun getUser(id: Int): User

    suspend fun updateUser(user: User): User
}