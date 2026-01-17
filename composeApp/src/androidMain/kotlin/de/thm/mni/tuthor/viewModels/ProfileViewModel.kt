package de.thm.mni.tuthor.viewModels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import de.thm.mni.tuthor.repos.UserRepositoryImpl
import de.thm.mni.tuthor.repositories.FieldOfStudyRepo
import de.thm.mni.tuthor.repositories.UniversityRepository
import de.thm.mni.tuthor.types.FieldOfStudy
import de.thm.mni.tuthor.types.Module
import de.thm.mni.tuthor.types.Skill
import de.thm.mni.tuthor.types.University
import de.thm.mni.tuthor.types.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val uniRepo: UniversityRepository,
    private val fieldOfStudyRepo: FieldOfStudyRepo,
    private val userRepository: UserRepositoryImpl
) : BaseViewModel() {

    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> = _user

    private val _universities = MutableStateFlow<List<University>>(emptyList())
    val universities: StateFlow<List<University>> = _universities

    private val _fieldsOfStudy = MutableStateFlow<List<FieldOfStudy>>(emptyList())
    val fieldsOfStudy: StateFlow<List<FieldOfStudy>> = _fieldsOfStudy

    init {
        loadItem(
            loader = { userRepository.getCurrentUser() },
            target = _user,
            onError = { throwable ->
                _errorMessage.value = "User konnte nicht geladen werden"
            }
        )

        loadItems(uniRepo::getAllUniversities, _universities)
        loadItems(fieldOfStudyRepo::getAllFieldsOfStudy, _fieldsOfStudy)
    }

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    var payPerHourInput by mutableStateOf<String?>(null)
        private set

    private var originalUser: User? = null

    private fun clearError() {
        _errorMessage.value = null
    }

    fun startEditing() {
        _user.value?.let { user ->
            originalUser = user.copy(
                commonSkills = user.commonSkills.toList(),
                modules = user.modules.toList()
            )
        }
    }

    fun discardChanges() {
        _user.value = originalUser
        clearError()
        originalUser = null
        payPerHourInput = null
    }

    fun onPayPerHourChange(input: String) {
        clearError()
        if (input.all { it.isDigit() }) {
            payPerHourInput = input
        }
    }

    fun updateName(newName: String) {
        _user.value?.let {
            _user.value = it.copy(name = newName)
            clearError()
        }
    }

    fun updateFieldOfStudy(newField: FieldOfStudy) {
        _user.value?.let {
            _user.value = it.copy(fieldOfStudy = newField)
            clearError()
        }
    }

    fun updateUniversity(newUniversity: University) {
        _user.value?.let {
            _user.value = it.copy(university = newUniversity)
            clearError()
        }
    }

    fun updateProfileImage(newImageUrl: String?) {
        _user.value?.let {
            _user.value = it.copy(profileImageUrl = newImageUrl)
        }
    }

    fun updateSkills(selected: List<Skill>) {
        _user.value = _user.value?.copy(commonSkills = selected.toList())
    }

    fun removeSkill(skillId: Int) {
        _user.value?.let { user ->
            val updatedSkills = user.commonSkills.filter { it.id != skillId }
            _user.value = user.copy(commonSkills = updatedSkills)
        }
    }

    fun updateModules(selected: List<Module>) {
        _user.value = _user.value?.copy(modules = selected.toList())
    }

    fun removeModule(moduleId: Int) {
        _user.value?.let { user ->
            val updatedModules = user.modules.filter { it.id != moduleId }
            _user.value = user.copy(modules = updatedModules)
        }
    }

    fun getFirstEmptyField(): String? {
        val current = _user.value ?: return null

        val fields = listOf(
            "Name" to current.name,
            "Studiengang" to current.fieldOfStudy.name,
            "Bildungseinrichtung" to current.university.name
        )

        return fields.firstOrNull { it.second.isBlank() }?.first
    }

    fun saveProfile(onSuccess: (() -> Unit)? = null) {
        clearError()

        val emptyField = getFirstEmptyField()
        if (emptyField != null) {
            _errorMessage.value = "$emptyField darf nicht leer sein"
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                _user.value?.let { user ->
                    val updatedUser = user.copy(
                        payPerHour = payPerHourInput?.toIntOrNull() ?: user.payPerHour
                    )
                    userRepository.updateUser(updatedUser)
                    _user.value = updatedUser
                }
                originalUser = null

                onSuccess?.invoke()
            } catch (e: Exception) {
                _errorMessage.value = "Fehler beim Speichern: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
}