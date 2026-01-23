package de.thm.mni.tuthor.dto

import kotlinx.serialization.Serializable

@Serializable
data class UserSkillsDTO(val skills: List<Int>)
