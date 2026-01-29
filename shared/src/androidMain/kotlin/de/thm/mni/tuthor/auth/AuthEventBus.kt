package de.thm.mni.tuthor.auth

import kotlinx.coroutines.flow.MutableSharedFlow

object AuthEventBus {
    private val _logout = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val logout = _logout

    fun triggerLogout() {
        _logout.tryEmit(Unit)
    }
}