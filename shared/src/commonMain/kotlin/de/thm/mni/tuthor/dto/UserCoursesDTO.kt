package de.thm.mni.tuthor.dto

import kotlinx.serialization.Serializable

@Serializable
data class UserCoursesDTO(val courses : List<Int>)