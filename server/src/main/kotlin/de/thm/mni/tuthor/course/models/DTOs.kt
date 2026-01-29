package de.thm.mni.tuthor.course.models

import kotlinx.serialization.Serializable

@Serializable
data class  CourseResponseDTO(val id : Int, val name : String)

@Serializable
data class CourseCreateDTO(val name : String)

@Serializable
data class CourseUpdateDTO(val id : Int, val name : String? = null)