package de.thm.mni.tuthor.dto

import kotlinx.serialization.Serializable

@Serializable
data class SessionDTO (
    val userId: Int? = null,
    val providerId: Int,
    val date: String,
    val start: String,
    val end: String,
    val free: Boolean = true,
    val series: Boolean
)