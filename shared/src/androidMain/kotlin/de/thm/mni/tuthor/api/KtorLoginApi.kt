package de.thm.mni.tuthor.api

import android.util.Log
import de.thm.mni.tuthor.baseUrl
import de.thm.mni.tuthor.client
import de.thm.mni.tuthor.dto.LoginDTO
import de.thm.mni.tuthor.dto.LoginResponseDTO
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType

class KtorLoginApi : AuthApi {

    private val loginUrl = "$baseUrl/login"

    override suspend fun login(email: String, password: String): LoginResponseDTO? {
        return try {
            Log.d("AuthViewModel", "tryAPi")

            val response = client.post(loginUrl) {
                contentType(ContentType.Application.Json)
                setBody(LoginDTO(email, password))
            }

            Log.d("AuthViewModel", "LOGIN STATUS: ${response.status}")
            Log.d("AuthViewModel", "LOGIN BODY RAW: ${response.bodyAsText()}")

            response.body<LoginResponseDTO>()
        } catch (e: Exception) {
            Log.d("AuthViewModel","Login failed: ${e.message}")
            null
        }
    }
}
