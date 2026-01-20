package de.thm.mni.tuthor

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import de.thm.mni.tuthor.components.SmallButton
import de.thm.mni.tuthor.components.TuThorCard
import de.thm.mni.tuthor.components.TuThorDatePickerDialog
import de.thm.mni.tuthor.components.TuThorText
import de.thm.mni.tuthor.components.TuThorTimePickerDialog
import de.thm.mni.tuthor.components.TuThorTopBar
import de.thm.mni.tuthor.util.formatDateForDisplay
import de.thm.mni.tuthor.util.formatToISODate
import de.thm.mni.tuthor.viewModels.CalendarViewModel
import org.koin.androidx.compose.koinViewModel
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

/*TODO: only delete if not booked*/
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SessionScreen(
    navController: NavController,
    calendarViewModel: CalendarViewModel = koinViewModel()
) {
    val sessionsByDate by calendarViewModel.sessionsByDate.collectAsState()

    var showDatePicker by remember { mutableStateOf(false) }
    var showStartTimePicker by remember { mutableStateOf(false) }
    var showEndTimePicker by remember { mutableStateOf(false) }

    val datePickerState = rememberDatePickerState()
    val startTimeState = rememberTimePickerState(initialHour = 12, initialMinute = 0, is24Hour = true)

    val endTimeState = rememberTimePickerState(initialHour = 13, initialMinute = 0, is24Hour = true)

    Column(modifier = Modifier.fillMaxSize()) {

        TuThorTopBar(
            text = "Deine Termine",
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
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 5.dp, bottom = 5.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    SmallButton(
                        text = "Neuen Termin hinzufügen",
                        backgroundColor = MaterialTheme.colorScheme.primary,
                        onClick = {
                            calendarViewModel.startAddingSession()
                            showDatePicker = true
                        }
                    )
                }
            }

            sessionsByDate.toSortedMap().forEach { (date, sessions) ->
                val localDate = LocalDate.parse(date)

                item {
                    TuThorCard(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TuThorText(
                                    text = "${localDate.dayOfWeek.getDisplayName(
                                        TextStyle.FULL, Locale.GERMAN)}, ${formatDateForDisplay(date)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.weight(1f)
                                )

                                IconButton(
                                    onClick = {
                                        calendarViewModel.deleteAllSessionsForDate(date)
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Delete,
                                        contentDescription = "Alle Zeitslots für diesen Tag löschen",
                                    )
                                }
                            }

                            HorizontalDivider(thickness = 1.dp)

                            sessions.forEach { session ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TuThorText(
                                        text = "Start: " + session.start,
                                        modifier = Modifier.weight(1f)
                                    )
                                    TuThorText(
                                        text = "Ende: " + session.end,
                                        modifier = Modifier.weight(1f)
                                    )

                                    IconButton(
                                        onClick = {
                                            calendarViewModel.deleteTimeSlot(session.id)
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Zeitslot löschen"
                                        )
                                    }
                                }
                            }

                            HorizontalDivider(thickness = 1.dp)

                            Column(
                                modifier = Modifier.fillMaxWidth().padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                SmallButton(
                                    text = "Zeitslots hinzufügen",
                                    onClick = {
                                        calendarViewModel.addTimeSlotToExistingDate(date)
                                        showStartTimePicker = true
                                    },
                                    backgroundColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            }
                        }
                    }
                }
            }

        }

        if (showDatePicker) {
            TuThorDatePickerDialog(
                datePickerState = datePickerState,
                onDissmis = {
                    calendarViewModel.cancelAddingSession()
                    showDatePicker = false
                },
                onConfirm = {
                    calendarViewModel.saveDateForNewSession(formatToISODate(datePickerState.selectedDateMillis))
                    showDatePicker = false
                    showStartTimePicker = true
                }
            )
        }

        if (showStartTimePicker) {
            TuThorTimePickerDialog(
                timePickerState = startTimeState,
                onDismiss = {
                    calendarViewModel.cancelAddingSession()
                    showStartTimePicker = false
                },
                onConfirm = {
                    calendarViewModel.saveStartTime(startTimeState.hour, startTimeState.minute)
                    showStartTimePicker = false
                    showEndTimePicker = true
                },
                title = "Start"
            )
        }

        if (showEndTimePicker) {
            TuThorTimePickerDialog(
                timePickerState = endTimeState,
                onDismiss = {
                    calendarViewModel.cancelAddingSession()
                    showEndTimePicker = false
                },
                onConfirm = {
                    calendarViewModel.saveEndTime(endTimeState.hour, endTimeState.minute)
                    calendarViewModel.saveNewSession()
                    showEndTimePicker = false
                },
                title = "Ende"
            )
        }
    }
}
