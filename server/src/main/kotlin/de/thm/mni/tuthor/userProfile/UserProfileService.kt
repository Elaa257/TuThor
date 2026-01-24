package de.thm.mni.tuthor.userProfile

import de.thm.mni.tuthor.user.User
import de.thm.mni.tuthor.user.UserRepo
import org.jetbrains.exposed.v1.dao.load
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

class UserProfileService(val repository : UserRepo){
    fun getUserProfile(userId : Int): UserProfileResponseDTO {
        return transaction {
            val user = repository.getById(userId).load(User::skills,User::courses).toProfileResponseDTO()

            return@transaction user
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

    fun getByFilters(filters: UserProfileFilterDTO) = transaction { //TODO query search
        repository.getAll().map{it.load(User::skills, User::courses, User::university)}.filter{
            (filters.skills ?: filters.hourlyRate ?: filters.modules ?: filters.universities ?: filters.fieldsOfStudy )?: return@filter true
           if(filters.skills != null) {
               for (skill in it.skills) if(filters.skills.contains(skill.id.value)) return@filter true //doesn't try to filter if all are null
           }
            if(filters.modules != null){
                for(course in it.courses) if(filters.modules.contains(course.id.value)) return@filter true

            }
            if(filters.universities != null){
                if(filters.universities.contains(it.university.id.value)) return@filter true
            }
            if(filters.fieldsOfStudy != null){
                if(filters.fieldsOfStudy.contains(it.fieldOfStudy.id.value)) return@filter true
            }
            if(filters.hourlyRate != null && filters.hourlyRate > (it.hourlyRate ?: Integer.MAX_VALUE)) return@filter true
            return@filter false
        }.map{it.toProfileResponseDTO()}

    }
}