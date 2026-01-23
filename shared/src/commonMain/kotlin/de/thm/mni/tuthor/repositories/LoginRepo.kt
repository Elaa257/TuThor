package de.thm.mni.tuthor.repositories

import de.thm.mni.tuthor.api.AuthApi
import de.thm.mni.tuthor.dto.LoginResponseDTO

class LoginRepo(private val authApi: AuthApi) {

    suspend fun login(email: String, password: String): LoginResponseDTO? {
        return authApi.login(email, password)
    }
}