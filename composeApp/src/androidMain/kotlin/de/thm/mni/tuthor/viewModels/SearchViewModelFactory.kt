package de.thm.mni.tuthor.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import de.thm.mni.tuthor.api.UserRepository

class SearchViewModelFactory(
    private val repository: UserRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SearchViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SearchViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
