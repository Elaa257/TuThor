package de.thm.mni.tuthor.api

import de.thm.mni.tuthor.dto.SessionCreateDTO
import de.thm.mni.tuthor.dto.SessionDTO
import de.thm.mni.tuthor.dto.SessionResponseDTO
import de.thm.mni.tuthor.dto.SessionUpdateDTO
import de.thm.mni.tuthor.types.Session
import de.thm.mni.tuthor.types.SessionsByDate

interface SessionApi {

    suspend fun getSessionsForUser(): SessionsByDate

    suspend fun getFreeSessions(providerId: Int): SessionsByDate

    suspend fun createSession(dto: SessionCreateDTO): SessionResponseDTO

    suspend fun bookSession(sessionId: Int, userId: Int)

    suspend fun updateSession(dto: SessionUpdateDTO): SessionResponseDTO

    suspend fun deleteSession(id: Int)

    suspend fun deleteSessionsForDate(date: String)

    suspend fun deleteSessionsForCurrentUser()

    suspend fun getSessionById(id: Int): SessionResponseDTO

}