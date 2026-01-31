package de.thm.mni.tuthor.util

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight

@Composable
fun MarkdownText(text: String, modifier: Modifier = Modifier) {
    val processedText = text.replace("\n\n", "\n\n")

    val annotatedString = buildAnnotatedString {
        var currentIndex = 0

        "\\*\\*(.*?)\\*\\*".toRegex(RegexOption.DOT_MATCHES_ALL).findAll(processedText).forEach { match ->

            append(processedText.substring(currentIndex, match.range.first))

            pushStyle(SpanStyle(fontWeight = FontWeight.Bold))
            append(match.groupValues[1])
            pop()

            currentIndex = match.range.last + 1
        }

        append(processedText.substring(currentIndex))
    }

    Text(
        text = annotatedString,
        modifier = modifier,
        fontSize = MaterialTheme.typography.bodySmall.fontSize
    )
}

fun String.plainText(): String {
    return this
        // **Fett** → Fett
        .replace(Regex("\\*\\*(.*?)\\*\\*"), "$1")
        // *Kursiv* → Kursiv
        .replace(Regex("\\*(.*?)\\*"), "$1")
        // __Fett__ → Fett
        .replace(Regex("__(.*?)__"), "$1")
        // _Kursiv_ → Kursiv
        .replace(Regex("_(.*?)_"), "$1")
        // ```Code``` → Code
        .replace(Regex("```.*?```", RegexOption.DOT_MATCHES_ALL), "")
        // # Header → Header
        .replace(Regex("^#{1,6}\\s*(.*)$", RegexOption.MULTILINE), "$1")
        // [Link](url) → Link
        .replace(Regex("\\[(.*?)\\]\\(.*\\)"), "$1")
        // > Zitat → Zitat
        .replace(Regex("^>\\s*(.*)$", RegexOption.MULTILINE), "$1")
        // Zeilenweises Cleanup
        .trim()
        .replace(Regex("\\n\\s*\\n"), "\n")  // Mehrfache Leerzeilen → 1
}

