package de.thm.mni.tuthor.types

data class Message(
    val id: Int,
    val chatId: Int,
    val senderId: Int,
    val text: String,
    val time: String)
