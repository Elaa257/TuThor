package de.thm.mni.tuthor.sessionRequests.models

import de.thm.mni.tuthor.sessions.models.SessionResponseDTO
import de.thm.mni.tuthor.user.basic.models.UserResponseDTO
import kotlinx.serialization.Serializable

@Serializable
data class SessionRequestResponseDTO(
    val id: Int,
    val session: SessionResponseDTO,
    val user: UserResponseDTO,
    val status: Status
)

@Serializable
data class SessionRequestCreateDTO(val session: Int, val user: Int)

@Serializable
data class SessionRequestUpdateDTO(val id: Int, val session: Int? = null, val user: Int? = null)

@Serializable
data class SessionCreateRequestResponseDTO(val sessionRequestResponseDTO: SessionRequestResponseDTO, val chatId: Int)