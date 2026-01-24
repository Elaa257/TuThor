package de.thm.mni.tuthor.types

import kotlinx.serialization.Serializable

@Serializable
data class Message(
    val id: Int,
    val chatId: Int,
    val senderId: Int,
    val content: String,
    val timeStamp: String)

@Serializable
data class MessageCreateDTO(val content : String)

