package de.thm.mni.tuthor

sealed interface AuthState {
    object Loading : AuthState
    object LoggedOut : AuthState
    object LoggedIn : AuthState
}
