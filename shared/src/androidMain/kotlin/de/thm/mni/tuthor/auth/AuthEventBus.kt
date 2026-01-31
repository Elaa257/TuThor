package de.thm.mni.tuthor.auth

import kotlinx.coroutines.flow.MutableSharedFlow

/**
 * A global event bus for authentication-related events, specifically handling logout notifications.
 *
 * This singleton provides a coroutine-based [MutableSharedFlow] that emits logout events to all subscribers.
 * Components can listen to [logout] flow to react to user logout (e.g., clearing local state, closing WebSockets).
 *
 * @property logout A read-only [SharedFlow<Unit>] receiving logout events. Use collect to subscribe.
 * @see triggerLogout to emit a logout event programmatically.
 */
object AuthEventBus {
    private val _logout = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val logout = _logout

    fun triggerLogout() {
        _logout.tryEmit(Unit)
    }
}