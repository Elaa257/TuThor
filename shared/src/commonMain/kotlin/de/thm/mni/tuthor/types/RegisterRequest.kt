package de.thm.mni.tuthor.types

data class RegisterRequest(
    val name: String,
    val fieldOfStudy: String,
    val university: String,
    val email: String,
    val password: String
)
