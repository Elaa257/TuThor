package de.thm.mni.tuthor.user

import de.thm.mni.tuthor.fieldOfStudy.FieldOfStudy
import de.thm.mni.tuthor.helpers.IdNotFoundException
import de.thm.mni.tuthor.helpers.Repository
import de.thm.mni.tuthor.junctionTables.UserCourses
import de.thm.mni.tuthor.junctionTables.UserSkills
import de.thm.mni.tuthor.university.University
import org.jetbrains.exposed.v1.core.SortOrder
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.like
import org.jetbrains.exposed.v1.core.lowerCase
import org.jetbrains.exposed.v1.jdbc.batchInsert
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.transactions.transaction


class UserRepo : Repository<User>{
    override val entityClass = User
    override val entityName: String = "User"

    override fun getById(id: Int): User {
        val user =User.find { Users.id eq id }.singleOrNull() ?: throw IdNotFoundException(id)
        for (skill in user.skills) {
            println(skill)
        }
        return user
        }
    fun create(dto : UserCreateDTO): User {
        return User.new {
            name = dto.name
            university = University[dto.university]

            email = dto.email
            passwordHash = dto.password
            fieldOfStudy = FieldOfStudy[dto.fieldOfStudy]
         }
    }


    fun findByName(name : String) : List<User>{
        return transaction { User.find { Users.name.lowerCase() like "%$name%".lowercase() }
            .orderBy(Users.id to SortOrder.ASC)
            .toList() }
    }

    fun update(dto: UserUpdateDTO): User {


        return transaction{ User.findByIdAndUpdate(dto.id) {
            it.name = dto.name ?: it.name
            it.university= if(dto.university != null) University.findById(dto.university)?:
            throw IdNotFoundException(dto.university, "University")
            else it.university
            it.fieldOfStudy =if(dto.fieldOfStudy != null) FieldOfStudy[dto.fieldOfStudy] else it.fieldOfStudy
        } ?: throw IdNotFoundException(dto.id, entityName)
        }
    }


    fun syncUserSkills(userId: Int, newSkillIds: List<Int>) {
        val userEntity = User.findById(userId) ?: throw IdNotFoundException(userId, entityName)
        // 1. Clear existing
        UserSkills.deleteWhere { UserSkills.user eq userId }
        // 2. Add new batch
        UserSkills.batchInsert(newSkillIds) {id ->
            this[UserSkills.user] = userId
            this[UserSkills.skill] = id}
    }
    fun syncUserCourses(userId: Int, newCourseIds: List<Int>) {
        UserCourses.deleteWhere { UserCourses.user eq userId }
        UserCourses.batchInsert(newCourseIds) { id ->
            this[UserCourses.course] = id
            this[UserCourses.user]= userId


        }
    }

}