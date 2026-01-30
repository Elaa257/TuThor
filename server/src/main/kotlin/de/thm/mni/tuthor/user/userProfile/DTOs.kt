package de.thm.mni.tuthor.user.userProfile

import de.thm.mni.tuthor.course.models.CourseResponseDTO
import de.thm.mni.tuthor.skills.models.SkillResponseDTO
import de.thm.mni.tuthor.user.basic.models.UserResponseDTO
import kotlinx.serialization.Serializable

class DTOs {

}

@Serializable
data class UserProfileResponseDTO(
    val user: UserResponseDTO,
    val skills: List<SkillResponseDTO>,
    val courses: List<CourseResponseDTO>,
    val profilePic: String?
)

@Serializable
data class UserProfileFilterDTO(
    val universities: List<Int> ? = null,
    val skills: List<Int> ? = null,
    val courses: List<Int> ? = null,
    val fieldsOfStudy: List<Int> ? = null,
    val hourlyRate: Int? = null
)

@Serializable
data class UserSkillsDTO(val skills : List<Int>)

@Serializable
data class UserCoursesDTO(val courses : List<Int>)