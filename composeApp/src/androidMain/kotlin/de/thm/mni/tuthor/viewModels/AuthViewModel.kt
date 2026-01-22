package de.thm.mni.tuthor.viewModels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import de.thm.mni.tuthor.Route
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {
    var isLoggedIn by mutableStateOf(false)
        private set

    var redirectRoute: Route? = null

    fun login() {
        isLoggedIn = true
    }

    fun logout() {
        isLoggedIn = false
        redirectRoute = null
        /*TODO: api connection*/
    }

    fun deleteProfile(userId: Int) {
        logout()
        viewModelScope.launch {
            // TODO: implement
        }
    }
}
