package de.thm.mni.tuthor.viewModels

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

    private val _universities = MutableStateFlow<List<University>>(emptyList())
    val universities: StateFlow<List<University>> = _universities

    private val _fieldsOfStudy = MutableStateFlow<List<FieldOfStudy>>(emptyList())
    val fieldsOfStudy: StateFlow<List<FieldOfStudy>> = _fieldsOfStudy

    private val _skills = MutableStateFlow<List<Skill>>(emptyList())
    val skills: StateFlow<List<Skill>> = _skills

    private val _modules = MutableStateFlow<List<Module>>(emptyList())
    val modules: StateFlow<List<Module>> = _modules

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        loadItems(uniRepo::getAllUniversities, _universities,
            onError = { throwable ->
                _errorMessage.value = "Universitäten konnten nicht geladen werden"
            })
        loadItems(fieldOfStudyRepo::getAllFieldsOfStudy, _fieldsOfStudy,
            onError = { throwable ->
                _errorMessage.value = "Studiengänge konnten nicht geladen werden"
            })
        loadItems(skillRepo::getAllSkills, _skills,
            onError = { throwable ->
                _errorMessage.value = "Allgemeine Skills konnten nicht geladen werden"
            })
        loadItems(moduleRepo::getAllModules, _modules,
            onError = { throwable ->
                _errorMessage.value = "Module konnten nicht geladen werden"
            })
    }

}