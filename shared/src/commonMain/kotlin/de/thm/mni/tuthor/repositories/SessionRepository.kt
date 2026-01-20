package de.thm.mni.tuthor.repositories

import de.thm.mni.tuthor.api.SessionApi
import de.thm.mni.tuthor.dto.CreateSessionDTO
import de.thm.mni.tuthor.types.Session
import de.thm.mni.tuthor.types.SessionsByDate

class SessionRepository (private val api: SessionApi) {

    suspend fun loadSessions(): SessionsByDate =
        api.getSessionsForUser()

    suspend fun createSession(session: CreateSessionDTO): Session =
        api.createSession(session)

    suspend fun deleteSessionsForDate(date: String) =
        api.deleteSessionsForDate(date)

    suspend fun deleteSession(id: Int) =
        api.deleteSession(id)
}