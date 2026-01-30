package de.thm.mni.tuthor.chat

import de.thm.mni.tuthor.chat.models.Message
import de.thm.mni.tuthor.chat.models.MessageResponseDTO
import de.thm.mni.tuthor.chat.models.Messages
import de.thm.mni.tuthor.user.basic.models.User
import de.thm.mni.tuthor.user.basic.models.Users
import kotlinx.serialization.Serializable
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.core.dao.id.IntIdTable
import org.jetbrains.exposed.v1.dao.IntEntity
import org.jetbrains.exposed.v1.dao.IntEntityClass
import org.jetbrains.exposed.v1.dao.load

object Chats : IntIdTable("chats") {
    val user1 = reference("user1", Users.id)
    val user2 = reference("user2", Users.id)
}

class Chat(id: EntityID<Int>) : IntEntity(id) {
    companion object : IntEntityClass<Chat>(Chats)
    var user1 by User referencedOn Chats.user1
    var user2 by User referencedOn Chats.user2
    val messages by Message referrersOn Messages.chatId

    fun toResponseDTO() : ChatResponseDTO {
        this.load(Chat::user1, Chat::user2, Chat::messages)
        return ChatResponseDTO(
            chatId = this.id.value,
            user1 = this.user1.toChatViewDTO(),
            user2 = this.user2.toChatViewDTO(),
            messages = this.messages.map { it.toResponseDTO() }
        )
    }
}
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

fun User.toChatViewDTO() : UserChatViewDTO {
    return UserChatViewDTO(this.name, this.id.value, if(hasProfilePicture) "profile-pics/$id/profileImage.jpg" else null )
}