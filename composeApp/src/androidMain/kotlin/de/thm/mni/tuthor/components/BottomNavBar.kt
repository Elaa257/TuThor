package de.thm.mni.tuthor.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import de.thm.mni.tuthor.R

@Composable
fun BottomNavBar(
    onSearchClick: () -> Unit = {},
    onChatClick: () -> Unit = {},
    onUserClick: () -> Unit = {}
) {
    Column (
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
    ){
        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.onTertiaryContainer)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 18.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Icon(
                imageVector = Icons.Filled.Home,
                contentDescription = "Home",
                modifier = Modifier
                    .size(30.dp)
                    .clickable { onSearchClick() }
            )
            Icon(
                imageVector = ImageVector.vectorResource(id = R.drawable.chat),
                contentDescription = "Chat",
                modifier = Modifier
                    .size(30.dp)
                    .clickable { onChatClick() }
            )
            Icon(
                imageVector = Icons.Filled.Person,
                contentDescription = "User",
                modifier = Modifier
                    .size(30.dp)
                    .clickable { onUserClick() }
            )
        }
        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.onTertiaryContainer)
    }
}
