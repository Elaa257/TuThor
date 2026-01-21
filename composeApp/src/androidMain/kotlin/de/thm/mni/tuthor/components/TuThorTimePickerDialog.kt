package de.thm.mni.tuthor.components

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TimePickerState
import androidx.compose.runtime.Composable

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TuThorTimePickerDialog(
    timePickerState: TimePickerState,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    title: String
) {
    TuthorAlertDialog(
        onDismiss = onDismiss,
        confirmButton = {
            SmallButton(
                text = "OK",
                backgroundColor = MaterialTheme.colorScheme.primary,
                onClick = onConfirm,
                textColor = MaterialTheme.colorScheme.onPrimary
            )
        },
        title = title,
        text = {
            TimeInput(state = timePickerState)
        },
        onConfirm = onConfirm
    )
}