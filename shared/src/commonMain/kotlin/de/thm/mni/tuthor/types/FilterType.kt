package de.thm.mni.tuthor.types


/*TODO: use api*/
enum class FilterType(
    val title: String,
    val options: List<String>
) {
    UNIVERSITY(
        title = "Hochschule",
        options = listOf(
            "Justus-Liebig Universität",
            "Technische Hochschule Mittelhessen",
            "Goethe Universität Frankfurt"
        )
    ),
    FIELDOFSTUDY(
        title = "Studiengang",
        options = listOf(
            "Bachelor Informatik",
            "Bachelor Ingenieur-Informatik",
            "Master Informatik",
            "Bachelor Digital Media Systems",
        )
    ),
    MODULE(
        title = "Modul",
        options = listOf(
            "Mathematik I",
            "Programmieren",
            "Datenbanken",
            "Software Engineering"
        )
    )
}