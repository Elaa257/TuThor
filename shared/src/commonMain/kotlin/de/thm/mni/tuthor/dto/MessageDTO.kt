package de.thm.mni.tuthor.dto

import kotlinx.serialization.Serializable

@Serializable
data class Message(
    val id: Int,
    val chatId: Int,
    val sender: Int,
    val content: String,
    val timeStamp: String,
    val request : SessionRequestResponseDTO? = null,
    val isRead: Boolean)

@Serializable
data class MessageCreateDTO(val content : String)

