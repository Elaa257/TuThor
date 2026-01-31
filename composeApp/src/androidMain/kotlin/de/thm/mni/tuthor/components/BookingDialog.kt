package de.thm.mni.tuthor.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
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
    bookingViewModel: BookingViewModel = koinViewModel(),
    onDismissRequest: () -> Unit,
    onConfirmation: (Int) -> Unit,
) {
    val sessionsByDate by bookingViewModel.sessionsByDate.collectAsState()

    val selectedDateIndex by bookingViewModel.selectedDateIndex.collectAsState()

    val selectedBookingSlot by bookingViewModel.selectedBookingSlot.collectAsState()

    val selectedSessions by bookingViewModel.selectedSessions.collectAsState()

    val errorMessage by bookingViewModel.errorMessage.collectAsState()

    Dialog(onDismissRequest = { onDismissRequest() }) {
        TuThorCard {
            Column {
                TuThorTopBar(text = "Terminauswahl", subScreen = true,
                    onIconClick = onDismissRequest
                )
                if (selectedSessions.isEmpty() && bookingViewModel.isLoading.collectAsState().value) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.5f)),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator()
                    }
                } else {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        TuThorCard(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.padding(bottom = 20.dp)
                        ) {
                            Box {
                                LazyRow(
                                    modifier = Modifier
                                        .padding(8.dp)
                                        .fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically,
                                    contentPadding = PaddingValues(horizontal = 8.dp)
                                ) {
                                    val visibleSlots = 5
                                    val totalDates = sessionsByDate.toSortedMap().toList().size

                                    val totalPlaceholders = (visibleSlots - totalDates).coerceAtLeast(0)
                                    val placeholdersPerSide = totalPlaceholders / 2
                                    val extraPlaceholder = if (totalPlaceholders % 2 == 1) 1 else 0

                                    items(placeholdersPerSide) {
                                        PlaceholderSlotBox()
                                    }

                                    itemsIndexed(
                                        sessionsByDate.toSortedMap().toList()
                                    ) { index, (date, sessions) ->
                                        val localDate = LocalDate.parse(date)

                                        Box(
                                            modifier = Modifier
                                                .size(50.dp)
                                                .background(
                                                    color = if (selectedDateIndex == index) MaterialTheme.colorScheme.primary
                                                    else MaterialTheme.colorScheme.surfaceVariant,
                                                    shape = MaterialTheme.shapes.extraSmall
                                                )
                                                .clickable {
                                                    bookingViewModel.changeSelectedDate(
                                                        index,
                                                        sessions
                                                    )
                                                }
                                        ) {
                                            Column(
                                                modifier = Modifier.fillMaxSize(),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.Center
                                            ) {
                                                TuThorText(
                                                    text = "${
                                                        localDate.dayOfWeek.getDisplayName(
                                                            TextStyle.SHORT_STANDALONE,
                                                            Locale.GERMAN
                                                        )
                                                    }",
                                                )
                                                TuThorText(
                                                    text = formatDateForDisplay(date).substringBefore(
                                                        "."
                                                    )
                                                )
                                            }
                                        }
                                    }

                                    items(placeholdersPerSide + extraPlaceholder) {
                                        PlaceholderSlotBox()
                                    }
                                }
                                val surfaceColor = MaterialTheme.colorScheme.surfaceVariant
                                Box(
                                    modifier = Modifier
                                        .matchParentSize()
                                        .drawWithContent {
                                            drawContent()
                                            val gradientWidth = 30.dp.toPx()
                                            drawRect(
                                                brush = Brush.horizontalGradient(
                                                    colors = listOf(
                                                        surfaceColor,
                                                        Color.Transparent
                                                    ),
                                                    startX = 0f,
                                                    endX = gradientWidth
                                                ),
                                                size = size.copy(width = gradientWidth)
                                            )
                                            drawRect(
                                                brush = Brush.horizontalGradient(
                                                    colors = listOf(
                                                        Color.Transparent,
                                                        surfaceColor
                                                    ),
                                                    startX = size.width - gradientWidth,
                                                    endX = size.width
                                                ),
                                                size = size.copy(width = gradientWidth),
                                                topLeft = Offset(size.width - gradientWidth, 0f)
                                            )
                                        }
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 15.dp)
                    ) {
                        if (selectedSessions.isEmpty()) {
                            TuThorText(text = "Keine Termine verfügbar", textAlign = TextAlign.Center)
                        } else {
                            val date = LocalDate.parse(selectedSessions.first().date)
                            val dayOfWeek = date.dayOfWeek.getDisplayName(
                                TextStyle.SHORT_STANDALONE,
                                Locale.GERMAN
                            )
                            val day = date.dayOfMonth
                            val month = date.month.getDisplayName(TextStyle.FULL, Locale.GERMAN)
                            TuThorText(
                                modifier = Modifier.padding(bottom = 10.dp),
                                style = MaterialTheme.typography.labelLarge,
                                text = "${dayOfWeek}, ${day}. $month - Freie Termine"
                            )

                            selectedSessions.forEachIndexed { index, session ->
                                val isSelected = selectedBookingSlot?.id == session.id

                                TuThorCard(
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                        disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth(),
                                    onClick = {
                                        if (isSelected) {
                                            bookingViewModel.clearSlotSelection()
                                        } else {
                                            bookingViewModel.selectSlot(session)
                                        }
                                    }
                                ) {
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

                                        if (isSelected) {
                                            Icon(
                                                imageVector = Icons.Filled.CheckCircle,
                                                contentDescription = "Zeitslot ausgewählt",
                                                tint = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 40.dp, bottom = 30.dp),
                        verticalArrangement = Arrangement.Bottom,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        errorMessage?.let {
                            TuThorText(modifier = Modifier.fillMaxWidth(), text = it, textColor = MaterialTheme.colorScheme.error,
                                textAlign = TextAlign.Center )
                            Spacer(Modifier.height(10.dp))
                        }

                        SmallButton(
                            text = if (selectedBookingSlot  != null) "Termin anfragen" else "Wähle einen Termin",
                            backgroundColor = MaterialTheme.colorScheme.primary,
                            enabled = selectedBookingSlot != null,
                            style = MaterialTheme.typography.bodySmall,
                            onClick = {
                                bookingViewModel.sendBookingRequest(
                                    onSuccess = onConfirmation
                                )
                            }
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        SmallButton(
                            text = "Abbrechen",
                            backgroundColor = MaterialTheme.colorScheme.surfaceVariant,
                            onClick = onDismissRequest
                        )
                    }
                }
            }
        }
    }
}