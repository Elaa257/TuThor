package de.thm.mni.tuthor

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import de.thm.mni.tuthor.viewModels.BookingViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun BookingScreen(
    navController : NavController,
    bookingViewModel: BookingViewModel = koinViewModel()
){
    val sessionsByDate by bookingViewModel.sessionsByDate.collectAsState()

    val selectedSlot by bookingViewModel.selectedSlot.collectAsState()

    Column(
        modifier = Modifier.padding(horizontal = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

    }
}
