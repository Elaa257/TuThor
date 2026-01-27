package de.thm.mni.tuthor.viewModels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import de.thm.mni.tuthor.AuthEventBus
import de.thm.mni.tuthor.AuthManager
import de.thm.mni.tuthor.AuthState
import de.thm.mni.tuthor.AuthStorage
import de.thm.mni.tuthor.Route
import de.thm.mni.tuthor.dto.CreateUserDTO
import de.thm.mni.tuthor.repositories.AuthRepo
import de.thm.mni.tuthor.repositories.ImageUploadRepo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(
    private val authRepository: AuthRepo,
    private val authStorage: AuthStorage
    private val authStorage: AuthStorage,
    private val imageUploadRepo: ImageUploadRepo
) : BaseViewModel() {

    private val _authState = MutableStateFlow<AuthState>(AuthState.LoggedOut)
    val authState = _authState.asStateFlow()

    var pendingRoute: Route? = null

    var errorMessage: String? by mutableStateOf(null)
        private set

    init {
        viewModelScope.launch {
            AuthEventBus.logout.collect {
                performLogout()
            }
        }

        viewModelScope.launch {
            loadTokenOnAppStart()
        }
    }

    private suspend fun performLogout() {
        authStorage.clearToken()
        AuthManager.token = null
        _authState.value = AuthState.LoggedOut
    }

    private suspend fun loadTokenOnAppStart() {
        showLoading()
        val token = authStorage.getToken()
        if (token != null) {
            AuthManager.token = token
            _authState.value = AuthState.LoggedIn
        } else {
            _authState.value = AuthState.LoggedOut
        }
        hideLoading()
    }

    fun requireLogin(target: Route) {
        pendingRoute = target
    }


    fun login(
        email: String,
        password: String,
        onSuccess: (() -> Unit)? = null
    ) {
        if (email.isBlank() || password.isBlank()) {
            errorMessage = "E-Mail und Passwort dürfen nicht leer sein"
            return
        }

        viewModelScope.launch {
            showLoading()
            errorMessage = null

            try {
                val response = authRepository.login(email, password)

                if (response != null) {
                    AuthManager.token = response.token
                    authStorage.saveToken(response.token)

                    _authState.value = AuthState.LoggedIn

                    onSuccess?.invoke()
                }
            } catch (_: Exception) {
                errorMessage = "Login fehlgeschlagen"
                _authState.value = AuthState.LoggedOut
            } finally {
                pendingRoute = null
                hideLoading()
            }
        }
    }

    fun register(request: CreateUserDTO, imageUrl: String?, onSuccess: (() -> Unit)? = null) {
        viewModelScope.launch {
            errorMessage = null
            showLoading()
            try {
                val response = authRepository.register(request)

                if (response != null) {
                    AuthManager.token = response.token
                    authStorage.saveToken(response.token)

                    _authState.value = AuthState.LoggedIn

                    if(imageUrl != null) {
                        imageUploadRepo.uploadImage(imageUrl)
                    }

                    onSuccess?.invoke()
                }
            } catch (_: Exception) {
                errorMessage = "Registrierung fehlgeschlagen"
                _authState.value = AuthState.LoggedOut
            } finally {
                pendingRoute = null
                hideLoading()
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            performLogout()
        }
    }

    fun deleteProfile(userId: Int, onSuccess: () -> Unit) {
        viewModelScope.launch {
            showLoading()
            errorMessage = null
            try {
                val response = authRepository.deleteUser(userId)
                if (response) {
                    logout()
                    onSuccess()
                }
            } catch (_: Exception) {
                errorMessage = "Account konnte nicht gelöscht werden"
            } finally {
                hideLoading()
            }
        }
    }
}