package de.thm.mni.tuthor.components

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
import androidx.compose.material3.IconButton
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
        HorizontalDivider(thickness = 1.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            IconButton(
                onClick = { onSearchClick() }
            ) {
                Icon(
                    imageVector = Icons.Filled.Home,
                    contentDescription = "Home",
                    modifier = Modifier
                        .size(30.dp)
                )
            }
            IconButton(
                onClick = { onChatClick() }
            ) {
                Icon(
                    imageVector = ImageVector.vectorResource(id = R.drawable.chat),
                    contentDescription = "Chat",
                    modifier = Modifier
                        .size(30.dp)
                )
            }
            IconButton(
                onClick = { onUserClick() }
            ) {
                Icon(
                    imageVector = Icons.Filled.Person,
                    contentDescription = "User",
                    modifier = Modifier
                        .size(30.dp)
                )
            }
        }
        HorizontalDivider(thickness = 1.dp)
    }
}
