package de.thm.mni.tuthor.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import de.thm.mni.tuthor.R
import de.thm.mni.tuthor.components.ClearSearchOnEnter
import de.thm.mni.tuthor.components.SmallButton
import de.thm.mni.tuthor.components.TuThorButton
import de.thm.mni.tuthor.components.TuThorText


@Composable
fun HomeScreen(
    onSearchClick: () -> Unit
) {
    ClearSearchOnEnter()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
    ) {
        item {
            Spacer(Modifier.height(20.dp))

            // Logo
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.logo),
                    contentDescription = "Logo",
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .size(160.dp)
                        .padding(end = 10.dp)
                )

                TuThorText(
                    text = "TuThor",
                    style = MaterialTheme.typography.displayLarge,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 12.dp, bottom = 16.dp)
                )
            }

            Spacer(Modifier.height(20.dp))

            TuThorText(
                text = "Finde dein perfektes\nNachhilfe-Match",
                style = MaterialTheme.typography.displaySmall,
                modifier = Modifier.padding(start = 12.dp)
            )

            Spacer(Modifier.height(30.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                TuThorButton(
                    "Jetzt TuThor finden",
                    backgroundColor = MaterialTheme.colorScheme.primary,
                    onClick = onSearchClick)
            }

            Spacer(Modifier.height(50.dp))

            TuThorText(
                text = "Meist gesuchte Fächer",
                style = MaterialTheme.typography.titleMedium,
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
                    SmallButton(
                        text = subject,
                        shape = MaterialTheme.shapes.extraSmall,
                        onClick = { /*TODO: Navigate to filtered Search */ })
                }
            }

            Spacer(Modifier.height(32.dp))

            TuThorText(
                text = "So funktioniert's",
                style = MaterialTheme.typography.titleMedium,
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
                        modifier = Modifier.size(28.dp)
                    )
                    TuThorText(text = "Fach\nwählen", textAlign = TextAlign.Center)
                }

                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Arrow",
                    modifier = Modifier.size(24.dp).align(Alignment.CenterVertically)
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        "User",
                        modifier = Modifier.size(28.dp)
                    )
                    TuThorText(text = "TuThor\nauswählen", textAlign = TextAlign.Center)
                }

                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Arrow",
                    modifier = Modifier.size(24.dp).align(Alignment.CenterVertically)
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = ImageVector.vectorResource(id = R.drawable.chat),
                        "Chat",
                        modifier = Modifier.size(28.dp)
                    )
                    TuThorText(text = "Anfrage\nsenden", textAlign = TextAlign.Center)
                }
            }
        }
    }
}
