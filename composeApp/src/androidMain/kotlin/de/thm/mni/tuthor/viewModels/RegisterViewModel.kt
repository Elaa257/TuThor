package de.thm.mni.tuthor.viewModels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import de.thm.mni.tuthor.types.RegisterRequest
import kotlinx.coroutines.launch

enum class PasswordRule(val error: String) {
    MIN_LENGTH("Passwort muss mindestens 8 Zeichen lang sein"),
    UPPERCASE("Passwort muss mindestens einen Großbuchstaben haben"),
    LOWERCASE("Passwort muss mindestens einen Kleinbuchstaben haben"),
    DIGIT("Passwort muss mindestens eine Zahl haben"),
    SPECIAL("Passwort muss mindestens ein Sonderzeichen haben"),

    MATCH("Passwort stimmt nicht überein")
}

class RegisterViewModel : ViewModel() {

    var firstName by mutableStateOf("")
        private set

    var lastName by mutableStateOf("")
        private set

    var fieldOfStudy by mutableStateOf("")
        private set

    var university by mutableStateOf("")
        private set

    var email by mutableStateOf("")
        private set

    var password by mutableStateOf("")
        private set

    var passwordVisible by mutableStateOf(false)
        private set

    var confirmPassword by mutableStateOf("")
        private set

    var confirmPasswordVisible by mutableStateOf(false)
        private set

    var passwordRuleStates by mutableStateOf<Map<PasswordRule, Boolean>>(emptyMap())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    private fun clearError() {
        errorMessage = null
    }

    fun onFirstNameChange(newFirstName: String) {
        firstName = newFirstName
        clearError()
    }

    fun onLastNameChange(newLastName: String) {
        lastName = newLastName
        clearError()
    }

    fun onFieldOfStudyChange(newFieldOfStudy: String) {
        fieldOfStudy = newFieldOfStudy
        clearError()
    }

    fun onUniversityChange(newUniversity: String) {
        university = newUniversity
        clearError()
    }

    fun onEmailChange(newEmail: String) {
        email = newEmail
        clearError()
    }

    fun onPasswordChange(newPassword: String) {
        password = newPassword
        clearError()
        validatePasswordRules()
    }

    private fun validatePasswordRules() {
        passwordRuleStates = mapOf(
            PasswordRule.MIN_LENGTH to (password.length >= 8),
            PasswordRule.UPPERCASE to password.any { it.isUpperCase() },
            PasswordRule.LOWERCASE to password.any { it.isLowerCase() },
            PasswordRule.DIGIT to password.any { it.isDigit() },
            PasswordRule.SPECIAL to password.any { !it.isLetterOrDigit() },
            PasswordRule.MATCH to (password.isNotBlank() && password == confirmPassword)
        )
    }

    fun togglePasswordVisibility() {
        passwordVisible = !passwordVisible
    }

    fun onConfirmPasswordChange(newConfirmPassword: String) {
        confirmPassword = newConfirmPassword
        clearError()
        validatePasswordRules()
    }

    fun toggleConfirmPasswordVisibility() {
        confirmPasswordVisible = !confirmPasswordVisible
    }

    fun getFirstEmptyField(): String? {
        val fields = listOf(
            "Vorname" to firstName,
            "Nachname" to lastName,
            "Studiengang" to fieldOfStudy,
            "Bildungseinrichtung" to university,
            "E-Mail" to email,
            "Passwort" to password,
            "Passwort bestätigen" to confirmPassword
        )

        return fields.firstOrNull { it.second.isBlank() }?.first
    }

    fun isPasswordValid(): Boolean =
        passwordRuleStates.values.all { it }

    fun register(onSuccess: () -> Unit) {
        clearError()

        val emptyField = getFirstEmptyField()
        if (emptyField != null) {
            errorMessage = "$emptyField darf nicht leer sein"
            return
        }

        val request = RegisterRequest(
            name = "$firstName $lastName",
            fieldOfStudy = fieldOfStudy,
            university = university,
            email = email,
            password = password
        )

        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                // TODO: Backend-Connection
                // val response = backend.register(request)
                // if (response.success) onSuccess()

                // Simuliert Backend
                kotlinx.coroutines.delay(1000)
                onSuccess()
            } catch (e: Exception) {
                errorMessage = "Registrierung fehlgeschlagen: ${e.message}" /*TODO: make user friendly*/
            } finally {
                isLoading = false
            }
        }
    }
}