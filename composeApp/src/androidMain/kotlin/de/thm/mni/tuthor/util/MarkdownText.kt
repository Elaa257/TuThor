package de.thm.mni.tuthor.util

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

@Composable
fun MarkdownText(text: String, modifier: Modifier = Modifier) {
    val processedText = text.replace("\n\n", "\n\n")

    val annotatedString = buildAnnotatedString {
        var currentIndex = 0

        // Bold: **text**
        "\\*\\*(.*?)\\*\\*".toRegex(RegexOption.DOT_MATCHES_ALL).findAll(processedText).forEach { match ->
            // Normaler Text VOR dem Bold
            append(processedText.substring(currentIndex, match.range.first))

            // Bold Text
            pushStyle(SpanStyle(fontWeight = FontWeight.Bold))
            append(match.groupValues[1])
            pop()

            currentIndex = match.range.last + 1
        }

        append(processedText.substring(currentIndex))

        // Restlicher Text

/*
        val annotatedString = buildAnnotatedString {
        val regex = "\\*\\*(.*?)\\*\\*".toRegex()
        var lastIndex = 0

        regex.findAll(text).forEach { match ->
            append(text.substring(lastIndex, match.range.first))

            pushStyle(SpanStyle(fontWeight = FontWeight.Bold))
            append(match.groupValues[1])
            pop()

            lastIndex = match.range.last + 1
        }

        append(text.substring(lastIndex))*/
    }

    Text(
        text = annotatedString,
        modifier = modifier,
        fontSize = 16.sp
    )
}
