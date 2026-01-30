package de.thm.mni.tuthor.api

import android.util.Log
import de.thm.mni.tuthor.baseUrl
import de.thm.mni.tuthor.client
import de.thm.mni.tuthor.dto.SessionCreateDTO
import de.thm.mni.tuthor.dto.SessionCreateRequestResponseDTO
import de.thm.mni.tuthor.dto.SessionRequestCreateDTO
import de.thm.mni.tuthor.dto.SessionResponseDTO
import de.thm.mni.tuthor.dto.SessionUpdateDTO
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

/**
 * Ktor-based implementation of the [SessionApi].
 *
 * This class handles session operations by using HTTP requests
 * and maps the responses to [SessionApi] objects.
 */
class KtorSessionApi (): SessionApi {
    override suspend fun getSessionsForUser(): List<SessionResponseDTO>  {
        return try {
            val response = client.get("$baseUrl/sessions")

            response.body()
        } catch (e: Exception) {
            Log.e("SessionApi", "Failed to load all sessions", e)
            emptyList()
        }
    }

    override suspend fun createSession(dto: SessionCreateDTO): SessionResponseDTO {
        val response = client.post("$baseUrl/sessions") {
            contentType(ContentType.Application.Json)
            setBody(dto)
        }
        return response.body<SessionResponseDTO>()
    }

    override suspend fun bookSession(sessionId: Int, userId: Int) {
        TODO("Not yet implemented")
    }

    override suspend fun createSessionRequest(
        dto: SessionRequestCreateDTO
    ): SessionCreateRequestResponseDTO {
        Log.d("booking", "$dto")
        val response = client.post("$baseUrl/session-request") {
            contentType(ContentType.Application.Json)
            setBody(dto)
        }
        Log.d("booking", "$response")
        return response.body()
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
