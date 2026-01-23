package de.thm.mni.tuthor.dto
import kotlinx.serialization.Serializable

@Serializable
data class UserProfileFilterDTO(
    val universities: List<Int>? = null,
    val skills: List<Int>? = null,
    val modules: List<Int>? = null,
    val fieldsOfStudy: List<Int>? = null,
    val hourlyRate: Int? = null
)
