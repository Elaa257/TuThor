package de.thm.mni.tuthor.api

import android.util.Log
import de.thm.mni.tuthor.baseUrl
import de.thm.mni.tuthor.client
import de.thm.mni.tuthor.dto.*
import de.thm.mni.tuthor.types.Session
import io.ktor.client.call.body
import io.ktor.client.request.*
import io.ktor.http.ContentType
import io.ktor.http.contentType

/*
class KtorSessionApi : SessionApi {

    private val path = "$baseUrl/sessions"

    override suspend fun createSession(dto: SessionDTO): Session {
        return try {
            val response = client.post(path) {
                contentType(ContentType.Application.Json)
                setBody(dto)
            }

            Log.d("SessionApi", "POST /sessions → ${response.status}")
            response.body()
        } catch (e: Exception) {
            Log.e("SessionApi", "Create session failed", e)
            throw e
        }
    }

    override suspend fun getAllSessions(): List<Session> {
        return try {
            val response = client.get(path)

            Log.d("SessionApi", "GET /sessions → ${response.status}")
            response.body()
        } catch (e: Exception) {
            Log.e("SessionApi", "Get all sessions failed", e)
            emptyList()
        }
    }

    override suspend fun getSessionById(id: Int): Session {
        return try {
            val response = client.get("$path/$id")

            Log.d("SessionApi", "GET /sessions/$id → ${response.status}")
            response.body()
        } catch (e: Exception) {
            Log.e("SessionApi", "Get session $id failed", e)
            throw e
        }
    }

    override suspend fun updateSession(dto: SessionUpdateDTO): Session {
        return try {
            val response = client.patch(path) {
                contentType(ContentType.Application.Json)
                setBody(dto)
            }

            Log.d("SessionApi", "PATCH /sessions → ${response.status}")
            response.body()
        } catch (e: Exception) {
            Log.e("SessionApi", "Update session failed", e)
            throw e
        }
    }

    override suspend fun deleteSession(id: Int) {
        try {
            val response = client.delete("$path/$id")
            Log.d("SessionApi", "DELETE /sessions/$id → ${response.status}")
        } catch (e: Exception) {
            Log.e("SessionApi", "Delete session failed", e)
            throw e
        }
    }
}*/
