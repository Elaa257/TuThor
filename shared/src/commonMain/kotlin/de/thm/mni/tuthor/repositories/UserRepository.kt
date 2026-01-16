package de.thm.mni.tuthor.repositories

interface UserRepository {
    suspend fun searchUsers(query: String?): Any
}