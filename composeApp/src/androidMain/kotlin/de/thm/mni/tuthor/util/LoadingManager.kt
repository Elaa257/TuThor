package de.thm.mni.tuthor.util

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn

object LoadingManager {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    private val _loaders = MutableStateFlow<List<StateFlow<Boolean>>>(emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val isLoading: StateFlow<Boolean> = _loaders
        .flatMapLatest { loaders ->
            if (loaders.isEmpty()) {
                flowOf(false)
            } else {
                combine(loaders) { states -> states.any { it } }
            }
        }
        .stateIn(scope, SharingStarted.Eagerly, false)

    fun registerLoader(loader: StateFlow<Boolean>) {
        _loaders.value = _loaders.value + loader
    }
}
