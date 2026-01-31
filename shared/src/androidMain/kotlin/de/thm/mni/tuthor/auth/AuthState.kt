package de.thm.mni.tuthor.auth

/**
 * Sealed interface representing the current authentication state of the application.
 *
 * Used for state management in UI components and services to react to authentication changes.
 * Each state is a singleton object for efficient comparison and pattern matching.
 *
 * @see Loading Initial state while checking authentication status
 * @see LoggedOut No valid authentication token present
 * @see LoggedIn Valid authentication token available
 */
sealed interface AuthState {
    object Loading : AuthState
    object LoggedOut : AuthState
    object LoggedIn : AuthState
}