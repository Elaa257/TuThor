package de.thm.mni.tuthor.university.models

import kotlinx.serialization.Serializable

@Serializable
data class UniversityResponseDTO(val id : Int, val name : String)

@Serializable
data class UniversityCreateDTO(val name : String)

@Serializable
data class UniversityUpdateDTO(val id : Int, val name : String? = null)