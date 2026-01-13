package de.thm.mni.tuthor.types

import java.util.Date

class User(
    val id : Int,
    val name: String = "Max Mustermann",
    val fieldOfStudy: String = "Master Informatik",
    val university: String = "Technische Hochschule Mittelhessen",
    val isTuThor: Boolean = true /*TODO: check whether user has modules etc.*/,
    val stars: Float = 4.0f,
    val numberOfReviews: Int = 15,
    val payPerHour: Int = 20,
    val commonSkills: List<String> = listOf("Mathematik", "LaTex"),
    val modules: List<String> = listOf("LA", "Datenbanken"),
    val appointments : List<Date> = emptyList<Date>()
)