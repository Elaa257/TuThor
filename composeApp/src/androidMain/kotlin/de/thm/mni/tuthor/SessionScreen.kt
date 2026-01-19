package de.thm.mni.tuthor

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import de.thm.mni.tuthor.components.TuThorTopBar
import de.thm.mni.tuthor.viewModels.CalendarViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun SessionScreen(
    navController: NavController,
    calendarViewModel: CalendarViewModel = koinViewModel()
) {
    val sessionsByDate by calendarViewModel.sessionsByDate.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {

        TuThorTopBar(
            text = "Deine verfügbaren Termine",
            icon = {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Zurück",
                    modifier = Modifier
                        .size(30.dp)
                        .clickable { navController.navigate("privateUser") }
                )
            },
            subScreen = true
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(16.dp)
        ) {
            sessionsByDate.toSortedMap().forEach { (date, sessions) ->
                item {
                    Text(
                        text = date,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(16.dp)
                    )
                }

                items(sessions) { session ->
                    Text("test")
                }
            }

        }

        Button(
            onClick = {  },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text("Speichern")
        }
    }
}
