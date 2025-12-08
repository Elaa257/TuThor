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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.thm.mni.tuthor.theme.TuThorBackground
import de.thm.mni.tuthor.theme.TuThorCards
import de.thm.mni.tuthor.theme.lightText
import org.jetbrains.compose.resources.painterResource
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.res.painterResource


@Composable
fun HomeScreen() {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TuThorBackground)
            .padding(horizontal = 24.dp)
    ) {

        Spacer(Modifier.height(40.dp))

        // Logo + Blitze
        Box(Modifier.fillMaxWidth()) {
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
                contentDescription = "App Logo",
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(120.dp)
            )
        }

        Spacer(Modifier.height(32.dp))

        Text(
            "TuThor",
            color = lightText,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            "Finde dein perfektes\nNachhilfe-Match",
            color = lightText,
            fontSize = 20.sp
        )

        Spacer(Modifier.height(20.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .background(TuThorCards, RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text("Jetzt TuThor finden", color = lightText, fontSize = 18.sp)
        }

        Spacer(Modifier.height(30.dp))

        Text(
            "Meist gesuchte Fächer",
            color = lightText,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(16.dp))

        FlowRow(
            modifier = Modifier.padding(12.dp)
        ) {
            listOf(
                "Lineare Algebra",
                "Mathe 1",
                "Softwareengineering",
                "Java"
            ).forEach { subject ->
                Box(
                    modifier = Modifier
                        .background(TuThorCards, RoundedCornerShape(10.dp))
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Text(subject, color = lightText)
                }
            }
        }

        Spacer(Modifier.height(32.dp))

        Text(
            "So funktioniert's",
            color = lightText,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(20.dp))

        Row(
            Modifier.fillMaxWidth(),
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

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Default.Person,
                    "User",
                    tint = lightText,
                    modifier = Modifier.size(28.dp)
                )
                Text("TuThor\nauswählen", color = lightText, textAlign = TextAlign.Center)
            }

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

        // Bottom Navigation
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Icon(imageVector = Icons.Filled.Search, "Search", tint = lightText, modifier = Modifier.size(28.dp))
            Icon(imageVector = Icons.AutoMirrored.Default.Chat, "Chat", tint = lightText, modifier = Modifier.size(28.dp))
            Icon(imageVector = Icons.Default.Person, "User", tint = lightText, modifier = Modifier.size(28.dp))
        }
    }
}
