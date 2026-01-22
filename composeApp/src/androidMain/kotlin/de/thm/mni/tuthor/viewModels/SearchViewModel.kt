package de.thm.mni.tuthor.viewModels

import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.viewModelScope
import androidx.paging.LoadState
import androidx.paging.cachedIn
import androidx.paging.compose.LazyPagingItems
import de.thm.mni.tuthor.repos.UserRepositoryImpl
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch

class SearchViewModel(
    private val repository: UserRepositoryImpl
) : BaseViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query

    @OptIn(ExperimentalCoroutinesApi::class)
    val users = _query
        .flatMapLatest {
            repository.searchUsers(it).flow
        }
        .cachedIn(viewModelScope)

    fun onQueryChange(newQuery: String) {
        _query.value = newQuery
    }

    fun clearQuery() {
        _query.value = ""
    }

    fun observeLoadState(pagingItems: LazyPagingItems<*>) {
        viewModelScope.launch {
            snapshotFlow { pagingItems.loadState }
                .collect { loadState ->
                    setLoadingState(loadState.refresh is LoadState.Loading)
                }
        }
    }
}
