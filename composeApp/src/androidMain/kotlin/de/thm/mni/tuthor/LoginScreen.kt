package de.thm.mni.tuthor

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import de.thm.mni.tuthor.components.TuThorButton
import de.thm.mni.tuthor.components.TuThorText
import de.thm.mni.tuthor.components.TuThorTextField
import de.thm.mni.tuthor.theme.TuThorBackground
import de.thm.mni.tuthor.theme.lightText
import de.thm.mni.tuthor.theme.secondLightText
import de.thm.mni.tuthor.theme.turquoiseAccent

@Composable
fun LoginScreen(
    onLoginClick: () -> Unit = {},
    navController: NavController
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(TuThorBackground)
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

            Text(
                text = "Willkommen zurück!",
                color = lightText,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Melde dich mit deinem Konto an",
                color = secondLightText,
                fontSize = 16.sp
            )

            Spacer(Modifier.height(32.dp))

            // E-Mail FIELD
            var email by remember { mutableStateOf("") }

            TuThorText("E-Mail")

            Spacer(Modifier.height(6.dp))

            TuThorTextField(
                value = email,
                onValueChange = { email = it }
            )

            Spacer(Modifier.height(20.dp))

            // PASSWORD FIELD
            var password by remember { mutableStateOf("") }
            var passwordVisible by remember { mutableStateOf(false) }

            TuThorText("Passwort")

            Spacer(Modifier.height(6.dp))

            TuThorTextField(
                value = password,
                onValueChange = { password = it },
                visualTransformation =
                    if (passwordVisible) VisualTransformation.None
                    else PasswordVisualTransformation(),
                trailingIcon = {
                    Icon(
                        imageVector = Icons.Default.RemoveRedEye,
                        "PasswordVisible",
                        tint = lightText,
                        modifier = Modifier.clickable { passwordVisible = !passwordVisible }
                    )
                },
            )

            Spacer(Modifier.height(30.dp))

            // LOGIN BUTTON
            TuThorButton(
                text = "Einloggen",
                backgroundColor = turquoiseAccent,
                corners = 12.dp,
                onClick = {onLoginClick(/*TODO: Implement login*/)}
            )

            Spacer(Modifier.height(20.dp))

            // REGISTER
            Row {
                Text("Neu hier?", color = lightText.copy(alpha = 0.8f))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Konto erstellen",
                    color = turquoiseAccent,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.clickable {
                        navController.navigate("register")
                    }
                )
            }
        }
    }
}
