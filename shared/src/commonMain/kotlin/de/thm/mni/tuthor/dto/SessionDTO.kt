package de.thm.mni.tuthor.dto

import kotlinx.serialization.Serializable

@Serializable
data class SelectedSession (
    val id: Int,
    val userId: Int? = null,
    val providerId: Int,
    val date: String,
    val start: String,
    val end: String,
    val free: Boolean = true,
    val series: Boolean = false
)

@Serializable
data class SessionResponseDTO(
    val id: Int, val userId: Int?, val providerId: Int, val date: String,
    val start: String, val end: String, val free: Boolean,
    val series: Boolean
)

@Serializable
data class SessionCreateDTO(
    val userId: Int?, val providerId: Int, val date: String,
    val start: String, val end: String,
    val free: Boolean, val series: Boolean
)

@Serializable
data class SessionUpdateDTO(
    val id: Int, val userId: Int?, val providerId: Int?, val date: String?,
    val start: String?, val end: String?,
    val free: Boolean?, val series: Boolean?
)