package de.thm.mni.tuthor

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

object ConnectivityEventBus {
    private val _serverOffline = MutableSharedFlow<Unit>(replay = 1)
    val serverOffline = _serverOffline.asSharedFlow()

    suspend fun triggerServerOffline() {
        _serverOffline.emit(Unit)
    }
}
