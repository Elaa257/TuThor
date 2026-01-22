package de.thm.mni.tuthor.userProfile

import de.thm.mni.tuthor.course.CourseResponseDTO
import de.thm.mni.tuthor.skills.SkillResponseDTO
import de.thm.mni.tuthor.user.User
import de.thm.mni.tuthor.user.UserResponseDTO
import kotlinx.serialization.Serializable
import org.jetbrains.exposed.v1.dao.load


fun User.toProfileResponseDTO(): UserProfileResponseDTO {
    this.load(User::skills,User::courses)
    return UserProfileResponseDTO(
        user = toResponseDTO(),
        skills = this.skills.map { it.toResponseDTO() },
        courses = this.courses.map { it.toResponseDTO() }
    )
}


@Serializable
data class UserProfileResponseDTO(
    val user: UserResponseDTO,
    val skills: List<SkillResponseDTO>,
    val courses: List<CourseResponseDTO>
)
@Serializable
data class UserProfileFilterDTO(
    val universities: List<Int> ? = null,
    val skills: List<Int> ? = null,
    val modules: List<Int> ? = null,
    val fieldsOfStudy: List<Int> ? = null,
    val hourlyRate: Int ? = null
)
@Serializable
data class UserSkillsDTO(val skills : List<Int>)
@Serializable
data class UserCoursesDTO(val courses : List<Int>)
