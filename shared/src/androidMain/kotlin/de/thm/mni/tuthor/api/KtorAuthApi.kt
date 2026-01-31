package de.thm.mni.tuthor.api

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

            if (response.status.isSuccess()) {
                response.body<LoginResponseDTO>()
            } else {
                val errorBody = try {
                    response.body<String>()
                } catch (_: Exception) {
                    "Server Fehler (${response.status.value})"
                }
                throw IllegalStateException(errorBody)
            }
        } catch (e: Exception) {
            when {
                e.message?.contains("Invalid") == true -> "Falsche E-Mail oder Passwort"
                else -> "Login fehlgeschlagen"
            }.let { errorMsg ->
                throw IllegalStateException(errorMsg)
            }
        }
    }

     override suspend fun register(request: CreateUserDTO): UserRegisterDTO? {
        return try {
            val response = client.post("$baseUrl/register") {
                contentType(ContentType.Application.Json)
                setBody(request)
            }

            if (response.status.isSuccess()) {
                response.body<UserRegisterDTO>()
            } else {
                val errorBody = try {
                    response.body<String>()
                } catch (_: Exception) {
                    "Server Fehler (${response.status.value})"
                }
                throw IllegalStateException(errorBody)
            }
        } catch (e: Exception) {
            when {
                e.message?.contains("Unique constraint") == true -> "Email bereits registriert"
                else -> "Registrieren fehlgeschlagen"
            }.let { errorMsg ->
                throw IllegalStateException(errorMsg)
            }
        }
    }
}
