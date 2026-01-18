package de.thm.mni.tuthor.viewModels

import androidx.lifecycle.ViewModel
import de.thm.mni.tuthor.types.FieldOfStudy
import de.thm.mni.tuthor.types.Module
import de.thm.mni.tuthor.types.TuThorFilter
import de.thm.mni.tuthor.types.University
import de.thm.mni.tuthor.util.toggleItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class FilterViewModel : ViewModel() {

    private val _filterState = MutableStateFlow(TuThorFilter())

    private val _workingFilter = MutableStateFlow<TuThorFilter?>(null)
    val workingFilter: StateFlow<TuThorFilter?> = _workingFilter

    fun startEditing() {
        _workingFilter.value  = _filterState.value.copy()
    }

    fun applyWorkingFilter() {
        _workingFilter.value?.let {
            _filterState.value = it
        }
        _workingFilter.value = null
    }

    fun discardWorkingFilter() {
        _workingFilter.value = null
    }

    fun toggleUniversity(university: University) {
        val current = _workingFilter.value?.universities ?: emptyList()

        val updated = toggleItem(current, university)

        _workingFilter.value =
            _workingFilter.value?.copy(universities = updated)
    }

    fun toggleModule(module: Module) {
        val current = _workingFilter.value?.modules ?: emptyList()

        val updated = toggleItem(current, module)

        _workingFilter.value =
            _workingFilter.value?.copy(modules = updated)
    }

    fun toggleFieldOfStudy(field: FieldOfStudy) {
        val current = _workingFilter.value?.fieldsOfStudy ?: emptyList()

        val updated = toggleItem(current, field)

        _workingFilter.value =
            _workingFilter.value?.copy(fieldsOfStudy = updated)
    }

    fun updateHourlyRate(rate: Int) {
        _workingFilter.value = _workingFilter.value?.copy(hourlyRate = rate)
    }

    fun reset() {
        _workingFilter.value = TuThorFilter()
        _filterState.value = TuThorFilter()
    }
}
