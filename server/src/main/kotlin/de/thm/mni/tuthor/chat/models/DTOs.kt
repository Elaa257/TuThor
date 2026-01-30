package de.thm.mni.tuthor.chat.models

import kotlinx.serialization.Serializable

@Serializable
data class MessageResponseDTO(val id :Int ,val sender : Int, val chatId : Int , val content : String, val timeStamp : String)

@Serializable
data class MessageCreateDTO(val content : String)