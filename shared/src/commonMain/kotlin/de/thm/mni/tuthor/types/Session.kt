package de.thm.mni.tuthor.types

data class Session (
    val id: Int,
    val userId: Int? = null,
    val providerId: Int,
    val date: String,
    val start: String,
    val end: String,
    val free: Boolean,
    val series: Boolean
)

typealias SessionsByDate = Map<String, List<Session>>