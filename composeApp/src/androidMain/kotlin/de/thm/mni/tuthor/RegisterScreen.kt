package de.thm.mni.tuthor

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil3.compose.rememberAsyncImagePainter
import de.thm.mni.tuthor.components.PasswordRuleItem
import de.thm.mni.tuthor.components.SmallButton
import de.thm.mni.tuthor.components.TuThorText
import de.thm.mni.tuthor.components.TuThorTextField
import de.thm.mni.tuthor.types.PasswordRule
import de.thm.mni.tuthor.viewModels.AuthViewModel
import de.thm.mni.tuthor.viewModels.RegisterViewModel

@Composable
fun RegisterScreenMultiStep(
    navController: NavController,
    viewModel : RegisterViewModel = viewModel(),
    authViewModel : AuthViewModel
) {
    var step by remember { mutableStateOf(1) }

    // Personal information
    val firstName by remember { viewModel::firstName }
    val lastName by remember { viewModel::lastName }

    // Study information
    val fieldOfStudy by remember { viewModel::fieldOfStudy }
    val university by remember { viewModel::university }

    // Account
    val email by remember { viewModel::email }
    val password by remember { viewModel::password }
    val passwordVisible by remember { viewModel::passwordVisible }
    val confirmPassword by remember { viewModel::confirmPassword }
    val confirmPasswordVisible by remember { viewModel::confirmPasswordVisible }
    val isLoading by remember { viewModel::isLoading }
    val errorMessage by remember { viewModel::errorMessage }

    // Profile image

    var profileImageUri by remember { mutableStateOf<Uri?>(null) } /*TODO: replace*/
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        profileImageUri = uri
    }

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

            /*TODO: tuthortext*/
            Text(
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
                        textColor = MaterialTheme.colorScheme.onSecondary,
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
                        Text("Schon dabei?", color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f))
                        Spacer(Modifier.width(6.dp))
                        Text(/*TODO: tuthortext*/
                            text = "Anmelden",
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.clickable {
                                navController.navigate("login")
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
                        textColor = MaterialTheme.colorScheme.onSecondary,
                        style = MaterialTheme.typography.labelMedium,)
                    Spacer(Modifier.height(16.dp))

                    TuThorText(text = "Bildungseinrichtung")
                    Spacer(Modifier.height(6.dp))

                    TuThorTextField(
                        value = university,
                        onValueChange = { viewModel.onUniversityChange(it) }
                    )

                    Spacer(Modifier.height(16.dp))

                    TuThorText(text = "Studiengang")
                    Spacer(Modifier.height(6.dp))
                    TuThorTextField(
                        value = fieldOfStudy,
                        onValueChange = { viewModel.onFieldOfStudyChange(it) }
                    )

                    Spacer(Modifier.height(30.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        SmallButton(
                            text = "Zurück",
                            backgroundColor = MaterialTheme.colorScheme.tertiaryContainer,
                            textColor = MaterialTheme.colorScheme.onTertiaryContainer,
                            style = MaterialTheme.typography.labelMedium,
                            onClick = { step = 1 }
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
                    // Schritt 3: Account & Passwort + Profilbild
                    Spacer(Modifier.height(20.dp))

                    TuThorText(text = "Account erstellen",
                        textColor = MaterialTheme.colorScheme.onSecondary,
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
                            Icon(
                                painter = painterResource(R.drawable.eye),
                                contentDescription = "TogglePasswordVisibility",
                                modifier = Modifier.clickable { viewModel.togglePasswordVisibility() }
                            )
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
                            Icon(
                                painter = painterResource(R.drawable.eye),
                                contentDescription = "ToggleConfirmPasswordVisibility",
                                modifier = Modifier.clickable { viewModel.toggleConfirmPasswordVisibility() }
                            )
                        }
                    )

                    Spacer(Modifier.height(30.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        SmallButton(
                            text = "Zurück",
                            backgroundColor = MaterialTheme.colorScheme.tertiaryContainer,
                            textColor = MaterialTheme.colorScheme.onTertiaryContainer,
                            style = MaterialTheme.typography.labelMedium,
                            onClick = { step = 2 },
                            enabled = !isLoading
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

                    TuThorText(text = "Profilbild hinzufügen",
                        textColor = MaterialTheme.colorScheme.onSecondary,
                        style = MaterialTheme.typography.labelMedium,)
                    Spacer(Modifier.height(30.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Image-Preview
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .clip(CircleShape)
                                .clickable {
                                    imagePickerLauncher.launch("image/*")
                                },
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
                                    imageVector = Icons.Default.AddCircle ,
                                    contentDescription = "Bild hinzufügen",
                                    modifier = Modifier.size(80.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(30.dp))

                    errorMessage?.let {
                        Text(it, color = MaterialTheme.colorScheme.error)
                    }

                    Spacer(Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        SmallButton(
                            text = "Zurück",
                            backgroundColor = MaterialTheme.colorScheme.tertiaryContainer,
                            textColor = MaterialTheme.colorScheme.onTertiaryContainer,
                            style = MaterialTheme.typography.labelMedium,
                            onClick = { step = 3 },
                            enabled = !isLoading
                        )
                        SmallButton(
                            text = if (isLoading) "Bitte warten..." else "Registrieren",
                            backgroundColor = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.labelMedium,
                            onClick = {
                                viewModel.register {
                                    authViewModel.login()
                                    val redirect = authViewModel.redirectRoute ?: "home"
                                    authViewModel.redirectRoute = null
                                    navController.navigate(redirect) {
                                        popUpTo("register") { inclusive = true }
                                    }
                                }
                            },
                            enabled = !isLoading && viewModel.isPasswordValid()
                        )
                    }
                }
            }
        }
    }
}