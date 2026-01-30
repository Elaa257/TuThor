package de.thm.mni.tuthor.auth

import de.thm.mni.tuthor.user.basic.models.UserResponseDTO
import kotlinx.serialization.Serializable


@Serializable
data class LoginDTO(val email : String, val password : String)
@Serializable
data class LoginResponseDTO(val token : String)

@Serializable data class UserRegisterDTO(val user : UserResponseDTO, val token : String)