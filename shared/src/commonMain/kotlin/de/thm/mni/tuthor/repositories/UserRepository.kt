package de.thm.mni.tuthor.repositories

import de.thm.mni.tuthor.dto.CreateUserDTO
import de.thm.mni.tuthor.types.SessionsByDate
import de.thm.mni.tuthor.types.TuThorFilter
import de.thm.mni.tuthor.types.User

/**
 * Base interface for user repository operations
 *
 * Needed due to use of pager
 */
interface UserRepository {
    suspend fun searchUsers(query: String?, filter: TuThorFilter?): Any

    suspend fun getCurrentUser(): User

    suspend fun getUser(id: Int): User

    suspend fun updateUser(user: User, hasNewImage: Boolean?): User

    suspend fun createUser(createUserDTO: CreateUserDTO): User

    suspend fun patchUserSkills(userId: Int, skills: List<Int>): User?

    suspend fun patchUserCourses(userId: Int, courses: List<Int>): User?

    suspend fun getFreeSessions(userId: Int): SessionsByDate
}