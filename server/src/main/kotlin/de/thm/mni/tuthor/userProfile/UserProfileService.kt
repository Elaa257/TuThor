package de.thm.mni.tuthor.userProfile

import de.thm.mni.tuthor.auth.AuthenticatedUser
import de.thm.mni.tuthor.helpers.IdNotFoundException
import de.thm.mni.tuthor.user.User
import de.thm.mni.tuthor.user.UserRepo
import org.jetbrains.exposed.v1.dao.load
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

class UserProfileService(val repository : UserRepo){
    fun getUserProfile(userId : Int): UserProfileResponseDTO {
        return transaction {
            val user = requireUserbyId(userId).load(User::skills,User::courses).toProfileResponseDTO()

            return@transaction user
        }
    }
    fun getAllCourses(id : Int) =transaction{ requireUserbyId(id).courses.map{it.toResponseDTO()}}
    fun getAllSkills(id : Int) =transaction{ requireUserbyId(id).skills.map{it.toResponseDTO()}}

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
    fun User.matchesQuery(query: String?): Boolean {
        if (query.isNullOrBlank()) return true

        val q = query.lowercase()
        skills.forEach {if(it.name.lowercase().contains(q)) return true}
        courses.forEach {if(it.name.lowercase().contains(q)) return true}
        return name.lowercase().contains(q)
    }
    private fun requireUserbyId(id : Int) : User{
            return repository.getById(id) ?: throw IdNotFoundException(id, "User")
    }
}