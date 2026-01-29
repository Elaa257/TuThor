package de.thm.mni.tuthor.auth

object AuthManager {
    @Volatile
    var token: String? = null
}