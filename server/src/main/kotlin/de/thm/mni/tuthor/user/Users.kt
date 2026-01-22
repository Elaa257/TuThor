package de.thm.mni.tuthor.user


import de.thm.mni.tuthor.course.Course
import de.thm.mni.tuthor.fieldOfStudy.FieldOfStudy
import de.thm.mni.tuthor.fieldOfStudy.FieldsOfStudy
import de.thm.mni.tuthor.helpers.HashingUtils
import de.thm.mni.tuthor.junctionTables.UserCourses
import de.thm.mni.tuthor.junctionTables.UserSkills
import de.thm.mni.tuthor.skills.Skill
import de.thm.mni.tuthor.university.Universities
import de.thm.mni.tuthor.university.University
import kotlinx.serialization.Serializable
import org.jetbrains.exposed.v1.core.ReferenceOption
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.core.dao.id.IntIdTable
import org.jetbrains.exposed.v1.core.inList
import org.jetbrains.exposed.v1.dao.IntEntity
import org.jetbrains.exposed.v1.dao.IntEntityClass
import java.math.BigDecimal

object Users : IntIdTable("users") {
    val name = varchar("name", 128)
    val university = reference(
        "university",
        Universities.id
    )
    val email = varchar("email", 255)
    val passwordHash = varchar("password_hash", 64)
    val hourlyRate = decimal("hourly_rate", precision = 10, scale = 2).default(BigDecimal(0))
    val fieldOfStudy = reference("field_of_studies", FieldsOfStudy.id, ReferenceOption.CASCADE)
    val role = varchar("role", 255)
        .default("user")
        .check("chk_role_valid") { it inList listOf("admin", "user") }

}

class User(id: EntityID<Int>) : IntEntity(id) {
    var name by Users.name
    var university by University referencedOn Users.university
    var email by Users.email
    var passwordHash by Users.passwordHash
    var role by Users.role
    var hourlyRate by Users.hourlyRate
    var skills by Skill via UserSkills
    var courses by Course via UserCourses
    var fieldOfStudy  by FieldOfStudy referencedOn Users.fieldOfStudy

    companion object : IntEntityClass<User>(Users)

    fun toResponseDTO(): UserResponseDTO {
        return UserResponseDTO(
            name = name,
            university = university.id.value,
            id = id.value,
            email = email,
            hourlyRate = hourlyRate.toString() ,
            fieldOfStudy = fieldOfStudy.id.value
        )
    }

}


@Serializable
data class UserResponseDTO(val id : Int, val university : Int, val name : String, val email : String, val hourlyRate : String? = "0.00", val fieldOfStudy : Int)
@Serializable
data class UserCreateDTO(val name : String, val university : Int, val email : String, val password : String, val fieldOfStudy : Int){
    fun hashPassword(): UserCreateDTO{
        return UserCreateDTO(this.name, this.university, this.email, HashingUtils.hashPW(this.password), this.fieldOfStudy)

    }
}
@Serializable
data class UserUpdateDTO(val id : Int, val name : String? = null, val university : Int? = null, val fieldOfStudy : Int? = null)

