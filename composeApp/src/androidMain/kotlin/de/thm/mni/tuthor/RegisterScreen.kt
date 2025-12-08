package de.thm.mni.tuthor

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.RemoveRedEye
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.thm.mni.tuthor.components.SmallButton
import de.thm.mni.tuthor.components.TuThorText
import de.thm.mni.tuthor.components.TuThorTextField
import de.thm.mni.tuthor.theme.TuThorBackground
import de.thm.mni.tuthor.theme.darkText
import de.thm.mni.tuthor.theme.lightText
import de.thm.mni.tuthor.theme.secondLightText
import de.thm.mni.tuthor.theme.tuThorGrey
import de.thm.mni.tuthor.theme.turquoiseAccent

@Composable
@Preview
fun RegisterScreenMultiStep(
    //onRegisterClick: (String, String, String, String, String, Uri?) -> Unit = { _, _, _, _, _, _ -> },
    onRegisterClick: () -> Unit = {},
    onLoginClick: () -> Unit = {},
) {
    var step by remember { mutableStateOf(1) }

    // Persönliche Infos
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }

    // Studieninfos
    var fieldOfStudy by remember { mutableStateOf("") }
    var university by remember { mutableStateOf("") }

    // Account
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPassword by remember { mutableStateOf("") }
    var confirmPasswordVisible by remember { mutableStateOf(false) }

    // Profilbild
    /*
    var profileImageUri by remember { mutableStateOf<Uri?>(null) }
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        profileImageUri = uri
    }*/

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(TuThorBackground)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Image(
                painter = painterResource(id = R.drawable.logo),
                contentDescription = "Logo",
                modifier = Modifier
                    .size(120.dp)
            )

            Spacer(Modifier.height(32.dp))

            Text(
                text = "Willkommen bei TuThor!",
                color = lightText,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 24.dp)
            )
/*
            TuThorText(
                text = "Erstelle dein Konto",
                textColor = secondLightText,
                fontSize = 20.sp
            )


 */
            //Spacer(Modifier.height(45.dp))
        }

        when (step) {
            1 -> {
                item {
                    TuThorText(
                        text = "Erstelle dein Konto",
                        fontSize = 20.sp
                    )

                    Spacer(Modifier.height(45.dp))

                    // Schritt 1: Persönliche Infos
                    TuThorText("Persönliche Infos", textColor = secondLightText, fontSize = 18.sp)
                    Spacer(Modifier.height(16.dp))

                    TuThorText(text = "Vorname")
                    Spacer(Modifier.height(6.dp))

                    TuThorTextField(
                        value = firstName,
                        onValueChange = { firstName = it }
                    )
                    Spacer(Modifier.height(16.dp))

                    TuThorText(text = "Nachname")
                    Spacer(Modifier.height(6.dp))
                    TuThorTextField(
                        value = lastName,
                        onValueChange = { lastName = it }
                    )

                    Spacer(Modifier.height(30.dp))

                    Row(
                        horizontalArrangement = Arrangement.End,
                        modifier = Modifier.fillMaxWidth()) {
                        SmallButton(
                            text = "Weiter",
                            backgroundColor = turquoiseAccent,
                            corners = 8.dp,
                            fontSize = 18.sp,
                            onClick = { step = 2 }
                        )
                    }

                    Spacer(Modifier.height(20.dp))

                    // LOGIN
                    Row {
                        Text("Schon dabei?", color = lightText.copy(alpha = 0.8f))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Anmelden",
                            color = turquoiseAccent,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.clickable { onLoginClick(/*TODO: Switch to login screen*/) }
                        )
                    }
                }
            }
            2 -> {
                item {
                    // Schritt 2: Studieninfos
                    Spacer(Modifier.height(20.dp))

                    TuThorText("Studieninformationen", textColor = secondLightText, fontSize = 18.sp)
                    Spacer(Modifier.height(16.dp))

                    TuThorText("Bildungseinrichtung")
                    Spacer(Modifier.height(6.dp))

                    TuThorTextField(
                        value = university,
                        onValueChange = { university = it }
                    )

                    Spacer(Modifier.height(16.dp))

                    TuThorText("Studiengang")
                    Spacer(Modifier.height(6.dp))
                    TuThorTextField(
                        value = fieldOfStudy,
                        onValueChange = { fieldOfStudy = it }
                    )

                    Spacer(Modifier.height(30.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        SmallButton(
                            text = "Zurück",
                            backgroundColor = tuThorGrey,
                            textColor = darkText,
                            corners = 8.dp,
                            fontSize = 18.sp,
                            onClick = { step = 1 }
                        )
                        SmallButton(
                            text = "Weiter",
                            backgroundColor = turquoiseAccent,
                            corners = 8.dp,
                            fontSize = 18.sp,
                            onClick = { step = 3 }
                        )
                    }
                }
            }
            3 -> {
                item {
                    // Schritt 3: Account & Passwort + Profilbild
                    Spacer(Modifier.height(20.dp))

                    TuThorText("Account erstellen", textColor = secondLightText, fontSize = 18.sp)
                    Spacer(Modifier.height(16.dp))

                    TuThorText("E-Mail")
                    Spacer(Modifier.height(6.dp))
                    TuThorTextField(
                        value = email,
                        onValueChange = { email = it }
                    )

                    Spacer(Modifier.height(16.dp))

                    TuThorText("Passwort")
                    Spacer(Modifier.height(6.dp))
                    TuThorTextField(
                        value = password,
                        onValueChange = { password = it },
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Default.RemoveRedEye,
                                contentDescription = "TogglePasswordVisibility",
                                modifier = Modifier.clickable { passwordVisible = !passwordVisible }
                            )
                        }
                    )
                    Spacer(Modifier.height(16.dp))

                    TuThorText("Passwort wiederholen")
                    Spacer(Modifier.height(6.dp))
                    TuThorTextField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it },
                        visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Default.RemoveRedEye,
                                contentDescription = "ToggleConfirmPasswordVisibility",
                                modifier = Modifier.clickable { confirmPasswordVisible = !confirmPasswordVisible }
                            )
                        }
                    )

                    Spacer(Modifier.height(30.dp))

                    // Profilbild
                    /*
                    Text("Profilbild (optional)")
                    Spacer(Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .size(120.dp)
                            .clip(CircleShape)
                            .background(Color.Gray.copy(alpha = 0.3f))
                            .clickable { imagePickerLauncher.launch("image/*") },
                        contentAlignment = Alignment.Center
                    ) {
                        if (profileImageUri != null) {
                            Image(
                                painter = rememberAsyncImagePainter(profileImageUri),
                                contentDescription = "Profilbild",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = "Profilbild auswählen",
                                tint = Color.White,
                                modifier = Modifier.size(40.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(24.dp))
                    */
                     */

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        SmallButton(
                            text = "Zurück",
                            backgroundColor = tuThorGrey,
                            textColor = darkText,
                            corners = 8.dp,
                            fontSize = 18.sp,
                            onClick = { step = 2 }
                        )
                        SmallButton(
                            text = "Registrieren",
                            backgroundColor = turquoiseAccent,
                            corners = 8.dp,
                            fontSize = 18.sp,
                            onClick = {
                                if (password != confirmPassword) {
                                    // Toast?
                                    return@SmallButton
                                }
                                onRegisterClick(/*TODO: Implement register*/)
                            }
                        )
                    }
                }
            }
        }
    }
}