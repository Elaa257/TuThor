package de.thm.mni.tuthor.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.dp

@Composable
fun TuThorTopBar(
    modifier: Modifier = Modifier,
    text: String = "",
    onIconClick: (() -> Unit)? = null,
    button: (@Composable () -> Unit)? = null,
    subScreen: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    Column(modifier = modifier.fillMaxWidth().then(
        if (onClick != null)
            Modifier.clickable { onClick() }
        else Modifier
    )) {

    Row(
        modifier = Modifier
            .fillMaxWidth().height(68.dp)
            .padding(start = 18.dp, end = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {

        if (onIconClick != null) {
            IconButton(onClick = onIconClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "zurück",
                    modifier = Modifier
                        .size(30.dp)
                )
            }
        }

        TuThorText(
            text = text,
            style = if(subScreen) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(start = if (onIconClick != null) 20.dp else 0.dp).weight(1f)
        )

        button?.invoke()
    }

    HorizontalDivider(
        thickness = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .shadow(8.dp),
    )}
}