package de.thm.mni.tuthor.chat.models

import de.thm.mni.tuthor.sessionRequests.models.SessionRequestResponseDTO
import de.thm.mni.tuthor.user.basic.models.User
import de.thm.mni.tuthor.user.basic.models.UserDomain
import kotlinx.serialization.Serializable

@Serializable
data class MessageResponseDTO(val id :Int ,val sender : Int, val chatId : Int , val content : String, val timeStamp : String, val isRead : Boolean, val request : SessionRequestResponseDTO? = null )

@Serializable
data class MessageCreateDTO(val content : String)

@Serializable
data class ChatCreateDTO(val user1 : Int, val user2 : Int)

@Serializable
data class ChatResponseDTO(val chatId: Int, val user1: UserChatViewDTO, val user2: UserChatViewDTO, val messages: List<MessageResponseDTO>)

@Serializable
data class ChatViewResponseDTO(val otherUser: UserChatViewDTO, val chatId : Int, val lastMessage : MessageResponseDTO?)

@Serializable
data class ChatFullViewResponseDTO(val otherUser : UserChatViewDTO,val chat : ChatResponseDTO)

@Serializable
data class UserChatViewDTO(val name: String, val id : Int, val profilePicture : String? = null)

fun UserDomain.toChatViewDTO() : UserChatViewDTO {
    return UserChatViewDTO(this.name, this.id, profilePicturePath )
}