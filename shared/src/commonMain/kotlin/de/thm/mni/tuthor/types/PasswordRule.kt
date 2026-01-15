package de.thm.mni.tuthor.types

enum class PasswordRule(val error: String) {
    MIN_LENGTH("Passwort muss mindestens 8 Zeichen lang sein"),
    UPPERCASE("Passwort muss mindestens einen Großbuchstaben haben"),
    LOWERCASE("Passwort muss mindestens einen Kleinbuchstaben haben"),
    DIGIT("Passwort muss mindestens eine Zahl haben"),
    SPECIAL("Passwort muss mindestens ein Sonderzeichen haben"),

    MATCH("Passwort stimmt nicht überein")
}