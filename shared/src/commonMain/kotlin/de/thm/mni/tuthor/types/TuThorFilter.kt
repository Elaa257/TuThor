package de.thm.mni.tuthor.types

data class TuThorFilter(
    val universities: Set<String> = emptySet(),
    val fieldsOfStudy: Set<String> = emptySet(),
    val modules: Set<String> = emptySet(),
    val hourlyRate: Int = 15
)
