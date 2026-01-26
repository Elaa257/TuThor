package de.thm.mni.tuthor.viewModels

import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.viewModelScope
import androidx.paging.LoadState
import androidx.paging.cachedIn
import androidx.paging.compose.LazyPagingItems
import de.thm.mni.tuthor.repos.UserRepositoryImpl
import de.thm.mni.tuthor.repositories.ModuleRepo
import de.thm.mni.tuthor.types.Module
import de.thm.mni.tuthor.types.TuThorFilter
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch

class SearchViewModel(
    private val repository: UserRepositoryImpl,
    private val moduleRepo: ModuleRepo
) : BaseViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query

    private val _filter = MutableStateFlow(TuThorFilter())

    private val _searchSuggestions = MutableStateFlow<List<Module>?>(null)
    val searchSuggestions: StateFlow<List<Module>?> = _searchSuggestions

    init {
        loadItems(
            loader = {moduleRepo.getAllModules().take(5)},

            target = _searchSuggestions)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val users = combine(_query, _filter) { query, filter ->
        query to filter
    }.flatMapLatest { (query, filter) ->
        repository.searchUsers(
            query = query,
            filter = filter
        ).flow
    }.cachedIn(viewModelScope)

    fun onQueryChange(newQuery: String) {
        _query.value = newQuery
    }

    fun clearQuery() {
        _query.value = ""
    }

    fun clearFilter() {
        _filter.value = TuThorFilter()
    }

    fun setFilter(filter: TuThorFilter) {
        _filter.value = filter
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
