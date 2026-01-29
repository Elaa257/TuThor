package de.thm.mni.tuthor.api

import de.thm.mni.tuthor.baseUrl
import de.thm.mni.tuthor.client
import de.thm.mni.tuthor.dto.SessionCreateDTO
import de.thm.mni.tuthor.dto.SessionResponseDTO
import de.thm.mni.tuthor.dto.SessionUpdateDTO
import de.thm.mni.tuthor.types.SessionsByDate
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

class KtorSessionApi (): SessionApi {
    override suspend fun getSessionsForUser(): SessionsByDate {
        TODO("Not yet implemented")
    }

    override suspend fun getFreeSessions(providerId: Int): SessionsByDate {
        TODO("Not yet implemented")
    }

    override suspend fun createSession(dto: SessionCreateDTO): SessionResponseDTO {
        return client.post("$baseUrl/sessions") {
            contentType(ContentType.Application.Json)
            setBody(dto)
        }.body()
    }

    override suspend fun bookSession(sessionId: Int, userId: Int) {
        TODO("Not yet implemented")
    }

    override suspend fun getSessionById(
        id: Int
    ): SessionResponseDTO {
        return client.get("$baseUrl/sessions/$id").body()
    }

    override suspend fun updateSession(
        dto: SessionUpdateDTO
    ): SessionResponseDTO {
        return client.patch("$baseUrl/sessions") {
            contentType(ContentType.Application.Json)
            setBody(dto)
        }.body()
    }

    override suspend fun deleteSession(id: Int) {
        client.delete("$baseUrl/sessions/$id")
    }

    override suspend fun deleteSessionsForDate(date: String) {
        TODO("Not yet implemented")
    }

    override suspend fun deleteSessionsForCurrentUser() {
        TODO("Not yet implemented")
    }
}
