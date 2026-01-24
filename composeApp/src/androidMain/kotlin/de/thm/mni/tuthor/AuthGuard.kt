package de.thm.mni.tuthor

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect

@Composable
fun AuthGuard(
    authState: AuthState,
    onNotLoggedIn: () -> Unit,
    content: @Composable () -> Unit
) {
    if (authState is AuthState.LoggedIn) {
        content()
    }

    LaunchedEffect(authState) {
        if (authState !is AuthState.LoggedIn) {
            onNotLoggedIn()
        }
    }
}