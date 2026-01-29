package de.thm.mni.tuthor.userProfile

import de.thm.mni.tuthor.auth.AuthenticatedUser
import de.thm.mni.tuthor.course.toDomain
import de.thm.mni.tuthor.course.toResponseDTO
import de.thm.mni.tuthor.helpers.IdNotFoundException
import de.thm.mni.tuthor.sessions.SessionRepo
import de.thm.mni.tuthor.sessions.SessionResponseDTO

import de.thm.mni.tuthor.sessions.SessionService
import de.thm.mni.tuthor.sessions.Sessions.userId
import de.thm.mni.tuthor.skills.toDomain
import de.thm.mni.tuthor.skills.toResponseDTO
import de.thm.mni.tuthor.user.User
import de.thm.mni.tuthor.user.UserRepo
import org.jetbrains.exposed.v1.dao.load
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

class UserProfileService(val repository : UserRepo, val sessionRepo : SessionRepo = SessionRepo()) {
    fun getUserProfile(userId : Int): UserProfileResponseDTO {
        return transaction {
            val user = requireUserById(userId).load(User::skills,User::courses).toProfileResponseDTO()

            return@transaction user
        }
    }
    fun getAllCourses(id : Int) =transaction{ requireUserById(id).courses.map{it.toDomain().toResponseDTO()}}
    fun getAllSkills(id : Int) =transaction{ requireUserById(id).skills.map{it.toDomain().toResponseDTO()}}

    fun deleteUser(id : Int){
        repository.delete(id)
    }

    fun syncUserSkills(userId: Int, skillsToSync: List<Int>) : UserProfileResponseDTO {
        transaction{
            repository.syncUserSkills(userId, skillsToSync)
        }
        return getUserProfile(userId)}
    fun syncUserCourses(userId: Int, courses : List<Int>) : UserProfileResponseDTO {
        transaction {
            repository.syncUserCourses(userId, courses)
        }
        return getUserProfile(userId)
    }

    fun getByFilters(filters: UserProfileFilterDTO, query: String?, user : AuthenticatedUser) = transaction { //TODO query search
     repository.getFilteredUsers(filters, query, user).map{ it -> it.toProfileResponseDTO()}
    }

    fun getFreeSessions(userId : Int) : List<SessionResponseDTO> = transaction {
        sessionRepo.getFreeForUser(userId)
    }

    private fun requireUserById(id : Int) : User{
            return repository.getById(id) ?: throw IdNotFoundException(id, "User")
    }

}