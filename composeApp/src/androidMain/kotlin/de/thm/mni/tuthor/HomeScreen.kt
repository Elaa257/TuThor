package de.thm.mni.tuthor

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.thm.mni.tuthor.components.SmallButton
import de.thm.mni.tuthor.components.TuThorButton
import de.thm.mni.tuthor.theme.TuThorBackground
import de.thm.mni.tuthor.theme.lightText
import de.thm.mni.tuthor.theme.turquoiseAccent


@Composable
@Preview
fun HomeScreen(modifier: Modifier = Modifier) {

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(TuThorBackground)
            .padding(horizontal = 24.dp)
    ) {

        Spacer(Modifier.height(40.dp))

        // Logo + Blitze
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
        ) {
            /*
           Icon(
               painter = painterResource("ic_bolt.xml"),
               contentDescription = null,
               tint = turquoiseAccent,
               modifier = Modifier
                   .size(28.dp)
                   .align(Alignment.TopStart)
           )*/

            Image(
                painter = painterResource(id = R.drawable.logo),
                contentDescription = "Logo",
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .size(160.dp)
                    .padding(end = 10.dp)
            )

            Text(
                text = "TuThor",
                color = lightText,
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 12.dp, bottom = 16.dp)
            )
        }

        Spacer(Modifier.height(20.dp))

        Text(
            "Finde dein perfektes\nNachhilfe-Match",
            color = lightText,
            fontSize = 23.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 32.sp,
            modifier = Modifier.padding(start = 12.dp)
        )

        Spacer(Modifier.height(30.dp))

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            TuThorButton("Jetzt TuThor finden", backgroundColor = turquoiseAccent, onClick = { /*TODO: Navigation zu Search */ })
        }

        Spacer(Modifier.height(50.dp))

        Text(
            "Meist gesuchte Fächer",
            color = lightText,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(14.dp))

        FlowRow(
            modifier = Modifier.padding(11.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            /*TODO: Get most searched modules*/
            listOf(
                "Lineare Algebra",
                "Mathe 1",
                "Softwareengineering",
                "Java"
            ).forEach { subject ->
                SmallButton(subject, onClick = { /*TODO: Navigate to filtered Search */ })
            }
        }

        Spacer(Modifier.height(32.dp))

        Text(
            "So funktioniert's",
            color = lightText,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(22.dp))

        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Filled.Search,
                    "Search",
                    tint = lightText,
                    modifier = Modifier.size(28.dp)
                )
                Text("Fach\nwählen", color = lightText, textAlign = TextAlign.Center)
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Arrow",
                tint = lightText,
                modifier = Modifier.size(24.dp).align(Alignment.CenterVertically)
            )

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Default.Person,
                    "User",
                    tint = lightText,
                    modifier = Modifier.size(28.dp)
                )
                Text("TuThor\nauswählen", color = lightText, textAlign = TextAlign.Center)
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Arrow",
                tint = lightText,
                modifier = Modifier.size(24.dp).align(Alignment.CenterVertically)
            )

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.AutoMirrored.Default.Chat,
                    "Chat",
                    tint = lightText,
                    modifier = Modifier.size(28.dp)
                )
                Text("Anfrage\nsenden", color = lightText, textAlign = TextAlign.Center)
            }
        }

        Spacer(Modifier.weight(1f))
    }
}
