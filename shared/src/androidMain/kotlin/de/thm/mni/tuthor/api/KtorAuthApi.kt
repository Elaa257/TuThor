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

class KtorAuthApi : AuthApi {

    private val loginUrl = "$baseUrl/login"

    override suspend fun login(email: String, password: String): LoginResponseDTO? {
        return try {
            val response = client.post(loginUrl) {
                contentType(ContentType.Application.Json)
                setBody(LoginDTO(email, password))
            }

            response.body<LoginResponseDTO>()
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

            response.body<UserRegisterDTO>()
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
