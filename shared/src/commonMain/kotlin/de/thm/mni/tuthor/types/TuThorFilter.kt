package de.thm.mni.tuthor.types

data class TuThorFilter(
    val universities: Set<Int> = emptySet(),
    val modules: Set<Int> = emptySet(),
    val fieldsOfStudy: Set<Int> = emptySet(),
    val hourlyRate: Int = 15
)
