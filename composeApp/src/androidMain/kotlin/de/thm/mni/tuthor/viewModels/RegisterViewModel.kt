package de.thm.mni.tuthor.viewModels

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import de.thm.mni.tuthor.dto.CreateUserDTO
import de.thm.mni.tuthor.repositories.FieldOfStudyRepo
import de.thm.mni.tuthor.repositories.UniversityRepository
import de.thm.mni.tuthor.types.EmailRule
import de.thm.mni.tuthor.types.FieldOfStudy
import de.thm.mni.tuthor.types.PasswordRule
import de.thm.mni.tuthor.types.University
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class RegisterViewModel(
    private val uniRepo: UniversityRepository,
    private val fieldOfStudyRepo: FieldOfStudyRepo
) : BaseViewModel() {

    private val _universities = MutableStateFlow<List<University>>(emptyList())
    val universities: StateFlow<List<University>> = _universities

    private val _fieldsOfStudy = MutableStateFlow<List<FieldOfStudy>>(emptyList())
    val fieldsOfStudy: StateFlow<List<FieldOfStudy>> = _fieldsOfStudy

    init {
        loadItems(uniRepo::getAllUniversities, _universities)
        loadItems(fieldOfStudyRepo::getAllFieldsOfStudy, _fieldsOfStudy)
    }

    var firstName by mutableStateOf("")
        private set

    var lastName by mutableStateOf("")
        private set

    private val _fieldOfStudy = MutableStateFlow<FieldOfStudy?>(null)

    val fieldOfStudy: StateFlow<FieldOfStudy?> = _fieldOfStudy

    private val _university = MutableStateFlow<University?>(null)

    val university: StateFlow<University?> = _university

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

    private val _profileImageUri: MutableState<String?> = mutableStateOf(null)
    val profileImageUri: String? get() = _profileImageUri.value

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

    fun onFieldOfStudyChange(newFieldOfStudy: FieldOfStudy) {
        _fieldOfStudy.value = newFieldOfStudy
        clearError()
    }

    fun onUniversityChange(newUniversity: University) {
        _university.value = newUniversity
        clearError()
    }

    fun onEmailChange(newEmail: String) {
        email = newEmail
        clearError()
        validateEmailRules()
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

    private fun validateEmailRules(): Map<EmailRule, Boolean> {
        val emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$".toRegex()
        return mapOf(
            EmailRule.NO_WHITE_SPACES to (!email.contains(" ")),
            EmailRule.VALID to (email.matches(emailRegex))
        )
    }

    private fun isNameNumeric(name: String): Boolean {
        return name.all { it.isDigit() }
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
        return when {
            firstName.isBlank() -> "Vorname"
            lastName.isBlank() -> "Nachname"
            fieldOfStudy.value == null -> "Studiengang"
            university.value == null -> "Bildungseinrichtung"
            email.isBlank() -> "E-Mail"
            password.isBlank() -> "Passwort"
            confirmPassword.isBlank() -> "Passwort bestätigen"
            else -> null
        }
    }


    fun isPasswordValid(): Boolean =
        passwordRuleStates.values.all { it }

    fun onProfileImageSelected(uri: String?) {
        _profileImageUri.value = uri
    }

    fun register(onSuccess: (CreateUserDTO, String?) -> Unit) {
        clearError()

        val emptyField = getFirstEmptyField()
        if (emptyField != null) {
            errorMessage = "$emptyField darf nicht leer sein"
            return
        }
        if (isNameNumeric(firstName) || isNameNumeric(lastName)) {
            errorMessage = "Name darf keine Zahl sein"
            return
        }

        val emailRuleStates = validateEmailRules()
        val firstViolatedRule = emailRuleStates.entries.firstOrNull { !it.value }?.key

        if(firstViolatedRule != null) {
            errorMessage = firstViolatedRule.error
            return
        }

        val request = CreateUserDTO(
            name = "$firstName $lastName",
            fieldOfStudy = fieldOfStudy.value!!.id,
            university = university.value?.id!!,
            email = email,
            password = password
        )

        onSuccess(request, _profileImageUri.value)
    }
}