package de.thm.mni.tuthor.types
import kotlinx.serialization.Serializable

@Serializable
data class ChatUiModel (
    val chatId: Int,
    val user1Id: Int,
    val user2Id: Int,
    val messages: List<Message>
)

@Serializable
data class UserChatViewDTO(val name: String)

@Serializable
data class ChatViewResponseDTO(val otherUser: UserChatViewDTO, val chatId : Int, val lastMessage : Message)