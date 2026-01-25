package de.thm.mni.tuthor.viewModels

import de.thm.mni.tuthor.repositories.ModuleRepo
import de.thm.mni.tuthor.types.Module
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class HomeViewModel (
    private val moduleRepo: ModuleRepo
) : BaseViewModel() {

    private val _modules = MutableStateFlow<List<Module>>(emptyList())
    val modules: StateFlow<List<Module>> = _modules

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        loadItems(
            loader = {moduleRepo.getAllModules().take(4)},

            target = _modules,
            onError = { throwable ->
                _errorMessage.value = "Module konnten nicht geladen werden"
            })
    }

}