package de.thm.mni.tuthor.types

enum class EmailRule(val error: String) {
    NO_WHITE_SPACES("E-Mail darf keine Leerzeichen enthalten"),
    VALID("Ungültige E-Mail-Adresse")
}