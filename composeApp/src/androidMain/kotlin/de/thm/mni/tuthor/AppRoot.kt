package de.thm.mni.tuthor

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import de.thm.mni.tuthor.auth.AuthState
import de.thm.mni.tuthor.components.LoadingOverlay
import de.thm.mni.tuthor.screens.OfflineScreen
import de.thm.mni.tuthor.util.LoadingManager
import de.thm.mni.tuthor.viewModels.AuthViewModel
import org.koin.compose.koinInject

@Composable
fun AppRoot() {
    val authViewModel: AuthViewModel = koinInject()
    val authState by authViewModel.authState.collectAsState()

    var showOfflineScreen by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        ConnectivityEventBus.serverOffline.collect {
            showOfflineScreen = true
        }
    }

    LaunchedEffect(showOfflineScreen) {
        if (!showOfflineScreen) {
            if (!isServerReachable()) {
                ConnectivityEventBus.triggerServerOffline()
            }
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(30_000)
            if (!isServerReachable()) {
                ConnectivityEventBus.triggerServerOffline()
            }
        }
    }

    val isLoading by LoadingManager.isLoading.collectAsState()


    if (showOfflineScreen) {
        OfflineScreen(
            onRetry = {
                showOfflineScreen = false
            }
        )
    } else {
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
}

@Composable
private fun SplashScreen() {
    Box(Modifier.fillMaxSize(), Alignment.Center) {
        CircularProgressIndicator()
    }
}
