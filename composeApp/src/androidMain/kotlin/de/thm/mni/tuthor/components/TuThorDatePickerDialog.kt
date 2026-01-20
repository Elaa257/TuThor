package de.thm.mni.tuthor.components

import androidx.compose.foundation.layout.sizeIn
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DatePickerState
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun TuThorDatePickerDialog(
    datePickerState: DatePickerState,
    onDissmis: () -> Unit,
    onConfirm: () -> Unit
) {
    DatePickerDialog(
        onDismissRequest = onDissmis,
        confirmButton = {
            TextButton(
                onClick = onConfirm
            ) {
                TuThorText(text = "OK")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDissmis
            ) {
                TuThorText(text = "Abbrechen")
            }
        }
    ) {
        DatePicker(
            state = datePickerState,
            modifier = Modifier.sizeIn(maxWidth = 350.dp)
        )
    }
}