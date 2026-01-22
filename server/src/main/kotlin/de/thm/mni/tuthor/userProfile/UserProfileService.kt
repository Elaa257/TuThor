package de.thm.mni.tuthor.userProfile

import de.thm.mni.tuthor.user.User
import de.thm.mni.tuthor.user.UserRepo
import org.jetbrains.exposed.v1.dao.load
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

class UserProfileService(val repository : UserRepo){
    fun getUserProfile(userId : Int): UserProfileResponseDTO {
        return transaction {
            val user = repository.getById(userId).load(User::skills,User::courses)
            println("got the user")
            val coursesDTO = user.courses.map { course -> course.toResponseDTO()}
            println("got the courses")
            val skillsDTO = user.skills.map { skill -> skill.toResponseDTO()}
            println("printed")
            val responseDTO = UserProfileResponseDTO(user = user.toResponseDTO(),
                skills = skillsDTO,
                courses = coursesDTO )
            println("$responseDTO was created")
            return@transaction responseDTO
        }
    }
    fun getAllCourses(id : Int) =transaction{ repository.getById(id).courses.map{it.toResponseDTO()}}
    fun getAllSkills(id : Int) =transaction{ repository.getById(id).skills.map{it.toResponseDTO()}}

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
}