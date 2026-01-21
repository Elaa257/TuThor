package de.thm.mni.tuthor.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

@Composable
fun TuthorAlertDialog(
    confirmText: String = "Löschen",
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    confirmButton: (@Composable () -> Unit)? = null,
    title: String,
    text: @Composable () -> Unit
) {
    AlertDialog(
        containerColor = MaterialTheme.colorScheme.surface,
        onDismissRequest = onDismiss,
        title = {TuThorText(text = title, style = MaterialTheme.typography.labelLarge)},
        text = text,
        confirmButton = {
            if (confirmButton != null) {
                confirmButton()
            } else {
                SmallButton(
                    text = confirmText,
                    backgroundColor = MaterialTheme.colorScheme.errorContainer,
                    onClick = onConfirm,
                    textColor = MaterialTheme.colorScheme.onErrorContainer
                )
            }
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