package de.thm.mni.tuthor.api

import de.thm.mni.tuthor.dto.SessionCreateDTO
import de.thm.mni.tuthor.dto.SessionCreateRequestResponseDTO
import de.thm.mni.tuthor.dto.SessionRequestCreateDTO
import de.thm.mni.tuthor.dto.SessionResponseDTO
import de.thm.mni.tuthor.dto.SessionUpdateDTO

/**
 * Base interface for session api
 */
interface SessionApi {

    suspend fun getSessionsForUser(): List<SessionResponseDTO>

    suspend fun createSession(dto: SessionCreateDTO): SessionResponseDTO

    suspend fun bookSession(sessionId: Int, userId: Int)

    suspend fun updateSession(dto: SessionUpdateDTO): SessionResponseDTO

    suspend fun deleteSession(id: Int)

    suspend fun deleteSessionsForDate(date: String)

    suspend fun deleteSessionsForCurrentUser()

    suspend fun getSessionById(id: Int): SessionResponseDTO

    suspend fun createSessionRequest(dto: SessionRequestCreateDTO): SessionCreateRequestResponseDTO
}