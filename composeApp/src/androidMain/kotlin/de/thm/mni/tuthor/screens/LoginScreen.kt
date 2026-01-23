package de.thm.mni.tuthor.screens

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
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import de.thm.mni.tuthor.Home
import de.thm.mni.tuthor.R
import de.thm.mni.tuthor.Route
import de.thm.mni.tuthor.components.TuThorButton
import de.thm.mni.tuthor.components.TuThorText
import de.thm.mni.tuthor.components.TuThorTextField
import de.thm.mni.tuthor.viewModels.AuthViewModel
import de.thm.mni.tuthor.viewModels.LoginViewModel
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject

@Composable
fun LoginScreen(
    onRegisterClick: () -> Unit,
    onLoginSuccess: (Route) -> Unit,
    viewModel: LoginViewModel = koinViewModel(),
    authViewModel: AuthViewModel = koinInject()
) {
    val email = viewModel.email
    val password = viewModel.password
    val passwordVisible = viewModel.passwordVisible
    val errorMessage = viewModel.errorMessage
    val authErrorMessage = authViewModel.errorMessage

    val isLoading by viewModel.isLoading.collectAsState()
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Spacer(Modifier.height(80.dp))

            Image(
                painter = painterResource(id = R.drawable.logo),
                contentDescription = "Logo",
                modifier = Modifier
                    .size(120.dp)
            )

            Spacer(Modifier.height(32.dp))

            TuThorText(
                text = "Willkommen zurück!",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(Modifier.height(8.dp))

            TuThorText(
                text = "Melde dich mit deinem Konto an",
                textColor = MaterialTheme.colorScheme.onSurfaceVariant,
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
                    IconButton(
                        onClick = { viewModel.togglePasswordVisibility() }
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.eye),
                            "Show/Hide password"
                        )
                    }
                },
            )

            Spacer(Modifier.height(30.dp))

            errorMessage?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }

            authErrorMessage?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }

            Spacer(Modifier.height(10.dp))

            // LOGIN BUTTON
            TuThorButton(
                text = if (isLoading) "Bitte warten..." else "Einloggen",
                backgroundColor = MaterialTheme.colorScheme.primary,
                shape = MaterialTheme.shapes.small,
                enabled = !isLoading,
            ) {
                authViewModel.login(email, password, context) {
                    val redirect = authViewModel.redirectRoute ?: Home
                    authViewModel.redirectRoute = null
                    onLoginSuccess(redirect)
                }
            }

            Spacer(Modifier.height(20.dp))

            // REGISTER
            Row {
                TuThorText(text = "Neu hier?", textColor = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.width(6.dp))
                TuThorText(
                    text = "Konto erstellen",
                    textColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable {onRegisterClick()}
                )
            }
        }
    }
}
