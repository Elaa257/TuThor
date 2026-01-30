package de.thm.mni.tuthor.user.userProfile

import de.thm.mni.tuthor.auth.AuthenticatedUser
import de.thm.mni.tuthor.course.toResponseDTO
import de.thm.mni.tuthor.helpers.IdNotFoundException
import de.thm.mni.tuthor.sessions.SessionRepo
import de.thm.mni.tuthor.sessions.models.SessionResponseDTO
import de.thm.mni.tuthor.sessions.toResponseDTO
import de.thm.mni.tuthor.skills.toResponseDTO
import de.thm.mni.tuthor.user.basic.IUserRepo
import de.thm.mni.tuthor.user.basic.UserRepo
import de.thm.mni.tuthor.user.basic.models.UserDomain
import de.thm.mni.tuthor.user.basic.toResponseDTO


class UserProfileService(
    private val userRepo: IUserRepo = UserRepo(),
    private val sessionRepo: SessionRepo = SessionRepo()
) {

    fun getUserProfile(userId: Int): UserProfileResponseDTO {
        val user = requireUserById(userId)
        return user.toProfileResponseDTO()
    }

    fun getAllCourses(userId: Int) =
        requireUserById(userId)
            .courses
            .map { it.toResponseDTO() }

    fun getAllSkills(userId: Int) =
        requireUserById(userId)
            .skills
            .map { it.toResponseDTO() }


    fun syncUserSkills(userId: Int, skillIds: List<Int>): UserProfileResponseDTO {
        userRepo.syncUserSkills(userId, skillIds)
        return getUserProfile(userId)
    }

    fun syncUserCourses(userId: Int, courseIds: List<Int>): UserProfileResponseDTO {
        userRepo.syncUserCourses(userId, courseIds)
        return getUserProfile(userId)
    }

    fun getByFilters(
        filters: UserProfileFilterDTO,
        query: String?,
        user: AuthenticatedUser
    ): List<UserProfileResponseDTO> {
        return userRepo
            .getFilteredUsers(filters, query, user)
            .map { it.toProfileResponseDTO() }
    }

    fun getFreeSessions(userId: Int): List<SessionResponseDTO> {
        return sessionRepo.getFreeForUser(userId).map{it.toResponseDTO()}
    }

    private fun requireUserById(id: Int): UserDomain {
        return userRepo.getById(id)
            ?: throw IdNotFoundException(id, "User")
    }
}



fun UserDomain.toProfileResponseDTO() : UserProfileResponseDTO {
        return UserProfileResponseDTO(
            user = this.toResponseDTO(),
            skills = skills.map{it.toResponseDTO()},
            courses = courses.map{it.toResponseDTO() },
            profilePic = profilePicturePath
        )
    }

