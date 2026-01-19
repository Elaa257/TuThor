package de.thm.mni.tuthor.types

data class UserWithSessions(
    val user: User,
    val sessionsByDate: Map<String, List<Session>>
)
