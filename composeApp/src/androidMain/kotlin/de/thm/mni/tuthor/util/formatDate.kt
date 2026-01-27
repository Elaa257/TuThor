package de.thm.mni.tuthor.util

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

fun formatDateForDisplay(dateString: String): String {
    val inputFormatter = DateTimeFormatter.ISO_LOCAL_DATE
    val outputFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")

    val date = LocalDate.parse(dateString, inputFormatter)
    return date.format(outputFormatter)
}

fun formatTimeForDisplay(dateString: String): String {
    val inputFormatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME
    val outputFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")

    val date = LocalDateTime.parse(dateString, inputFormatter)
    return date.format(outputFormatter)
}

fun formatToISODate(millis: Long?): String {
    return Instant.ofEpochMilli(millis!!)
        .atZone(ZoneId.systemDefault())
        .toLocalDate()
        .toString()
}