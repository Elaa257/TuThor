package de.thm.mni.tuthor.user

import de.thm.mni.tuthor.auth.AuthenticatedUser
import de.thm.mni.tuthor.course.models.Courses
import de.thm.mni.tuthor.fieldOfStudy.FieldOfStudy
import de.thm.mni.tuthor.helpers.IdNotFoundException
import de.thm.mni.tuthor.helpers.Repository
import de.thm.mni.tuthor.junctionTables.UserCourses
import de.thm.mni.tuthor.junctionTables.UserSkills
import de.thm.mni.tuthor.skills.models.Skills
import de.thm.mni.tuthor.university.models.University
import de.thm.mni.tuthor.userProfile.UserProfileFilterDTO
import org.jetbrains.exposed.v1.core.Op
import org.jetbrains.exposed.v1.core.SortOrder
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.inList
import org.jetbrains.exposed.v1.core.inSubQuery
import org.jetbrains.exposed.v1.core.lessEq
import org.jetbrains.exposed.v1.core.like
import org.jetbrains.exposed.v1.core.lowerCase
import org.jetbrains.exposed.v1.core.neq
import org.jetbrains.exposed.v1.core.or
import org.jetbrains.exposed.v1.jdbc.batchInsert
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.select
import org.jetbrains.exposed.v1.jdbc.transactions.transaction


class UserRepo : Repository<User> {
    override val entityClass = User
    override  val entityName: String = "User"

    override fun getById(id: Int): User? {
        val user =User.findById(id)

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
            it.hourlyRate = dto.hourlyRate?: it.hourlyRate
            it.hasProfilePicture = dto.profilePicture ?: it.hasProfilePicture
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
    fun getFilteredUsers(filters : UserProfileFilterDTO, query : String?, user : AuthenticatedUser) : List<User> {
        var condition: Op<Boolean> = Op.TRUE
        if (!query.isNullOrBlank()) {
            val search = "%${query.lowercase()}%"

            // 1. Matches user name
            val nameMatch = Users.name.lowerCase() like search

            // 2. Matches a skill name
            val skillMatch = Users.id inSubQuery (
                    (UserSkills innerJoin Skills)
                        .select(UserSkills.user)
                        .where { Skills.name.lowerCase() like search }
                    )

            // 3. Matches a course name
            val courseMatch = Users.id inSubQuery (
                    (UserCourses innerJoin Courses)
                        .select(UserCourses.user)
                        .where { Courses.name.lowerCase() like search }
                    )

            // Combine with OR: "Name match OR Skill match OR Course match"
            condition = condition and (nameMatch or skillMatch or courseMatch)
        }
        filters.universities?.let {
            condition = condition and (Users.university inList it)

        }
        filters.hourlyRate?.let {
            condition = condition and (Users.hourlyRate lessEq it)
        }
        filters.fieldsOfStudy?.let {
            condition = condition and (Users.fieldOfStudy inList it)
        }
        // Updated Skills Filter
        var skillFilter: Op<Boolean> = Op.FALSE
        filters.skills?.let { skillIds ->
            skillFilter = (Users.id inSubQuery (
                    UserSkills
                        .select(UserSkills.user) // Put the column directly here!
                        .where { UserSkills.skill inList skillIds }
                    ))
        }

        var courseFilter: Op<Boolean> = Op.FALSE
        // Updated Courses Filter
        filters.courses?.let { courseIds ->
            courseFilter = (Users.id inSubQuery (
                    UserCourses
                        .select(UserCourses.user) // Put the column directly here!
                        .where { UserCourses.course inList courseIds }
                    ))
        }
        if (filters.courses == null && filters.skills == null) {
            skillFilter = Op.TRUE
            courseFilter = Op.TRUE
        }

        val notSelfCondition = Users.id neq user.id
        condition = condition and notSelfCondition
        condition = condition and (skillFilter or courseFilter)

        return User.find { condition}.toList()
    }

}