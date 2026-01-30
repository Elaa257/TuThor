package de.thm.mni.tuthor.sessions.models

import kotlinx.serialization.Serializable

@Serializable
data class SessionResponseDTO(
    val id: Int, val userId: Int?, val providerId: Int, val date: String,
    val start: String, val end: String,
    val series: Boolean
)

@Serializable
data class SessionCreateDTO(
    val userId: Int? = null, val providerId: Int, val date: String,
    val start: String, val end: String,
    val free: Boolean, val series: Boolean
)

@Serializable
data class SessionUpdateDTO(
    val id: Int, val userId: Int? = null, val providerId: Int? = null, val date: String? = null,
    val start: String? = null, val end: String? = null,
    val series: Boolean? = null, val sessionRequest : Int? = null,
    val accepted: Boolean? = null
)