package de.thm.mni.tuthor.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import de.thm.mni.tuthor.R
import de.thm.mni.tuthor.theme.darkBlueAccent
import de.thm.mni.tuthor.theme.purpleAccent
import de.thm.mni.tuthor.theme.turquoiseAccent

@Composable
fun ProfileImage() {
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
                .background(color = turquoiseAccent, shape = CircleShape)
                .align(Alignment.Center)
        )

        // purple circle 1
        Box(
            modifier = Modifier
                .size(80.dp)
                .offset(x = (-20).dp, y = 40.dp)
                .background(color = purpleAccent, shape = CircleShape)
                .align(Alignment.Center)
        )

        // purple circle 2
        Box(
            modifier = Modifier
                .size(110.dp)
                .offset(x = 5.dp, y = 18.dp)
                .background(color = purpleAccent, shape = CircleShape)
                .align(Alignment.Center)
        )

        // blue circle
        Box(
            modifier = Modifier
                .size(90.dp)
                .offset(x = (-43).dp, y = 10.dp)
                .background(color = darkBlueAccent, shape = CircleShape)
                .align(Alignment.Center)
        )

        // profile image
        Image(
            painter = painterResource(id = R.drawable.drachenfrucht), /*TODO: replace*/
            contentDescription = "Profilbild",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(130.dp)
                .clip(CircleShape)
                .align(Alignment.Center)
        )
    }
}