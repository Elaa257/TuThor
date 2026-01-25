package de.thm.mni.tuthor.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import de.thm.mni.tuthor.components.InfoChip
import de.thm.mni.tuthor.components.SearchBar
import de.thm.mni.tuthor.components.SmallProfileImage
import de.thm.mni.tuthor.components.TuThorCard
import de.thm.mni.tuthor.components.TuThorText
import de.thm.mni.tuthor.viewModels.SearchViewModel
import org.koin.compose.koinInject

@Composable
fun SearchScreen(
    onBack: () -> Unit,
    onFilterClick: () -> Unit,
    onUserClick: (Int) -> Unit,
    viewModel: SearchViewModel = koinInject()
) {

    val query by viewModel.query.collectAsState()

    val users = viewModel.users.collectAsLazyPagingItems()

    val searchSuggestions = viewModel.searchSuggestions.collectAsState().value

    LaunchedEffect(users) {
        viewModel.observeLoadState(users)
    }

    val searchResults = buildList {
        val suggestionNames = searchSuggestions?.map { it.name } ?: emptyList()

        if (query.isNotBlank() && suggestionNames.none { it.equals(query, true) }) {
            add(query)
        }

        addAll(
            suggestionNames.filter {
                it.contains(query, ignoreCase = true)
            }
        )
    }

    Column(
        modifier = Modifier.fillMaxSize()
            .padding(horizontal = 18.dp)
    ) {
        SearchBar(
            onBack = onBack,
            query = query,
            onQueryChange = viewModel::onQueryChange,
            onSearch = {
                viewModel::onQueryChange
            },
            searchResults = searchResults,
            onResultClick = { selected ->
                viewModel.onQueryChange(selected)
            }
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp, bottom = 10.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box (
                modifier = Modifier
                    .clickable { onFilterClick() }
            ){
                TuThorText(text = "Filter",
                    style = MaterialTheme.typography.bodyLarge.copy(
                        textDecoration = TextDecoration.Underline
                    )
                )
            }
        }

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            if (users.loadState.refresh is LoadState.Error) {
                TuThorText(modifier = Modifier.fillMaxWidth(), text = "Suchergebnisse konnten nicht geladen werden", textColor = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center )
            } else if (users.loadState.refresh is LoadState.NotLoading && users.itemCount == 0) {
                Text("Keine Ergebnisse")
            } else {

            LazyColumn(
                modifier = Modifier.fillMaxSize()
            ) {
                items(users.itemCount) { index ->
                    users[index]?.let { user ->
                        TuThorCard (
                            onClick = {onUserClick(user.id)}
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(top = 15.dp, start = 20.dp, end = 20.dp, bottom = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                ) {
                                    SmallProfileImage(
                                        size = 70.dp,
                                        imageUrl = user.profileImageUrl)

                                    Column(
                                        modifier = Modifier.fillMaxWidth().padding(start = 10.dp),
                                    ) {
                                        TuThorText(
                                            text = user.name,
                                            style = MaterialTheme.typography.bodyMedium
                                        )

                                        Spacer(modifier = Modifier.height(7.dp))

                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                                            verticalArrangement = Arrangement.spacedBy(5.dp)
                                        ){
                                            user.commonSkills.forEach { skill ->
                                                InfoChip(
                                                    text = skill.name
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(7.dp))

                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                                            verticalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            user.modules.forEach { module ->
                                                InfoChip(
                                                    text = module.name,
                                                    color = MaterialTheme.colorScheme.tertiary
                                                )
                                            }
                                        }
                                    }

                                }
                            }
                        }
                    }
                }

            }
        }
}
    }}