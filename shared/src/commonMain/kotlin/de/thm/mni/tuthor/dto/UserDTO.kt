package de.thm.mni.tuthor.dto

import de.thm.mni.tuthor.types.FieldOfStudy
import de.thm.mni.tuthor.types.Module
import de.thm.mni.tuthor.types.Skill
import de.thm.mni.tuthor.types.University
import de.thm.mni.tuthor.types.User

data class UserDTO(
    val id: Int,
    val name: String,
    val email: String,
    val password: String?,
    val university: Int,
    val fieldOfStudy: Int,
    val moduleIds: List<Int> = emptyList(),
    val skillIds: List<Int> = emptyList(),
    val hourlyRate: Int?,
    val profileImageUrl: String?
)

data class CreateUserDTO(
    val name : String, val university : Int, val email : String, val password : String, val fieldOfStudy : Int
)

data class UpdateUserDTO(
    val id : Int, val name : String? = null, val university : Int? = null, val fieldOfStudy : Int? = null
)

fun UserDTO.toUser(
    universities: Map<Int, University>,
    fields: Map<Int, FieldOfStudy>,
    modules: Map<Int, Module>,
    skills: Map<Int, Skill>
): User {
    val university = universities[university]
        ?: error("University with id=$university not found")

    val fieldOfStudy = fields[fieldOfStudy]
        ?: error("FieldOfStudy with id=$fieldOfStudy not found")

    return User(
        id = id,
        name = name,
        email = email,
        password = password?: "",
        university = university,
        fieldOfStudy = fieldOfStudy,
        modules = moduleIds.mapNotNull { modules[it] },
        commonSkills = skillIds.mapNotNull { skills[it] },
        payPerHour = hourlyRate,
        profileImageUrl = profileImageUrl
    )
}