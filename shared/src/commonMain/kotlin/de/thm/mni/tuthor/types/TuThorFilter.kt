package de.thm.mni.tuthor.types

data class TuThorFilter(
    val universities: List<University> = listOf(),
    val skills: List<Skill> = listOf(),
    val modules: List<Module> = listOf(),
    val fieldsOfStudy: List<FieldOfStudy> = listOf(),
    val hourlyRate: Int = 15
)
