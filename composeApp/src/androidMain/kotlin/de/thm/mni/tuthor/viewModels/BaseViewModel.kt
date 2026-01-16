package de.thm.mni.tuthor.viewModels

import androidx.compose.runtime.MutableState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

abstract class BaseViewModel : ViewModel() {

    protected fun <T> loadItems(
        loader: suspend () -> List<T>,
        target: MutableState<List<T>>
    ) {
        viewModelScope.launch {
            target.value = loader()
        }
    }
}