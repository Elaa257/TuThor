package de.thm.mni.tuthor.auth

sealed interface AuthState {
    object Loading : AuthState
    object LoggedOut : AuthState
    object LoggedIn : AuthState
}