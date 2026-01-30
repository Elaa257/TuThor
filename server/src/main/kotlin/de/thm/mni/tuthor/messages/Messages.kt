package de.thm.mni.tuthor.messages


import de.thm.mni.tuthor.chat.Chat
//import de.thm.mni.tuthor.chat.ChatResponseDTO
import de.thm.mni.tuthor.chat.Chats
import de.thm.mni.tuthor.user.basic.models.User
import de.thm.mni.tuthor.user.basic.models.Users
import kotlinx.serialization.Serializable
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.core.dao.id.IntIdTable
import org.jetbrains.exposed.v1.dao.IntEntity
import org.jetbrains.exposed.v1.dao.IntEntityClass
import org.jetbrains.exposed.v1.datetime.datetime


object Messages : IntIdTable("messages") {
    val senderId = reference("sender_id", Users)
    val chatId = reference("chat_id", Chats)
    val content = text("content")
    val timestamp = datetime("timestamp")
    val isRequest = bool("is_request")
    val isRead = bool("is_read")
}
class Message(id: EntityID<Int>) : IntEntity(id) {
    companion object : IntEntityClass<Message>(Messages)
    var sender by User referencedOn Messages.senderId
    var content by  Messages.content
    var chat by Chat referencedOn Messages.chatId
    var timeStamp by Messages.timestamp
    var isRequest by Messages.isRequest
    var isRead by Messages.isRead


    fun toResponseDTO() : MessageResponseDTO {
       return MessageResponseDTO (id.value ,sender.id.value, chat.id.value, content, timeStamp.toString(), isRequest = isRequest, isRead = isRead)
    }
}

@Serializable
data class MessageResponseDTO(val id :Int ,val sender : Int, val chatId : Int , val content : String, val timeStamp : String, val isRequest: Boolean, val isRead: Boolean)
@Serializable
data class MessageCreateDTO(val content : String)