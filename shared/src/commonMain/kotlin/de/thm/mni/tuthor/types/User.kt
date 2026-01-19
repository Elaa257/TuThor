package de.thm.mni.tuthor.types

import de.thm.mni.tuthor.dto.UserDTO

data class User(
    val id : Int,
    val name: String,
    val email: String,
    val password: String,
    val fieldOfStudy: FieldOfStudy,
    val university: University,
    val payPerHour: Int?,
    val commonSkills: List<Skill> = emptyList(),
    val modules: List<Module> = emptyList(),
    val profileImageUrl: String? = null
) {
    fun isTuThor(): Boolean {
        return commonSkills.isNotEmpty() || modules.isNotEmpty()|| (payPerHour != null)
    }

    fun toDTO(): UserDTO {
        return UserDTO(
            id = id,
            name = name,
            email = email,
            password = password,
            universityId = university.id,
            fieldOfStudyId = fieldOfStudy.id,
            moduleIds = modules.map { it.id },
            skillIds = commonSkills.map { it.id },
            payPerHour = payPerHour ?: 0,
            profileImageUrl = profileImageUrl
        )
    }
/*TODO: modules aus user raus?*/
}