package de.thm.mni.tuthor.userProfile

import de.thm.mni.tuthor.course.models.CourseResponseDTO
import de.thm.mni.tuthor.course.toDomain
import de.thm.mni.tuthor.course.toResponseDTO
import de.thm.mni.tuthor.skills.models.SkillResponseDTO
import de.thm.mni.tuthor.skills.toDomain
import de.thm.mni.tuthor.skills.toResponseDTO
import de.thm.mni.tuthor.user.User
import de.thm.mni.tuthor.user.UserResponseDTO
import kotlinx.serialization.Serializable
import org.jetbrains.exposed.v1.dao.load


fun User.toProfileResponseDTO(): UserProfileResponseDTO {
    this.load(User::skills,User::courses)
    return UserProfileResponseDTO(
        user = toResponseDTO(),
        skills = this.skills.map { it.toDomain().toResponseDTO() },
        courses = this.courses.map { it.toDomain().toResponseDTO() },
        profilePic = if(hasProfilePicture) "profile-pics/$id/profileImage.jpg" else null
    )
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
