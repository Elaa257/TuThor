package de.thm.mni.tuthor.user.basic.models


import de.thm.mni.tuthor.course.models.Course
import de.thm.mni.tuthor.course.models.CourseDomain
import de.thm.mni.tuthor.fieldOfStudy.models.FieldOfStudy
import de.thm.mni.tuthor.fieldOfStudy.models.FieldOfStudyDomain
import de.thm.mni.tuthor.fieldOfStudy.models.FieldsOfStudy
import de.thm.mni.tuthor.junctionTables.UserCourses
import de.thm.mni.tuthor.junctionTables.UserSkills
import de.thm.mni.tuthor.skills.models.Skill
import de.thm.mni.tuthor.skills.models.SkillDomain
import de.thm.mni.tuthor.university.models.Universities
import de.thm.mni.tuthor.university.models.University
import de.thm.mni.tuthor.university.models.UniversityDomain
import org.jetbrains.exposed.v1.core.ReferenceOption
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.core.dao.id.IntIdTable
import org.jetbrains.exposed.v1.core.inList
import org.jetbrains.exposed.v1.dao.IntEntity
import org.jetbrains.exposed.v1.dao.IntEntityClass


object Users : IntIdTable("users") {
    val name = varchar("name", 128)
    val university = reference(
        "university",
        Universities.id
    )
    val email = varchar("email", 255)
    val passwordHash = varchar("password_hash", 64)
    val hourlyRate = integer("hourly_rate",).nullable()
    val fieldOfStudy = reference("field_of_studies", FieldsOfStudy.id, ReferenceOption.CASCADE)
    val role = varchar("role", 255)
        .default("user")
        .check("chk_role_valid") { it inList listOf("admin", "user") }
    val hasProfilePicture = bool("has_profile_picture").default(false)
}

class User(id: EntityID<Int>) : IntEntity(id) {
    var name by Users.name
    var university by University referencedOn Users.university
    var email by Users.email
    var passwordHash by Users.passwordHash
    var role by Users.role
    var hourlyRate by Users.hourlyRate
    var skills by Skill via UserSkills
    var hasProfilePicture by Users.hasProfilePicture
    var courses by Course via UserCourses
    var fieldOfStudy  by FieldOfStudy referencedOn Users.fieldOfStudy

    companion object : IntEntityClass<User>(Users)

}
data class UserDomain(
    val id: Int,
    val name: String,
    val email: String,
    val university: UniversityDomain,
    val fieldOfStudy: FieldOfStudyDomain,
    val hourlyRate: Int?,
    val profilePicturePath: String?,
    val role: String,
    val skills: List<SkillDomain>,
    val courses: List<CourseDomain>
)
data class UserLoginDomain(
    val id : Int,
    val passwordHash: String,
    val role : String

)


