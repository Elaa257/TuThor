package de.thm.mni.tuthor.repositories

import de.thm.mni.tuthor.api.SessionApi
import de.thm.mni.tuthor.dto.SessionCreateDTO
import de.thm.mni.tuthor.dto.SessionDTO
import de.thm.mni.tuthor.dto.SessionResponseDTO
import de.thm.mni.tuthor.types.Session
import de.thm.mni.tuthor.types.SessionsByDate

class SessionRepository (private val api: SessionApi) {

    suspend fun loadSessions(): SessionsByDate =
        api.getSessionsForUser()

    suspend fun getFreeSessions(providerId: Int): SessionsByDate =
        api.getFreeSessions(providerId)

    suspend fun createSession(session: SessionCreateDTO): SessionResponseDTO =
        api.createSession(session)

    suspend fun bookSession(sessionId: Int, userId: Int) =
        api.bookSession(sessionId, userId)

    suspend fun deleteSession(id: Int) =
        api.deleteSession(id)

    suspend fun deleteSessionsForCurrentUser() =
        api.deleteSessionsForCurrentUser()
}