package de.thm.mni.tuthor.dto

import de.thm.mni.tuthor.types.FieldOfStudy
import de.thm.mni.tuthor.types.Skill
import de.thm.mni.tuthor.types.University
import de.thm.mni.tuthor.types.User
import de.thm.mni.tuthor.types.Module

data class UserDTO(
    val id: Int,
    val name: String,
    val email: String,
    val password: String,
    val universityId: Int,
    val fieldOfStudyId: Int,
    val moduleIds: List<Int> = emptyList(),
    val skillIds: List<Int> = emptyList(),
    val payPerHour: Int?,
    val profileImageUrl: String?
)

fun UserDTO.toUser(
    universities: Map<Int, University>,
    fields: Map<Int, FieldOfStudy>,
    modules: Map<Int, Module>,
    skills: Map<Int, Skill>
): User {
    val university = universities[universityId]
        ?: error("University with id=$universityId not found")

    val fieldOfStudy = fields[fieldOfStudyId]
        ?: error("FieldOfStudy with id=$fieldOfStudyId not found")

    return User(
        id = id,
        name = name,
        email = email,
        password = password,
        university = university,
        fieldOfStudy = fieldOfStudy,
        modules = moduleIds.mapNotNull { modules[it] },
        commonSkills = skillIds.mapNotNull { skills[it] },
        payPerHour = payPerHour,
        profileImageUrl = profileImageUrl
    )
}