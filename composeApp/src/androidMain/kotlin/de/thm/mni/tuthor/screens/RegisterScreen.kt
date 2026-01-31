package de.thm.mni.tuthor.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil3.compose.rememberAsyncImagePainter
import de.thm.mni.tuthor.R
import de.thm.mni.tuthor.components.ImageUploader
import de.thm.mni.tuthor.components.PasswordRuleItem
import de.thm.mni.tuthor.components.SmallButton
import de.thm.mni.tuthor.components.TuThorDropdown
import de.thm.mni.tuthor.components.TuThorText
import de.thm.mni.tuthor.components.TuThorTextField
import de.thm.mni.tuthor.dto.CreateUserDTO
import de.thm.mni.tuthor.types.PasswordRule
import de.thm.mni.tuthor.viewModels.AuthViewModel
import de.thm.mni.tuthor.viewModels.RegisterViewModel
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreenMultiStep(
    onLoginClick: () -> Unit,
    onRegisterSuccess: (CreateUserDTO, String?) -> Unit,
    viewModel : RegisterViewModel = koinViewModel(),
    authViewModel: AuthViewModel = koinInject()
) {
    var step by remember { mutableStateOf(1) }

    val universities by viewModel.universities.collectAsState()
    val fieldsOfStudy by viewModel.fieldsOfStudy.collectAsState()

    val isLoading by viewModel.isLoading.collectAsState()

    // Personal information
    val firstName = viewModel.firstName
    val lastName = viewModel.lastName

    // Study information
    val selectedUniversity = viewModel.university.collectAsState()
    val selectedFieldOfStudy = viewModel.fieldOfStudy.collectAsState()

    // Account
    val email = viewModel.email
    val password = viewModel.password
    val passwordVisible = viewModel.passwordVisible
    val confirmPassword = viewModel.confirmPassword
    val confirmPasswordVisible = viewModel.confirmPasswordVisible

    val errorMessage = viewModel.errorMessage

    val authError = authViewModel.errorMessage

    // Profile image
    val profileImageUri = viewModel.profileImageUri

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {

            Spacer(Modifier.height(40.dp))

            Image(
                painter = painterResource(id = R.drawable.logo),
                contentDescription = "Logo",
                modifier = Modifier
                    .size(120.dp)
            )

            Spacer(Modifier.height(32.dp))

            TuThorText(
                text = "Willkommen bei TuThor!",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(bottom = 24.dp)
            )
        }

        when (step) {
            1 -> {
                item {
                    TuThorText(
                        text = "Erstelle dein Konto",
                        style = MaterialTheme.typography.titleMedium,
                    )

                    Spacer(Modifier.height(45.dp))

                    // Schritt 1: Persönliche Infos
                    TuThorText(text = "Persönliche Infos",
                        textColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelMedium,)


                    Spacer(Modifier.height(16.dp))

                    TuThorText(text = "Vorname")
                    Spacer(Modifier.height(6.dp))

                    TuThorTextField(
                        value = firstName,
                        onValueChange = { viewModel.onFirstNameChange(it) }
                    )
                    Spacer(Modifier.height(16.dp))

                    TuThorText(text = "Nachname")
                    Spacer(Modifier.height(6.dp))
                    TuThorTextField(
                        value = lastName,
                        onValueChange = { viewModel.onLastNameChange(it) }
                    )

                    Spacer(Modifier.height(30.dp))

                    Row(
                        horizontalArrangement = Arrangement.End,
                        modifier = Modifier.fillMaxWidth()) {
                        SmallButton(
                            text = "Weiter",
                            backgroundColor = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.labelMedium,
                            onClick = { step = 2 }
                        )
                    }

                    Spacer(Modifier.height(20.dp))

                    // LOGIN
                    Row {
                        Text("Schon dabei?", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.width(6.dp))
                        TuThorText(
                            text = "Anmelden",
                            textColor = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.clickable {
                                authViewModel.clearError()
                                onLoginClick()
                            }
                        )
                    }
                }
            }
            2 -> {
                item {
                    // Schritt 2: Studieninfos
                    Spacer(Modifier.height(20.dp))

                    TuThorText(text = "Studieninformationen",
                        textColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelMedium,)
                    Spacer(Modifier.height(16.dp))

                    TuThorText(text = "Bildungseinrichtung")
                    Spacer(Modifier.height(6.dp))

                    TuThorDropdown(
                        value = selectedUniversity.value?.name ?: "",
                        options = universities,
                        labelProvider = {it.name},
                        onClick = {
                            viewModel.onUniversityChange(it)
                        }
                    )

                    Spacer(Modifier.height(16.dp))

                    TuThorText(text = "Studiengang")
                    Spacer(Modifier.height(6.dp))

                    TuThorDropdown(
                        value = selectedFieldOfStudy.value?.name ?: "",
                        options = fieldsOfStudy,
                        labelProvider = {it.name},
                        onClick = {
                            viewModel.onFieldOfStudyChange(it)
                        }
                    )

                    Spacer(Modifier.height(30.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        SmallButton(
                            text = "Zurück",
                            backgroundColor = MaterialTheme.colorScheme.primaryContainer,
                            style = MaterialTheme.typography.labelMedium,
                            onClick = { step = 1 },
                            textColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        SmallButton(
                            text = "Weiter",
                            backgroundColor = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.labelMedium,
                            onClick = { step = 3 }
                        )
                    }
                }
            }
            3 -> {
                item {
                    // Schritt 3: Account & Passwort
                    Spacer(Modifier.height(20.dp))

                    TuThorText(text = "Account erstellen",
                        textColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelMedium,)
                    Spacer(Modifier.height(16.dp))

                    TuThorText(text = "E-Mail")
                    Spacer(Modifier.height(6.dp))
                    TuThorTextField(
                        value = email,
                        onValueChange = { viewModel.onEmailChange(it) }
                    )

                    Spacer(Modifier.height(16.dp))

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
                                    contentDescription = "Passwort sichtbar/unsichtbar"
                                )
                            }
                        }
                    )
                    Spacer(Modifier.height(6.dp))
                    Column {
                        PasswordRule.entries.forEach { rule ->
                            PasswordRuleItem(
                                rule = rule,
                                fulfilled = viewModel.passwordRuleStates[rule] == true
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    TuThorText(text = "Passwort wiederholen")
                    Spacer(Modifier.height(6.dp))
                    TuThorTextField(
                        value = confirmPassword,
                        onValueChange = { viewModel.onConfirmPasswordChange(it) },
                        visualTransformation =
                            if (confirmPasswordVisible) VisualTransformation.None
                            else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(
                                onClick = { viewModel.toggleConfirmPasswordVisibility() }
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.eye),
                                    contentDescription = "Passwortwiederholung sichtbar/unsichtbar"
                                )
                            }
                        }
                    )

                    Spacer(Modifier.height(30.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        SmallButton(
                            text = "Zurück",
                            backgroundColor = MaterialTheme.colorScheme.primaryContainer,
                            enabled = !isLoading,
                            style = MaterialTheme.typography.labelMedium,
                            onClick = { step = 2 },
                            textColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        SmallButton(
                            text = "Weiter",
                            backgroundColor = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.labelMedium,
                            onClick = { step = 4 }
                        )
                    }
                }
            }
            4 -> {
                item {
                    // Schritt 4: Profilbild
                    Spacer(Modifier.height(20.dp))

                    TuThorText(text = "Foto hinzufügen",
                        textColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelMedium,)

                    Spacer(Modifier.height(16.dp))

                    TuThorText(text = "Ein Profilbild hilft dir, schneller ein Nachhilfe-Match zu finden. Du kannst es später ändern.",
                        textColor = MaterialTheme.colorScheme.onSurfaceVariant,  textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(30.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Image-Preview
                        Box(
                            modifier = Modifier
                                .size(150.dp)
                                .clip(CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (profileImageUri != null) {
                                Image(
                                    painter = rememberAsyncImagePainter(profileImageUri),
                                    contentDescription = "Profilbild Vorschau",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.AccountCircle ,
                                    contentDescription = "Platzhalter",
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }

                    ImageUploader(
                        onSelected = {
                                uri ->
                            viewModel.onProfileImageSelected(uri.toString())
                        }
                    )

                    errorMessage?.let {
                        Text(it, color = MaterialTheme.colorScheme.error)
                    }

                    authError?.let {
                        Text(it, color = MaterialTheme.colorScheme.error)
                    }

                    Spacer(Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        SmallButton(
                            text = "Zurück",
                            backgroundColor = MaterialTheme.colorScheme.primaryContainer,
                            enabled = !isLoading,
                            style = MaterialTheme.typography.labelMedium,
                            onClick = { step = 3 },
                            textColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        SmallButton(
                            text = if (isLoading) "Bitte warten..." else "Registrieren",
                            backgroundColor = MaterialTheme.colorScheme.primary,
                            enabled = !isLoading && viewModel.isPasswordValid(),
                            style = MaterialTheme.typography.labelMedium,
                            onClick = {
                                viewModel.register { request, url ->
                                    onRegisterSuccess(request, url)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}