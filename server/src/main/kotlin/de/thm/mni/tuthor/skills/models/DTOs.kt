package de.thm.mni.tuthor.skills.models

import kotlinx.serialization.Serializable

@Serializable
data class SkillResponseDTO(val id : Int, val name : String)

@Serializable
data class SkillCreateDTO(val name : String)

@Serializable
data class SkillUpdateDTO(val id : Int, val name : String? = null)