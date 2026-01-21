package de.thm.mni.tuthor

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import de.thm.mni.tuthor.components.SmallButton
import de.thm.mni.tuthor.components.TuThorCard
import de.thm.mni.tuthor.components.TuThorText
import de.thm.mni.tuthor.components.TuThorTopBar
import de.thm.mni.tuthor.util.formatDateForDisplay
import de.thm.mni.tuthor.viewModels.BookingViewModel
import org.koin.androidx.compose.koinViewModel
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun BookingScreen(
    navController : NavController,
    bookingViewModel: BookingViewModel = koinViewModel()
){
    val sessionsByDate by bookingViewModel.sessionsByDate.collectAsState()

    val selectedSlot by bookingViewModel.selectedSlot.collectAsState()

    LazyColumn(modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 18.dp)) {
        item {
            TuThorCard {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                ) {
                    TuThorTopBar(text = "Terminauswahl", subScreen = true,icon = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Zurück",
                            modifier = Modifier
                                .size(30.dp)
                                .clickable(onClick = { navController.popBackStack() })
                        )
                    }
                    )
                    TuThorCard(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ){
                        Row{
                            sessionsByDate.forEach { (date, sessions) ->
                                val localDate = LocalDate.parse(date)
                                Box(
                                    modifier = Modifier.padding(10.dp)
                                        .clickable{}
                                ){
                                    Column{
                                        TuThorText(
                                            text = "${localDate.dayOfWeek.getDisplayName(
                                                TextStyle.SHORT, Locale.GERMAN)}",
                                        )
                                        TuThorText(
                                            text = formatDateForDisplay(date).substringBefore(".")
                                        )
                                    }

                                }
                            }

                        }
                    }
                    TuThorText(style = MaterialTheme.typography.labelLarge, text = "Freie Termine")
                    sessionsByDate.forEach { (date, sessions) ->
                        sessions.forEachIndexed { index, session ->
                            TuThorCard(
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.fillMaxWidth(),
                                onClick = {
                                    if(selectedSlot != null && index == selectedSlot) {
                                        bookingViewModel.toggleSelectedSlot(null)
                                    } else {
                                        bookingViewModel.toggleSelectedSlot(index)
                                    }
                                }
                            ){
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TuThorText(
                                        text = "${session.start} – ${session.end}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.weight(1f).padding(vertical = 20.dp)
                                    )

                                    if(selectedSlot != null && index == selectedSlot) {
                                        Icon(
                                            imageVector = Icons.Filled.CheckCircle,
                                            contentDescription = "Zeitslot auswählen"
                                        )
                                    }
                                }
                            }
                        }
                    }

                    /*
                    errorMessage?.let {
                        TuThorText(modifier = Modifier.fillMaxWidth(), text = it, textColor = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center )
                        Spacer(Modifier.height(10.dp))
                    }*/

                    // Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        SmallButton(
                            text = "Abbrechen",
                            backgroundColor = MaterialTheme.colorScheme.surfaceVariant,
                            onClick = {}
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        SmallButton(
                            text = "Ausgewählten Termin anfragen",
                            backgroundColor = MaterialTheme.colorScheme.primary,
                            onClick = {}
                        )
                    }
                }
        }
    }

}
}
