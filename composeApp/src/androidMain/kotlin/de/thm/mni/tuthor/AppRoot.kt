package de.thm.mni.tuthor

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import de.thm.mni.tuthor.components.LoadingOverlay
import de.thm.mni.tuthor.viewModels.AuthViewModel
import org.koin.compose.koinInject

@Composable
fun AppRoot() {
    val authViewModel: AuthViewModel = koinInject()
    val authState by authViewModel.authState.collectAsState()

    LoadingOverlay(authState is AuthState.Loading) {
        AppNavGraph(
            authState = authState,
            authViewModel = authViewModel
        )
    }
}
