package de.thm.mni.tuthor.repos

import android.util.Log
import androidx.paging.Pager
import androidx.paging.PagingConfig
import de.thm.mni.tuthor.api.UserApi
import de.thm.mni.tuthor.dto.CreateUserDTO
import de.thm.mni.tuthor.dto.SessionsByDate
import de.thm.mni.tuthor.dto.UpdateUserDTO
import de.thm.mni.tuthor.dto.toUser
import de.thm.mni.tuthor.pager.UserPagingSource
import de.thm.mni.tuthor.repositories.UserRepository
import de.thm.mni.tuthor.types.TuThorFilter
import de.thm.mni.tuthor.types.User

/**
 * Repository implementation for user-related API operations.
 *
 * @property api The underlying [UserApi] service for HTTP communication
 * @see UserRepository Base interface for user repository operations
 */
class UserRepositoryImpl(
    private val api: UserApi
) : UserRepository {

    override suspend fun searchUsers(query: String?, filter: TuThorFilter?): Pager<Int, User> {
        return Pager(
            config = PagingConfig(
                pageSize = 10,
                enablePlaceholders = false
            ),
            pagingSourceFactory = {
                UserPagingSource(
                    api = api,
                    query = query,
                    filter = filter)
            }
        )
    }

    override suspend fun getCurrentUser(): User {
        val dto = api.getCurrentUser()
            ?: throw IllegalStateException("Current user could not be loaded")
        return dto.toUser()
    }

    override suspend fun getUser(id: Int): User {
        val dto = api.getUser(id)
            ?: throw IllegalStateException("User with id $id could not be loaded")
        return dto.toUser()
    }

    override suspend fun getFreeSessions(userId: Int): SessionsByDate {
        val sessionList = api.getFreeSessions(userId)
        Log.d("sessions", "$sessionList")
        return sessionList.groupBy { it.date }
            .toSortedMap()
    }

    override suspend fun updateUser(user: User, hasNewImage: Boolean?): User {
        try {
            val dto = UpdateUserDTO(
                id = user.id,
                name = user.name,
                university = user.university.id,
                fieldOfStudy = user.fieldOfStudy.id,
                hourlyRate = user.payPerHour,
                profilePicture = hasNewImage
            )

            api.updateUser(dto)
                ?: throw IllegalStateException("User with id ${user.id} could not be updated")

            api.patchUserSkills(user.id, user.commonSkills.map { it.id })
                ?: throw IllegalStateException("Skills for user with id ${user.id} could not be updated")

            val updatedUserDTO = api.patchUserCourses(user.id, user.modules.map { it.id })
                ?: throw IllegalStateException("Modules for user with id ${user.id} could not be updated")

            return updatedUserDTO.toUser()

        } catch (e: Exception) {
            throw IllegalStateException("updateUser failed: ${e.message}")
        }
    }

    override suspend fun createUser(createUserDTO: CreateUserDTO): User {
        val dto = api.createUser(createUserDTO)

        return dto.toUser()
    }

    override suspend fun patchUserSkills(
        userId: Int,
        skills: List<Int>
    ): User? {
        val dto = api.patchUserSkills(userId, skills)
        return dto?.toUser()
    }

    override suspend fun patchUserCourses(
        userId: Int,
        courses: List<Int>
    ): User? {
        val dto = api.patchUserCourses(userId, courses)
        return dto?.toUser()
    }
}