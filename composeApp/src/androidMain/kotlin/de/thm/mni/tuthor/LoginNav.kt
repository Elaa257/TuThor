package de.thm.mni.tuthor

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import de.thm.mni.tuthor.screens.LoginScreen
import de.thm.mni.tuthor.screens.RegisterScreenMultiStep
import de.thm.mni.tuthor.viewModels.AuthViewModel

@Composable
fun LoginNav(authViewModel: AuthViewModel) {
    val navController = rememberNavController()

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing
    ) { padding ->

            NavHost(
                navController = navController,
                startDestination = Login,
                modifier = Modifier.padding(padding)
            ) {
                composable<Login> {
                    LoginScreen(
                        authViewModel = authViewModel,
                        onLoginSuccess = { email, password ->
                            authViewModel.login(email, password)
                        },
                        onRegisterClick = {navController.navigate(Register)}
                    )
                }

                composable<Register> {
                    RegisterScreenMultiStep(
                        authViewModel = authViewModel,
                        onRegisterSuccess = { input, url ->
                            authViewModel.register(input, url)
                        },
                        onLoginClick = {navController.navigate(Login)}
                    )
                }
            }
    }
}
