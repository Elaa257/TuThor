package de.thm.mni.tuthor.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ImageUploader(
    onSelected: (Uri?) -> Unit
) {
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        onSelected(uri)
    }

    Spacer(Modifier.height(20.dp))

    SmallButton(text = "Profilbild hochladen", onClick = {
        imagePickerLauncher.launch("image/*")
    })

    Spacer(Modifier.height(30.dp))
}