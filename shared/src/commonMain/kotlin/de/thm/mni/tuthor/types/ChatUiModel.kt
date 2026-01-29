package de.thm.mni.tuthor.types
import kotlinx.serialization.Serializable

@Serializable
data class ChatUiModel (
    val chatId: Int,
    val user1: UserChatViewDTO,
    val user2: UserChatViewDTO,
    val messages: List<Message>
)

@Serializable
data class UserChatViewDTO(val name: String, val id : Int, val profilePicture : String? = null)

@Serializable
data class ChatViewResponseDTO(val otherUser: UserChatViewDTO, val chatId : Int, val lastMessage : Message?)

@Serializable
data class ChatFullViewResponseDTO(val otherUser : UserChatViewDTO,val chat : ChatUiModel)