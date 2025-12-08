package de.thm.mni.tuthor

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import de.thm.mni.tuthor.components.BottomNavBar
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
@Preview
fun App() {
    Scaffold(
        bottomBar = {
            BottomNavBar(
                onSearchClick = { /*TODO: Navigation zu HomeScreen */ },
                onChatClick = { /*TODO: Navigation zu ChatScreen */ },
                onUserClick = { /*TODO: Navigation zu UserScreen */ }
            )
        }
    ) { padding ->
        HomeScreen(modifier = Modifier.padding(padding))
    }
}