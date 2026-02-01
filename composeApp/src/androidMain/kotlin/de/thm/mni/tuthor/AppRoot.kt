package de.thm.mni.tuthor

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
            AuthState.Loading -> SplashScreen()
        }
    }
}

@Composable
private fun SplashScreen() {
    Box(Modifier.fillMaxSize(), Alignment.Center) {
        CircularProgressIndicator()
    }
}
