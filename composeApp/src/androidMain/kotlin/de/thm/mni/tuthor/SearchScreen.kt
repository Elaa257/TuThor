package de.thm.mni.tuthor

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.navigation.NavController
import de.thm.mni.tuthor.components.SearchBar

/*TODO: replace*/
val allItems = listOf(
    "Mathematik",
    "Lineare Algebra",
    "Analysis",
    "Softwaretechnik",
    "Datenbanken"
)

@Composable
fun SearchScreen(navController: NavController) {
    var query by rememberSaveable { mutableStateOf("") }



    val searchResults = buildList {
        if (query.isNotBlank() && allItems.none { it.equals(query, true) }) {
            add(query)
        }

        addAll(
            allItems.filter {
                it.contains(query, ignoreCase = true)
            }
        )
    }


    SearchBar(
        query = query,
        onQueryChange = { query = it },
        onSearch = { /* optional: Logging, API-Call */ },
        searchResults = searchResults,
        onResultClick = { selected ->
            query = selected
        }
    )
}