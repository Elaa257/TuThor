package de.thm.mni.tuthor.types
import kotlinx.serialization.Serializable

@Serializable
data class ChatUiModel (
    val chatId: Int,
    val user1: Int,
    val user2: Int,
    val messages: List<Message>
)

@Serializable
data class UserChatViewDTO(val name: String, val id : Int)

@Serializable
data class ChatViewResponseDTO(val otherUser: UserChatViewDTO, val chatId : Int, val lastMessage : Message?)