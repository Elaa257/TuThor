package de.thm.mni.tuthor.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

@Composable
fun TuthorAlertDialog(
    confirmText: String = "Löschen",
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    title : String,
    text: String
) {
    AlertDialog(
        containerColor = MaterialTheme.colorScheme.surface,
        onDismissRequest = onDismiss,
        title = { TuThorText(text = title, style = MaterialTheme.typography.labelLarge) },
        text = { TuThorText(text = text) },
        confirmButton = {
            SmallButton(
                text = confirmText,
                backgroundColor = MaterialTheme.colorScheme.errorContainer,
                textColor = MaterialTheme.colorScheme.onErrorContainer,
                onClick = onConfirm
            )
        },
        dismissButton = {
            SmallButton(
                text = "Abbrechen",
                backgroundColor = MaterialTheme.colorScheme.surfaceVariant,
                onClick = onDismiss
            )
        }
    )
}