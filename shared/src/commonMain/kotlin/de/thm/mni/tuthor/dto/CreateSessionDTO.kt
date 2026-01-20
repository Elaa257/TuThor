package de.thm.mni.tuthor.dto

data class CreateSessionDTO (
    val userId: Int? = null,
    val providerId: Int,
    val date: String,
    val start: String,
    val end: String,
    val free: Boolean = true,
    val series: Boolean
)