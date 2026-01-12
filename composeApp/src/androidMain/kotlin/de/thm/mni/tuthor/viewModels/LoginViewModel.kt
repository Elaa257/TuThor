package de.thm.mni.tuthor.viewModels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class LoginViewModel : ViewModel() {
    var email by mutableStateOf("")
        private set

    var password by mutableStateOf("")
        private set

    var passwordVisible by mutableStateOf(false)
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun onEmailChange(newEmail: String) {
        email = newEmail
    }

    fun onPasswordChange(newPassword: String) {
        password = newPassword
    }

    fun togglePasswordVisibility() {
        passwordVisible = !passwordVisible
    }

    fun login(onSuccess: () -> Unit) {
        if (email.isBlank() || password.isBlank()) {
            errorMessage = "E-Mail und Passwort dürfen nicht leer sein"
            return
        }

        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                // TODO: Backend-Connection
                // val response = backend.login(email, password)
                // if (response.success) onSuccess()

                // Simuliert Backend
                kotlinx.coroutines.delay(1000)
                onSuccess()
            } catch (e: Exception) {
                errorMessage = "Login fehlgeschlagen: ${e.message}" /*TODO: make user friendly*/
            } finally {
                isLoading = false
            }
        }
    }
}
