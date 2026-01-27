package de.thm.mni.tuthor

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import de.thm.mni.tuthor.screens.LoginScreen
import de.thm.mni.tuthor.screens.RegisterScreenMultiStep
import de.thm.mni.tuthor.viewModels.AuthViewModel

@Composable
fun LoginNav(authViewModel: AuthViewModel) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Login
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
    }
}
