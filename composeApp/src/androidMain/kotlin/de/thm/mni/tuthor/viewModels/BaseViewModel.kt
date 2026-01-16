package de.thm.mni.tuthor.viewModels

import androidx.compose.runtime.MutableState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

abstract class BaseViewModel : ViewModel() {

    protected fun <T> loadItems(
        loader: suspend () -> List<T>,
        target: MutableState<List<T>>,
        onError: ((Throwable) -> Unit)? = null
    ) {
        viewModelScope.launch {
            try {
                target.value = loader()
            } catch (e: Exception) {
                onError?.invoke(e)
            }
        }
    }

    protected fun <T> loadItem(
        loader: suspend () -> T,
        target: MutableStateFlow<T?>,
        onError: ((Throwable) -> Unit)? = null
    ) {
        viewModelScope.launch {
            try {
                target.value = loader()
            } catch (e: Exception) {
                onError?.invoke(e)
            }
        }
    }

}