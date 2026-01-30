package de.thm.mni.tuthor.auth

/**
 * A global singleton managing the current authentication token state.
 *
 * Stores the JWT/access token used for authenticated API requests across the application.
 * Token is stored in a `@Volatile` field for thread-safe access from multiple coroutines/threads.
 *
 * @property token The current authentication token as [String] or `null` if not authenticated.
 */
object AuthManager {
    @Volatile
    var token: String? = null
}