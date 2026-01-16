package de.thm.mni.tuthor.viewModels

import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import de.thm.mni.tuthor.repos.UserRepositoryImpl
import de.thm.mni.tuthor.repositories.FieldOfStudyRepo
import de.thm.mni.tuthor.repositories.UniversityRepository
import de.thm.mni.tuthor.types.FieldOfStudy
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
    val user: StateFlow<User?> = _user.asStateFlow()

    private val _universities = mutableStateOf<List<University>>(emptyList())
    val universities: State<List<University>> = _universities

    private val _fieldsOfStudy = mutableStateOf<List<FieldOfStudy>>(emptyList())
    val fieldsOfStudy: State<List<FieldOfStudy>> = _fieldsOfStudy

    init {
        loadItem(
            loader = { userRepository.getCurrentUser() }, // suspend-Funktion vom Repo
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

    fun onPayPerHourChange(input: String) {
        if (input.all { it.isDigit() }) {
            payPerHourInput = input
        }
    }

    fun updateName(newName: String) {
        _user.value?.let {
            _user.value = it.copy(name = newName)
        }
    }

    fun updateFieldOfStudy(newField: String) {
        _user.value?.let {
            _user.value = it.copy(fieldOfStudy = newField)
        }
    }

    fun updateUniversity(newUniversity: String) {
        _user.value?.let {
            _user.value = it.copy(university = newUniversity)
        }
    }

    fun updateProfileImage(newImageUrl: String) {
        _user.value?.let {
            _user.value = it.copy(profileImageUrl = newImageUrl)
        }
    }

    fun addCommonSkill(skill: String) {
        _user.value?.let {
            val updatedSkills = it.commonSkills.toMutableList()
            if (!updatedSkills.contains(skill)) {
                updatedSkills.add(skill)
                _user.value = it.copy(commonSkills = updatedSkills)
            }
        }
    }

    fun removeCommonSkill(skill: String) {
        _user.value?.let {
            val updatedSkills = it.commonSkills.toMutableList()
            updatedSkills.remove(skill)
            _user.value = it.copy(commonSkills = updatedSkills)
        }
    }

    fun addModule(selected: Set<Int>) {
        _user.value?.let { current ->
            val updatedModules = current.modules.toSet()
            if (!updatedModules.contains(module)) {
                updatedModules.
                _user.value = current.copy(modules = updatedModules)
            }
        }

        _user.value = _user.value?.copy(modules = selected)
    }

    fun removeModule(module: Int) {
        _user.value?.let {
            val updatedModules = it.modules.toMutableList()
            updatedModules.remove(module)
            _user.value = it.copy(modules = updatedModules)
        }
    }

    fun saveProfile(onSuccess: (() -> Unit)? = null) {
        _user.value?.let {
            val payPerHour = payPerHourInput?.toIntOrNull() ?: it.payPerHour

            _user.value = it.copy(payPerHour = payPerHour)
        }

        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                // TODO: Connect Backend
                kotlinx.coroutines.delay(1000) // Simuliert Netzwerk-Latenz

                onSuccess?.invoke()
            } catch (e: Exception) {
                _errorMessage.value = "Fehler beim Speichern: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
}