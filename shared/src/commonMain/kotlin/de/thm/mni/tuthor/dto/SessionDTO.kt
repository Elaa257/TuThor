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
    val series: Boolean = false
)

@Serializable
data class SessionResponseDTO(
    val id: Int, val userId: Int?, val providerId: Int, val date: String,
    val start: String, val end: String,
    val series: Boolean
) {
    fun sessionIsFree(userId: Int?): Boolean = userId == null
}

@Serializable
data class SessionCreateDTO(
    val userId: Int? = null, val providerId: Int, val date: String,
    val start: String, val end: String, val series: Boolean
)

@Serializable
data class SessionUpdateDTO(
    val id: Int, val userId: Int? = null, val providerId: Int? = null, val date: String? = null,
    val start: String? = null, val end: String? = null,
    val series: Boolean? = null, val sessionRequest : Int? = null,
    val accepted: Boolean? = null
)

@Serializable
data class SessionRequestResponseDTO(val id : Int, val session : SessionResponseDTO, val user : UserDTO, val status : Status)
@Serializable
data class SessionRequestCreateDTO(val session : Int, val user : Int)


@Serializable
data class SessionCreateRequestResponseDTO(val sessionRequestResponseDTO: SessionRequestResponseDTO, val chatId: Int)

enum class Status {
    PENDING,
    ACCEPTED,
    REJECTED
}

typealias SessionsByDate = Map<String, List<SessionResponseDTO>>
