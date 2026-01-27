package de.thm.mni.tuthor

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import de.thm.mni.tuthor.components.LoadingOverlay
import de.thm.mni.tuthor.screens.LoginScreen
import de.thm.mni.tuthor.screens.RegisterScreenMultiStep
import de.thm.mni.tuthor.util.LoadingManager
import de.thm.mni.tuthor.viewModels.AuthViewModel

@Composable
fun LoginNav(authViewModel: AuthViewModel) {
    val navController = rememberNavController()

    val isLoading by LoadingManager.isLoading.collectAsState()

    LoadingOverlay(isLoading = isLoading) {
        Scaffold { padding ->

            NavHost(
                navController = navController,
                startDestination = Login,
                modifier = Modifier.padding(padding)
            ) {
                composable<Login> {
                    LoginScreen(
                        onLoginSuccess = { email, password ->
                            authViewModel.login(email, password)
                        },
                        onRegisterClick = {navController.navigate(Register)}
                    )
                }

                composable<Register> {
                    RegisterScreenMultiStep(
                        onRegisterSuccess = { input, url ->
                            authViewModel.register(input, url)
                        },
                        onLoginClick = {navController.navigate(Login)}
                    )
                }
            }}
    }


}
