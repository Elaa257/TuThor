package de.thm.mni.tuthor.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.window.Dialog
import de.thm.mni.tuthor.util.formatDateForDisplay
import de.thm.mni.tuthor.viewModels.BookingViewModel
import org.koin.androidx.compose.koinViewModel
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun BookingDialog(
    onDismissRequest: () -> Unit,
    onConfirmation: () -> Unit,
    bookingViewModel: BookingViewModel = koinViewModel()
) {
    val sessionsByDate by bookingViewModel.sessionsByDate.collectAsState()

    val selectedSlot by bookingViewModel.selectedSlot.collectAsState()


    Dialog(onDismissRequest = { onDismissRequest() }) {
        TuThorCard {
            Column {
                TuThorTopBar(text = "Terminauswahl", subScreen = true,icon = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Zurück",
                        modifier = Modifier
                            .size(30.dp)
                            .clickable { onDismissRequest }
                    )
                }
                )
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    //horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    TuThorCard(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.padding(bottom = 20.dp)
                    ){
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ){
                            sessionsByDate.forEach { (date, sessions) ->
                                val localDate = LocalDate.parse(date)
                                Box(
                                    modifier = Modifier
                                        .padding(horizontal = 20.dp, vertical = 10.dp)
                                        .clickable {}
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
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 10.dp),
                                onClick = {
                                    if(selectedSlot != null && index == selectedSlot) {
                                        bookingViewModel.toggleSelectedSlot(null)
                                    } else {
                                        bookingViewModel.toggleSelectedSlot(index)
                                    }
                                }
                            ){
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TuThorText(
                                        text = "${session.start} – ${session.end}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(vertical = 20.dp)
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
                }


                /*
                errorMessage?.let {
                    TuThorText(modifier = Modifier.fillMaxWidth(), text = it, textColor = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center )
                    Spacer(Modifier.height(10.dp))
                }*/

                // Buttons
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 20.dp),
                    verticalArrangement = Arrangement.Bottom,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    SmallButton(
                        text = "Ausgewählten Termin anfragen",
                        backgroundColor = MaterialTheme.colorScheme.primary,
                        onClick = {},
                        enabled = selectedSlot != null,
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    SmallButton(
                        text = "Abbrechen",
                        backgroundColor = MaterialTheme.colorScheme.surfaceVariant,
                        onClick = {}
                    )
                }
            }
        }
    }
}