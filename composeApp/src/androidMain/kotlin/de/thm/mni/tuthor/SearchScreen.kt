package de.thm.mni.tuthor

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import de.thm.mni.tuthor.components.InfoChip
import de.thm.mni.tuthor.components.SearchBar
import de.thm.mni.tuthor.components.TuThorCard
import de.thm.mni.tuthor.components.TuThorText
import de.thm.mni.tuthor.types.User

/*TODO: replace*/
val allItems = listOf(
    "Mathematik",
    "Lineare Algebra",
    "Analysis",
    "Softwaretechnik",
    "Datenbanken"
)

val users = listOf(
    User(1),
    User(2, commonSkills = listOf("Schreiben")),
    User(3),
    User(4),
    User(5),
    User(6),
    User(7),
    User(8),
    User(9),
    User(10),
    User(11),
    User(12),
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

    Column(
        modifier = Modifier.fillMaxSize()
            .padding(horizontal = 18.dp)
    ) {
        SearchBar(
            navController = navController,
            query = query,
            onQueryChange = { query = it },
            onSearch = { /* TODO: get results which match the query*/ },
            searchResults = searchResults,
            onResultClick = { selected ->
                query = selected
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
                    .clickable { navController.navigate("filter") }
            ){
                TuThorText(text = "Filter",
                    style = MaterialTheme.typography.bodyLarge.copy(
                        textDecoration = TextDecoration.Underline
                    )
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
        ) {
            items(users) { user ->
                TuThorCard (
                    onClick = {navController.navigate(
                        "user/${user.id}"
                    )}
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(top = 15.dp, start = 20.dp, end = 20.dp, bottom = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.drachenfrucht), /*TODO: replace*/
                                contentDescription = "Profilbild",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(70.dp)
                                    .clip(CircleShape)
                            )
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
                                            text = skill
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
                                            text = module,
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