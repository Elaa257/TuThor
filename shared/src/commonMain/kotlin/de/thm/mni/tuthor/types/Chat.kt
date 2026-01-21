package de.thm.mni.tuthor.types

data class Chat (
    val id: Int,
    val user1Id: Int,
    val user2Id: Int,
    val messages: List<Message>
)