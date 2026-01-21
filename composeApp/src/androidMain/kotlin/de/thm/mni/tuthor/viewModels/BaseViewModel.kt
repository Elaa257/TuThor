package de.thm.mni.tuthor.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import de.thm.mni.tuthor.util.LoadingManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

abstract class BaseViewModel: ViewModel() {

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    init {
        LoadingManager.registerLoader(_isLoading)
    }

    protected fun showLoading() { _isLoading.value = true }
    protected fun hideLoading() { _isLoading.value = false }

    protected fun setLoadingState(state: Boolean) {
        if(state) _isLoading.value = true
        else _isLoading.value = false
    }
    protected fun <T> loadItems(
        loader: suspend () -> T,
        target: MutableStateFlow<T>,
        onError: ((Throwable) -> Unit)? = null
    ) {
        viewModelScope.launch {
            showLoading()
            try {
                target.value = loader()
            } catch (e: Exception) {
                onError?.invoke(e)
            } finally {
                hideLoading()
            }
        }
    }

    protected fun <T> loadItem(
        loader: suspend () -> T,
        target: MutableStateFlow<T?>,
        onError: ((Throwable) -> Unit)? = null
    ) {
        viewModelScope.launch {
            showLoading()
            try {
                target.value = loader()
            } catch (e: Exception) {
                onError?.invoke(e)
            } finally {
                hideLoading()
            }
        }
    }
}