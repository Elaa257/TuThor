package de.thm.mni.tuthor.viewModels

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import de.thm.mni.tuthor.repositories.FieldOfStudyRepo
import de.thm.mni.tuthor.repositories.ModuleRepo
import de.thm.mni.tuthor.repositories.SkillRepo
import de.thm.mni.tuthor.repositories.UniversityRepository
import de.thm.mni.tuthor.types.FieldOfStudy
import de.thm.mni.tuthor.types.Module
import de.thm.mni.tuthor.types.Skill
import de.thm.mni.tuthor.types.University
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SelectionViewModel (
    private val uniRepo: UniversityRepository,
    private val fieldOfStudyRepo: FieldOfStudyRepo,
    private val skillRepo: SkillRepo,
    private val moduleRepo: ModuleRepo
) : BaseViewModel() {

    private val _universities = mutableStateOf<List<University>>(emptyList())
    val universities: State<List<University>> = _universities

    private val _fieldsOfStudy = mutableStateOf<List<FieldOfStudy>>(emptyList())
    val fieldsOfStudy: State<List<FieldOfStudy>> = _fieldsOfStudy

    private val _skills = mutableStateOf<List<Skill>>(emptyList())
    val skills: State<List<Skill>> = _skills

    private val _modules = mutableStateOf<List<Module>>(emptyList())
    val modules: State<List<Module>> = _modules

    init {
        loadItems(uniRepo::getAllUniversities, _universities)
        loadItems(fieldOfStudyRepo::getAllFieldsOfStudy, _fieldsOfStudy)
        loadItems(skillRepo::getAllSkills, _skills)
        loadItems(moduleRepo::getAllModules, _modules)
    }

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()
}