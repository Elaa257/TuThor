package de.thm.mni.tuthor.api

import de.thm.mni.tuthor.dto.CreateUserDTO
import de.thm.mni.tuthor.dto.LoginResponseDTO
import de.thm.mni.tuthor.dto.UserRegisterDTO

/**
 * Base interface for auth api
 */
interface AuthApi {
    suspend fun login(email: String, password: String): LoginResponseDTO?

    suspend fun register(request: CreateUserDTO): UserRegisterDTO?
}