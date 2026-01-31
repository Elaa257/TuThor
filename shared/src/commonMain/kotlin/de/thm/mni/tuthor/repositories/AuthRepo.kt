package de.thm.mni.tuthor.repositories

import de.thm.mni.tuthor.api.AuthApi
import de.thm.mni.tuthor.api.UserApi
import de.thm.mni.tuthor.dto.CreateUserDTO
import de.thm.mni.tuthor.dto.LoginResponseDTO
import de.thm.mni.tuthor.dto.UserRegisterDTO

/**
 * Repository implementation for auth-related API operations.
 *
 * @property userApi The underlying [UserApi] service for HTTP communication
 * @property authApi The underlying [AuthApi] service for HTTP communication
 */
class AuthRepo(
    private val authApi: AuthApi,
    private val userApi: UserApi
) {

    suspend fun login(email: String, password: String): LoginResponseDTO? {
        return authApi.login(email, password)
    }

    suspend fun deleteUser(id: Int): Boolean {
        return userApi.deleteUser(id)
    }

    suspend fun register(request: CreateUserDTO): UserRegisterDTO? {
        return authApi.register(request)
    }
}