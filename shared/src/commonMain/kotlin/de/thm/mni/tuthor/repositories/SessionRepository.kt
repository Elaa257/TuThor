package de.thm.mni.tuthor.repositories

import de.thm.mni.tuthor.api.SessionApi
import de.thm.mni.tuthor.dto.SessionCreateDTO
import de.thm.mni.tuthor.dto.SessionCreateRequestResponseDTO
import de.thm.mni.tuthor.dto.SessionRequestCreateDTO
import de.thm.mni.tuthor.dto.SessionResponseDTO
import de.thm.mni.tuthor.dto.SessionUpdateDTO
import de.thm.mni.tuthor.dto.SessionsByDate

/**
 * Repository implementation for session-related API operations.
 *
 * @property api The underlying [SessionApi] service for HTTP communication
 */
class SessionRepository (private val api: SessionApi) {

    suspend fun loadSessions(): SessionsByDate {
        val sessionList = api.getSessionsForUser()
        return sessionList.groupBy { it.date }
            .toSortedMap()
    }

    suspend fun createSession(session: SessionCreateDTO): SessionResponseDTO =
        api.createSession(session)

    suspend fun updateSession(sessionId: Int, bookingUserId: Int, sessionRequestId: Int, accepted: Boolean): SessionResponseDTO {
        val dto = SessionUpdateDTO(id = sessionId, userId = bookingUserId, sessionRequest = sessionRequestId, accepted = accepted)
        return api.updateSession(dto)
    }

    suspend fun createSessionRequest(sessionId : Int, userId : Int): SessionCreateRequestResponseDTO {
        val dto = SessionRequestCreateDTO(sessionId, userId)
        return api.createSessionRequest(dto)
    }

    suspend fun deleteSession(id: Int) =
        api.deleteSession(id)

    suspend fun deleteSessionsForCurrentUser() =
        api.deleteSessionsForCurrentUser()
}