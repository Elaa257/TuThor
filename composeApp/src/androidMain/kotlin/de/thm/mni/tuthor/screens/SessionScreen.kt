package de.thm.mni.tuthor.screens

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SmallFloatingActionButton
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SessionScreen(
    onBack: () -> Unit,
    calendarViewModel: CalendarViewModel = koinViewModel()
) {
    val sessionsByDate by calendarViewModel.sessionsByDate.collectAsState()

    var showDatePicker by remember { mutableStateOf(false) }
    var showStartTimePicker by remember { mutableStateOf(false) }
    var showEndTimePicker by remember { mutableStateOf(false) }

    var showBookedSessions by remember { mutableStateOf(false) }
    val options = listOf("Frei", "Gebucht")

    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = System.currentTimeMillis())
    val startTimeState = rememberTimePickerState(initialHour = 12, initialMinute = 0, is24Hour = true)

    val endTimeState = rememberTimePickerState(initialHour = 13, initialMinute = 0, is24Hour = true)

    val hasAnyFilteredSessions = sessionsByDate.any { (_, sessions) ->
        sessions.any { session ->
            if (showBookedSessions)
                !session.sessionIsFree(session.userId)
            else
                session.sessionIsFree(session.userId)
        }
    }

    val errorMessage by calendarViewModel.errorMessage.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {

            TuThorTopBar(
                text = "Deine Termine",
                onIconClick = onBack,
                subScreen = true
            )

            SingleChoiceSegmentedButtonRow (
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .fillMaxWidth()
            ) {
                options.forEachIndexed { index, label ->
                    val isBookedOption = index == 1

                    SegmentedButton(
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = options.size
                        ),
                        onClick = { showBookedSessions = isBookedOption },
                        selected = showBookedSessions == isBookedOption,
                        label = { TuThorText(text = label, style = MaterialTheme.typography.labelSmall) },
                        icon = {null}
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp, vertical = 5.dp)
            ) {
                item {
                    errorMessage?.let {
                        TuThorText(modifier = Modifier.fillMaxWidth(), text = it, textColor = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center )
                        Spacer(Modifier.height(20.dp))
                    }

                    if (!hasAnyFilteredSessions) {
                        TuThorText(
                            text = "Keine Termine vorhanden",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            textColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    val sortedDates = sessionsByDate.toSortedMap().filter { (_, sessions) ->
                        sessions.any { session ->
                            if (showBookedSessions)
                                !session.sessionIsFree(session.userId)
                            else
                                session.sessionIsFree(session.userId)
                        }
                    }.toList()

                    sortedDates.forEachIndexed { index, (date, sessions) ->
                        val localDate = LocalDate.parse(date)

                        val filteredSessions = sessions.filter { session ->
                            if (showBookedSessions)
                                !session.sessionIsFree(session.userId)
                            else
                                session.sessionIsFree(session.userId)
                        }.sortedBy { it.start }

                        if (filteredSessions.isEmpty()) return@forEachIndexed

                        Crossfade(targetState = showBookedSessions, label = "SessionFilter") { isBooked ->

                            Column(
                                modifier = Modifier.padding(bottom = 15.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TuThorText(
                                        text = "${localDate.dayOfWeek.getDisplayName(
                                            TextStyle.FULL, Locale.GERMAN)}, ${formatDateForDisplay(date)}",
                                        style = MaterialTheme.typography.labelLarge,
                                        modifier = Modifier.weight(1f).padding(vertical = 12.dp)
                                    )

                                    if(!isBooked) {
                                        SmallFloatingActionButton(
                                            onClick = {
                                                calendarViewModel.addTimeSlotToExistingDate(date)
                                                showStartTimePicker = true
                                            },
                                            containerColor = MaterialTheme.colorScheme.primary,
                                            contentColor = MaterialTheme.colorScheme.onPrimary
                                        ) {
                                            Icon(Icons.Filled.Add, "Zeitslot hinzufügen")
                                        }
                                    }
                                }

                                TuThorCard(
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp).animateContentSize()
                                ) {
                                    Column {
                                        filteredSessions.forEach { session ->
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

                                                if(!isBooked) {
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
                                        }
                                    }
                                }
                                if (index != sortedDates.lastIndex) {
                                    HorizontalDivider(thickness = 1.dp)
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
                        showBookedSessions = false
                    },
                    title = "Ende"
                )
            }


        }
        FloatingActionButton(
            onClick = { calendarViewModel.startAddingSession()
                showDatePicker = true },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            shape = CircleShape
        ) {
            Icon(Icons.Filled.Add, "Termin hinzufügen")
        }
    }


}
