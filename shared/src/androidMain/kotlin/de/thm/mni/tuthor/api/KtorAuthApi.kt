package de.thm.mni.tuthor.api

import android.util.Log
import de.thm.mni.tuthor.baseUrl
import de.thm.mni.tuthor.client
import de.thm.mni.tuthor.dto.CreateUserDTO
import de.thm.mni.tuthor.dto.LoginDTO
import de.thm.mni.tuthor.dto.LoginResponseDTO
import de.thm.mni.tuthor.dto.UserRegisterDTO
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess

/**
 * Ktor-based implementation of the [AuthApi].
 *
 * This class handles user authentication requests such as login and registration
 * by sending HTTP requests to the backend API. It serializes request
 * data as JSON and deserializes successful responses into their corresponding DTOs.
 */
class KtorAuthApi : AuthApi {

    private val loginUrl = "$baseUrl/login"

    override suspend fun login(email: String, password: String): LoginResponseDTO? {
        return try {
            val response = client.post(loginUrl) {
                contentType(ContentType.Application.Json)
                setBody(LoginDTO(email, password))
            }

            return if (response.status.isSuccess()) {
                response.body<LoginResponseDTO>()
            } else {
                val errorBody = response.body<String>()
                throw IllegalStateException(errorBody)
            }
        } catch (e: Exception) {
            Log.d("AuthViewModel","Login failed: ${e.message}")
            null
        }
    }

     override suspend fun register(request: CreateUserDTO): UserRegisterDTO? {
        return try {
            val response = client.post("$baseUrl/register") {
                contentType(ContentType.Application.Json)
                setBody(request)
            }

            return if (response.status.isSuccess()) {
                response.body<UserRegisterDTO>()
            } else {
                val errorBody = response.body<String>()
                throw IllegalStateException(errorBody)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
