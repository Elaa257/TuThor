package de.thm.mni.tuthor.types

import de.thm.mni.tuthor.dto.SessionResponseDTO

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

typealias SessionsByDate = Map<String, List<SessionResponseDTO>>