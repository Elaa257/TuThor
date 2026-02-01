package de.thm.mni.tuthor.user.basic

import de.thm.mni.tuthor.auth.AuthenticatedUser
import de.thm.mni.tuthor.course.models.Course
import de.thm.mni.tuthor.course.models.Courses
import de.thm.mni.tuthor.course.toDomain
import de.thm.mni.tuthor.fieldOfStudy.models.FieldOfStudy
import de.thm.mni.tuthor.fieldOfStudy.toDomain
import de.thm.mni.tuthor.helpers.HashingUtils
import de.thm.mni.tuthor.helpers.IdNotFoundException
import de.thm.mni.tuthor.junctionTables.UserCourses
import de.thm.mni.tuthor.junctionTables.UserSkills
import de.thm.mni.tuthor.skills.models.Skill
import de.thm.mni.tuthor.skills.models.Skills
import de.thm.mni.tuthor.skills.toDomain
import de.thm.mni.tuthor.university.models.University
import de.thm.mni.tuthor.university.toDomain
import de.thm.mni.tuthor.user.basic.models.User
import de.thm.mni.tuthor.user.basic.models.UserCreateDTO
import de.thm.mni.tuthor.user.basic.models.UserDomain
import de.thm.mni.tuthor.user.basic.models.UserLoginDomain
import de.thm.mni.tuthor.user.basic.models.UserUpdateDTO
import de.thm.mni.tuthor.user.basic.models.Users
import de.thm.mni.tuthor.user.userProfile.UserProfileFilterDTO
import org.jetbrains.exposed.v1.core.*
import org.jetbrains.exposed.v1.jdbc.batchInsert
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.select
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

interface IUserRepo {
    fun create(dto: UserCreateDTO): UserDomain
    fun getById(id: Int): UserDomain?
    fun getAll(): List<UserDomain>
    fun update(dto: UserUpdateDTO): UserDomain
    fun delete(id: Int): Boolean
    fun getByEmailLogin(email: String): UserLoginDomain?
    fun syncUserSkills(userId: Int, skillIds: List<Int>): UserDomain
    fun syncUserCourses(userId: Int, courseIds: List<Int>): UserDomain

    fun getFilteredUsers(
        filters: UserProfileFilterDTO,
        query: String?,
        user: AuthenticatedUser
    ): List<UserDomain>
}

class UserRepo : IUserRepo {

    override fun create(dto: UserCreateDTO): UserDomain = transaction {
        val hashedPW = HashingUtils.hashPW(dto.password)

        User.new {
            name = dto.name
            email = dto.email
            passwordHash = hashedPW
            university = University[dto.university]
            fieldOfStudy = FieldOfStudy[dto.fieldOfStudy]
        }.toDomain()
    }

    override fun getById(id: Int): UserDomain? = transaction {
        User.findById(id)?.toDomain()
    }

    override fun getAll(): List<UserDomain> = transaction {
        User.all().map { it.toDomain() }
    }

    override fun update(dto: UserUpdateDTO): UserDomain = transaction {
        User.findByIdAndUpdate(dto.id) {
            dto.name?.let { n -> it.name = n }
            dto.university?.let { u ->
                it.university = University.findById(u)
                    ?: throw IdNotFoundException(u, "University")
            }
            dto.fieldOfStudy?.let { f -> it.fieldOfStudy = FieldOfStudy[f] }

            it.hourlyRate = dto.hourlyRate

            //dto.hourlyRate?.let { r -> it.hourlyRate = r }
            dto.profilePicture?.let { p -> it.hasProfilePicture = p }
        }?.toDomain() ?: throw IdNotFoundException(dto.id, "User")
    }

    override fun delete(id: Int): Boolean = transaction {
        User.findById(id)?.let {
            it.delete()
            true
        } ?: false
    }

    override fun syncUserSkills(userId: Int, skillIds: List<Int>): UserDomain {
        return transaction {
            val user = User.findById(userId) ?: throw IdNotFoundException(userId, "User")
            UserSkills.deleteWhere { UserSkills.user eq userId }
            UserSkills.batchInsert(skillIds) { skillId ->
                this[UserSkills.user] = userId
                this[UserSkills.skill] = skillId
            }
            return@transaction user.toDomain()
        }
    }

    override fun syncUserCourses(userId: Int, courseIds: List<Int>) = transaction {
        val user = User.findById(userId) ?: throw IdNotFoundException(userId, "User")
        UserCourses.deleteWhere { UserCourses.user eq userId }
        UserCourses.batchInsert(courseIds) { courseId ->
            this[UserCourses.user] = userId
            this[UserCourses.course] = courseId
        }
        return@transaction user.toDomain()
    }

    override fun getByEmailLogin(email: String): UserLoginDomain? {
        return transaction{
            User.find{ Users.email eq email }.firstOrNull()?.toLoginDomain()
        }
    }

    override fun getFilteredUsers(filters : UserProfileFilterDTO, query : String?, user : AuthenticatedUser) : List<UserDomain> {
        return transaction {
            var condition: Op<Boolean> = Op.TRUE
            val tuThorCondition : Op<Boolean> = (Users.hourlyRate neq null) and
                    (Users.id inSubQuery(UserSkills.select(UserSkills.user)))and (Users.id inSubQuery(UserCourses.select(UserCourses.user)))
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

            return@transaction User.find { condition }.toList().map { it.toDomain() }
        }
    }

}


fun User.toDomain(): UserDomain {
    return UserDomain(
        id = id.value,
        name = name,
        email = email,
        university = this.university.toDomain(),
        fieldOfStudy = fieldOfStudy.toDomain(),
        hourlyRate = hourlyRate,
        role = role,
        skills = skills.map(Skill::toDomain),
        courses = courses.map(Course::toDomain),
        profilePicturePath = if (hasProfilePicture) "profile-pics/$id/profileImage.jpg" else null
    )
}
fun User.toLoginDomain(): UserLoginDomain = UserLoginDomain(
    passwordHash = passwordHash,
    role = role,
    id = id.value
)

