package de.thm.mni.tuthor.fieldOfStudy.models

import kotlinx.serialization.Serializable

@Serializable
data class FieldOfStudyResponseDTO(val id : Int, val name : String)

@Serializable
data class FieldOfStudyCreateDTO(val name : String)

@Serializable
data class FieldOfStudyUpdateDTO(val id : Int, val name : String? = null)