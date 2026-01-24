package de.thm.mni.tuthor.chat

import de.thm.mni.tuthor.messages.Message
import de.thm.mni.tuthor.messages.MessageResponseDTO
import de.thm.mni.tuthor.messages.Messages
import de.thm.mni.tuthor.user.User
import de.thm.mni.tuthor.user.Users
import kotlinx.serialization.Serializable
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.core.dao.id.IntIdTable
import org.jetbrains.exposed.v1.dao.IntEntity
import org.jetbrains.exposed.v1.dao.IntEntityClass

object Chats : IntIdTable("chats") {
    val user1 = reference("user1", Users.id)
    val user2 = reference("user2", Users.id)
}

class Chat(id: EntityID<Int>) : IntEntity(id) {
    companion object : IntEntityClass<Chat>(Chats)
    var user1 by User referencedOn Chats.user1
    var user2 by User referencedOn Chats.user2
    val messages by Message referrersOn Messages.chatId

}
@Serializable
data class ChatCreateDTO(val user1 : Int, val user2 : Int)

@Serializable
data class ChatResponseDTO(val chatId : Int, val user1 : Int, val user2 : Int, val messages : List<MessageResponseDTO>)
