package de.thm.mni.tuthor.userProfile

import de.thm.mni.tuthor.course.CourseResponseDTO
import de.thm.mni.tuthor.skills.SkillResponseDTO
import de.thm.mni.tuthor.user.User
import de.thm.mni.tuthor.user.UserResponseDTO
import kotlinx.serialization.Serializable


fun User.toProfileResponseDTO(): UserProfileResponseDTO {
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
data class UserSkillsDTO(val skills : List<Int>)
@Serializable
data class UserCoursesDTO(val courses : List<Int>)
