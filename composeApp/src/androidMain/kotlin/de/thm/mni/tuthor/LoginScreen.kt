package de.thm.mni.tuthor

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import de.thm.mni.tuthor.components.TuThorButton
import de.thm.mni.tuthor.components.TuThorText
import de.thm.mni.tuthor.components.TuThorTextField
import de.thm.mni.tuthor.viewModels.AuthViewModel
import de.thm.mni.tuthor.viewModels.LoginViewModel

@Composable
fun LoginScreen(
    navController: NavController,
    viewModel: LoginViewModel = viewModel(),
    authViewModel: AuthViewModel
) {
    val email by remember { viewModel::email }
    val password by remember { viewModel::password }
    val passwordVisible by remember { viewModel::passwordVisible }
    val isLoading by remember { viewModel::isLoading }
    val errorMessage by remember { viewModel::errorMessage }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Spacer(Modifier.height(80.dp))

            // Logo
            Image(
                painter = painterResource(id = R.drawable.logo),
                contentDescription = "Logo",
                modifier = Modifier
                    .size(120.dp)
            )

            Spacer(Modifier.height(32.dp))

            Text(/*TODO: tuthortext*/
                text = "Willkommen zurück!",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(Modifier.height(8.dp))

            Text(/*TODO: tuthortext*/
                text = "Melde dich mit deinem Konto an",
                color = MaterialTheme.colorScheme.onSecondary,
                style = MaterialTheme.typography.bodyLarge
            )

            Spacer(Modifier.height(32.dp))

            TuThorText(text = "E-Mail")

            Spacer(Modifier.height(6.dp))

            TuThorTextField(
                value = email,
                onValueChange = { viewModel.onEmailChange(it) }
            )

            Spacer(Modifier.height(20.dp))

            TuThorText(text = "Passwort")

            Spacer(Modifier.height(6.dp))

            TuThorTextField(
                value = password,
                onValueChange = { viewModel.onPasswordChange(it) },
                visualTransformation =
                    if (passwordVisible) VisualTransformation.None
                    else PasswordVisualTransformation(),
                trailingIcon = {
                    Icon(
                        painter = painterResource(R.drawable.eye),
                        "Show/Hide password",
                        modifier = Modifier.clickable { viewModel.togglePasswordVisibility() }
                    )
                },
            )

            Spacer(Modifier.height(30.dp))

            errorMessage?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }

            Spacer(Modifier.height(10.dp))

            // LOGIN BUTTON
            TuThorButton(
                text = if (isLoading) "Bitte warten..." else "Einloggen",
                backgroundColor = MaterialTheme.colorScheme.primary,
                shape = MaterialTheme.shapes.small,
                onClick = {
                    viewModel.login {
                        authViewModel.login()
                        val redirect = authViewModel.redirectRoute ?: "home"
                        authViewModel.redirectRoute = null
                        navController.navigate(redirect) {
                            popUpTo("login") { inclusive = true }
                        }
                    }
                },
                enabled = !isLoading
            )

            Spacer(Modifier.height(20.dp))

            // REGISTER
            Row {
                /*TODO: tuthortext*/
                Text("Neu hier?", color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f))
                Spacer(Modifier.width(6.dp))
                /*TODO: tuthortext*/
                Text(
                    text = "Konto erstellen",
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable {
                        navController.navigate("register")
                    }
                )
            }
        }
    }
}
