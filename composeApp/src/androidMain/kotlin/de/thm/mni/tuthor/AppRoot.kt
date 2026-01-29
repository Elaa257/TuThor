package de.thm.mni.tuthor

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import de.thm.mni.tuthor.auth.AuthState
import de.thm.mni.tuthor.components.LoadingOverlay
import de.thm.mni.tuthor.util.LoadingManager
import de.thm.mni.tuthor.viewModels.AuthViewModel
import org.koin.compose.koinInject

@Composable
fun AppRoot() {
    val authViewModel: AuthViewModel = koinInject()
    val authState by authViewModel.authState.collectAsState()

    val isLoading by LoadingManager.isLoading.collectAsState()

    LoadingOverlay(
        isLoading
    ) {
        when (authState) {
            AuthState.LoggedOut -> LoginNav(authViewModel)
            AuthState.LoggedIn -> AppNav(authViewModel)
            AuthState.Loading -> Unit
        }
    }
}
