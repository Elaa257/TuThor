package de.thm.mni.tuthor.types

enum class SelectionType(
    val title: String
) {
    UNIVERSITY(
        title = "Hochschule"
    ),
    FIELDOFSTUDY(
        title = "Studiengang"
    ),
    MODULE(
        title = "Module"
    ),

    SKILL(
        title = "Allgemeine Skills"
    )
}