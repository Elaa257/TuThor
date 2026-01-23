package de.thm.mni.tuthor.api

import de.thm.mni.tuthor.dto.LoginResponseDTO

interface AuthApi {
    suspend fun login(email: String, password: String): LoginResponseDTO?
}