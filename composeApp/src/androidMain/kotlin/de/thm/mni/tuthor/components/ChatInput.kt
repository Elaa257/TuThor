package de.thm.mni.tuthor.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun ChatInput(
    modifier: Modifier = Modifier,
    onSend: (String) -> Unit
) {
    var text by remember { mutableStateOf("") }

        Column(modifier = modifier) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {
                TextField(
                    value = text,
                    placeholder = { Text(text = "Schreibe eine Nachricht...") },
                    onValueChange = { text = it },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp, max = 150.dp),
                    singleLine = false,
                    maxLines = 5,
                    shape = MaterialTheme.shapes.large,
                    colors = TextFieldDefaults.colors(
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                        unfocusedIndicatorColor = Color.Transparent,
                    ),
                    trailingIcon = {
                        IconButton(
                            onClick = { if (text.isNotBlank()) {
                                onSend(text)
                                text = ""
                            }
                            }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                tint = if (text.isNotBlank()) MaterialTheme.colorScheme.primary else TextFieldDefaults.colors().unfocusedPlaceholderColor,
                                contentDescription = "Nachricht senden"
                            )
                        }
                    }
                )
            }
        }
}