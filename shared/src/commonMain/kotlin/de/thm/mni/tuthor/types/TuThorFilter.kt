package de.thm.mni.tuthor.types

data class TuThorFilter(
    val universities: List<University>? = null,
    val skills: List<Skill>? = null,
    val modules: List<Module>? = null,
    val fieldsOfStudy: List<FieldOfStudy>? = null,
    val hourlyRate: Int? = null
)
