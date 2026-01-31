package de.thm.mni.tuthor.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.rememberAsyncImagePainter
import de.thm.mni.tuthor.baseUrl
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.URL

@Composable
fun ProfileImage(
    imageUrl: String? = null,
    isNewImage: Boolean = false
) {
    var bitmap by remember { mutableStateOf<android.graphics.Bitmap?>(null) }

    LaunchedEffect(imageUrl) {
        bitmap = null
        if(imageUrl != null && !isNewImage) {
            val bmp = withContext(Dispatchers.IO) {
                try {
                    val inputStream = URL("${baseUrl}/${imageUrl}").openStream()
                    BitmapFactory.decodeStream(inputStream)
                } catch (e: Exception) {
                    e.printStackTrace()
                    null
                }
            }
            bitmap = bmp
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(145.dp)
    ) {
        // turquoise circle
        Box(
            modifier = Modifier
                .size(80.dp)
                .offset(x = (-37).dp, y = (-15).dp)
                .background(color = MaterialTheme.colorScheme.primary, shape = CircleShape)
                .align(Alignment.Center)
        )

        // purple circle 1
        Box(
            modifier = Modifier
                .size(80.dp)
                .offset(x = (-20).dp, y = 40.dp)
                .background(color = MaterialTheme.colorScheme.secondary, shape = CircleShape)
                .align(Alignment.Center)
        )

        // purple circle 2
        Box(
            modifier = Modifier
                .size(110.dp)
                .offset(x = 5.dp, y = 18.dp)
                .background(color = MaterialTheme.colorScheme.secondary, shape = CircleShape)
                .align(Alignment.Center)
        )

        // blue circle
        Box(
            modifier = Modifier
                .size(90.dp)
                .offset(x = (-43).dp, y = 10.dp)
                .background(color = MaterialTheme.colorScheme.tertiary, shape = CircleShape)
                .align(Alignment.Center)
        )

        // profile image
        if (bitmap != null && !isNewImage) {
            Image(
                bitmap = bitmap!!.asImageBitmap(),
                contentDescription = "Profilbild",
                modifier = Modifier
                    .size(130.dp)
                    .clip(CircleShape)
                    .align(Alignment.Center),
                contentScale = ContentScale.Crop
            )
        } else if(isNewImage && imageUrl != null) {
            Image(
                painter = rememberAsyncImagePainter(imageUrl),
                contentDescription = "Profilbild",
                modifier = Modifier
                    .size(130.dp)
                    .clip(CircleShape)
                    .align(Alignment.Center),
                contentScale = ContentScale.Crop
            )
        } else {
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .align(Alignment.Center)
            )

            Box(
                modifier = Modifier
                .size(155.dp)
                .clip(CircleShape).align(Alignment.Center),
                contentAlignment = Alignment.Center
            ){
                Image(
                    painter = rememberVectorPainter(Icons.Filled.AccountCircle),
                    colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurface),
                    contentDescription = "Profilbild-Platzhalter",
                    modifier = Modifier.fillMaxSize().clip(CircleShape).align(Alignment.Center),
                    contentScale = ContentScale.Crop,
                    alignment = Alignment.Center
                )
            }
        }
    }
}