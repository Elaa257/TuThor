package de.thm.mni.tuthor.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import de.thm.mni.tuthor.R
import de.thm.mni.tuthor.theme.TuThorBackground
import de.thm.mni.tuthor.theme.darkText
import de.thm.mni.tuthor.theme.lightText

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
        HorizontalDivider(thickness = 1.dp, color = darkText)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(TuThorBackground)
                .padding(vertical = 18.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = "Search",
                tint = lightText,
                modifier = Modifier
                    .size(30.dp)
                    .clickable { onSearchClick() }
            )
            Icon(
                painter = painterResource(R.drawable.chat_left_text),
                contentDescription = "Chat",
                tint = lightText,
                modifier = Modifier
                    .size(30.dp)
                    .clickable { onChatClick() }
            )
            Icon(
                imageVector = Icons.Filled.Person,
                contentDescription = "User",
                tint = lightText,
                modifier = Modifier
                    .size(30.dp)
                    .clickable { onUserClick() }
            )
        }
        HorizontalDivider(thickness = 1.dp, color = darkText)
    }
}
