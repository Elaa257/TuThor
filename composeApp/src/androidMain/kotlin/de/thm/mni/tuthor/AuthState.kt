package de.thm.mni.tuthor

sealed interface AuthState {
    object Loading : AuthState
    object LoggedOut : AuthState
    data class LoggedIn(val userId: String) : AuthState
}
