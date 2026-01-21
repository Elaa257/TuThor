package de.thm.mni.tuthor.api

import de.thm.mni.tuthor.dto.SessionDTO
import de.thm.mni.tuthor.types.Session
import de.thm.mni.tuthor.types.SessionsByDate

interface SessionApi {

    suspend fun getSessionsForUser(): SessionsByDate

    suspend fun getFreeSessions(providerId: Int): SessionsByDate

    suspend fun createSession(session: SessionDTO): Session

    suspend fun bookSession(sessionId: Int, userId: Int)

    suspend fun deleteSession(sessionId: Int)

    suspend fun deleteSessionsForDate(date: String)

    suspend fun deleteSessionsForCurrentUser()

}