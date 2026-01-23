package de.thm.mni.tuthor.viewModels

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import de.thm.mni.tuthor.AuthManager
import de.thm.mni.tuthor.AuthStorage
import de.thm.mni.tuthor.Route
import de.thm.mni.tuthor.repositories.LoginRepo
import kotlinx.coroutines.launch

/*TODO?
   class AuthViewModel(
    application: Application
) : AndroidViewModel(application*/
class AuthViewModel(
    private val loginRepo: LoginRepo
) : BaseViewModel() {

    var isLoggedIn by mutableStateOf(false)
        private set

    var redirectRoute: Route? = null

    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun loadTokenOnAppStart(context: Context) {
        viewModelScope.launch {
            val token = AuthStorage.getToken(context)
            AuthManager.token = token
            isLoggedIn = token != null
        }
    }

    fun login(email: String, password: String, context: Context, onSuccess: () -> Unit) {
        if (email.isBlank() || password.isBlank()) {
            errorMessage = "E-Mail und Passwort dürfen nicht leer sein"
            return
        }

        viewModelScope.launch {
            showLoading()
            errorMessage = null
            try {
                val response = loginRepo.login(email, password)
                if (response != null) {
                    AuthManager.token = response.token
                    AuthStorage.saveToken(context, response.token)
                    isLoggedIn = true
                    onSuccess()
                }
            } catch (e: Exception) {
                errorMessage = "Login fehlgeschlagen: ${e.message}"
            } finally {
                hideLoading()
            }
        }
    }

    fun logout(context: Context) {
        viewModelScope.launch {
            AuthManager.token = null
            AuthStorage.clearToken(context)
        }
        isLoggedIn = false
        redirectRoute = null
    }

    fun loadToken(context: Context) {
        viewModelScope.launch {
            AuthManager.token = AuthStorage.getToken(context)
        }
    }

    fun deleteProfile(context: Context, userId: Int, onSuccess: () -> Unit) {
        viewModelScope.launch {
            showLoading()
            errorMessage = null
            try {
                val response = loginRepo.deleteUser(userId)
                if (response) {
                    logout(context)
                    onSuccess()
                }
            } catch (e: Exception) {
                errorMessage = "Account löschen fehlgeschlagen: ${e.message}"
            } finally {
                hideLoading()
            }
        }
    }
}
