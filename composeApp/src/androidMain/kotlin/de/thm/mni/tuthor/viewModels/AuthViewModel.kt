package de.thm.mni.tuthor.viewModels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import de.thm.mni.tuthor.ConnectivityEventBus
import de.thm.mni.tuthor.auth.AuthEventBus
import de.thm.mni.tuthor.auth.AuthManager
import de.thm.mni.tuthor.auth.AuthState
import de.thm.mni.tuthor.auth.AuthStorage
import de.thm.mni.tuthor.dto.CreateUserDTO
import de.thm.mni.tuthor.isServerReachable
import de.thm.mni.tuthor.repositories.AuthRepo
import de.thm.mni.tuthor.repositories.ImageUploadRepo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.koin.core.context.GlobalContext
import org.koin.core.qualifier.named

class AuthViewModel(
    private val authRepository: AuthRepo,
    private val authStorage: AuthStorage,
    private val imageUploadRepo: ImageUploadRepo
) : BaseViewModel() {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Loading)
    val authState = _authState.asStateFlow()

    var errorMessage: String? by mutableStateOf(null)
        private set

    init {
        checkConnection()

        viewModelScope.launch {
            AuthEventBus.logout.collect {
                performLogout()
            }
        }

        viewModelScope.launch {
            loadTokenOnAppStart()
        }
    }

    fun checkConnection() {
        viewModelScope.launch {
            if (!isServerReachable()) {
                ConnectivityEventBus.triggerServerOffline()
            }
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

    private fun openUserScope() {
        val koin = GlobalContext.get()
        if (koin.getScopeOrNull("user_scope") == null) {
            koin.createScope("user_scope", named("USER_SCOPE"))
        }
    }

    fun clearError() {
        errorMessage = null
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
            clearError()

            try {
                val response = authRepository.login(email, password)

                if (response != null) {
                    AuthManager.token = response.token
                    authStorage.saveToken(response.token)

                    openUserScope()
                    _authState.value = AuthState.LoggedIn

                    onSuccess?.invoke()
                }
            } catch (e: IllegalStateException) {
                errorMessage = e.message ?: "Login fehlgeschlagen"
                _authState.value = AuthState.LoggedOut
            } catch (_: Exception) {
                errorMessage = "Unbekannter Fehler - versuche es später"
                _authState.value = AuthState.LoggedOut
            } finally {
                hideLoading()
            }
        }
    }

    fun register(request: CreateUserDTO, imageUrl: String?, onSuccess: (() -> Unit)? = null) {
        viewModelScope.launch {
            clearError()
            showLoading()
            try {
                val response = authRepository.register(request)

                if (response != null) {
                    AuthManager.token = response.token
                    authStorage.saveToken(response.token)

                    openUserScope()
                    _authState.value = AuthState.LoggedIn

                    if(imageUrl != null) {
                        imageUploadRepo.uploadImage(imageUrl)
                    }

                    onSuccess?.invoke()
                }
            } catch (e: IllegalStateException) {
                errorMessage = e.message ?: "Registrierung fehlgeschlagen"
                _authState.value = AuthState.LoggedOut
            } catch (_: Exception) {
                errorMessage = "Unbekannter Fehler - versuche es später"
                _authState.value = AuthState.LoggedOut
            } finally {
                hideLoading()
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            val koin = GlobalContext.get()
            koin.getScopeOrNull("user_scope")?.close()

            performLogout()
        }
    }

    fun deleteProfile(userId: Int) {
        viewModelScope.launch {
            showLoading()
            errorMessage = null
            try {
                val response = authRepository.deleteUser(userId)
                if (response) {
                    logout()
                }
            } catch (_: Exception) {
                errorMessage = "Account konnte nicht gelöscht werden"
            } finally {
                hideLoading()
            }
        }
    }
}