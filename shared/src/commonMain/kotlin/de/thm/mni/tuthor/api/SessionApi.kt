package de.thm.mni.tuthor.api

import de.thm.mni.tuthor.dto.CreateSessionDTO
import de.thm.mni.tuthor.types.Session

interface SessionApi {

    suspend fun getSessionsForUser(): Map<String, List<Session>>

    suspend fun getFreeSessions(providerId: Int): Map<String, List<Session>>

    suspend fun createSession(session: CreateSessionDTO): Session

    suspend fun deleteSession(sessionId: Int)

    suspend fun deleteSessionsForDate(date: String)

    suspend fun deleteSessionsForCurrentUser()

}