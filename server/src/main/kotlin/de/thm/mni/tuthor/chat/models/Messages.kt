package de.thm.mni.tuthor.chat.models


//import de.thm.mni.tuthor.chat.models.ChatResponseDTO
import de.thm.mni.tuthor.user.basic.models.User
import de.thm.mni.tuthor.user.basic.models.Users
import kotlinx.datetime.LocalDateTime
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.core.dao.id.IntIdTable
import org.jetbrains.exposed.v1.dao.IntEntity
import org.jetbrains.exposed.v1.dao.IntEntityClass
import org.jetbrains.exposed.v1.datetime.datetime


object Messages : IntIdTable("models") {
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
       return MessageResponseDTO (id.value ,sender.id.value, chat.id.value, content, timeStamp.toString())
    }
}
data class MessageDomain(val id : Int, val sender : Int, val chat : Int, val content : String,
                         val timestamp : LocalDateTime,val isRead : Boolean, val isRequest: Boolean )

