package de.thm.mni.tuthor.dto

import de.thm.mni.tuthor.types.FieldOfStudy
import de.thm.mni.tuthor.types.Module
import de.thm.mni.tuthor.types.Skill
import de.thm.mni.tuthor.types.University
import de.thm.mni.tuthor.types.User
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserProfileDTO(
    @SerialName("user")
    val user: UserDTO,
    val skills: List<Skill> = emptyList(),
    @SerialName("courses")
    val courses: List<Module> = emptyList(),
    val profilePic : String?
)

@Serializable
data class UserDTO(
    val id: Int,
    val name: String,
    val email: String,
    val university: University,
    val fieldOfStudy: FieldOfStudy,
    val hourlyRate: Int?,
)


@Serializable
data class CreateUserDTO(
    val name : String, val university : Int, val email : String, val password : String, val fieldOfStudy : Int
)

@Serializable
data class UpdateUserDTO(
    val id : Int, val name : String? = null, val university : Int? = null, val fieldOfStudy : Int? = null, val hourlyRate: Int?, val profilePicture : Boolean? = null
)

fun UserProfileDTO.toUser(): User {
    return User(
        id = user.id,
        name = user.name,
        email = user.email,
        university = user.university,
        fieldOfStudy = user.fieldOfStudy,
        modules = courses,
        commonSkills = skills,
        payPerHour = user.hourlyRate,
        profileImageUrl = profilePic
    )
}