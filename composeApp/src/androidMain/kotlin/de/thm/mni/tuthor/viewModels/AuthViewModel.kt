package de.thm.mni.tuthor.viewModels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

class AuthViewModel : ViewModel() {
    var isLoggedIn by mutableStateOf(false)
        private set

    var redirectRoute: String? = null

    fun login() {
        isLoggedIn = true
    }

    fun logout() {
        isLoggedIn = false
        redirectRoute = null
    }
}
