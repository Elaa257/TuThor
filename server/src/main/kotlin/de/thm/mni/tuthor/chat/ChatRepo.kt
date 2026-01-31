package de.thm.mni.tuthor.chat

import de.thm.mni.tuthor.helpers.IdNotFoundException
import de.thm.mni.tuthor.messages.Message
import de.thm.mni.tuthor.messages.Messages
import de.thm.mni.tuthor.sessionRequests.models.SessionRequest
import de.thm.mni.tuthor.user.basic.models.User
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.exposed.v1.core.SortOrder
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.neq
import org.jetbrains.exposed.v1.core.or
import org.jetbrains.exposed.v1.dao.load
import org.jetbrains.exposed.v1.jdbc.SizedIterable
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.jetbrains.exposed.v1.jdbc.update
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

class ChatRepo{
    fun getById(id : Int) = Chat.findById(id)
    fun getAll() = Chat.all()
    fun create(user1 : Int, user2 : Int) =transaction {
        Chat.find { (Chats.user1 eq user1) and (Chats.user2 eq user2) or ((Chats.user1 eq user2) and (Chats.user2 eq user1)) }.firstOrNull()?:
        Chat.new {
            this.user1 = User[user1]
            this.user2 = User[user2]
        }
    }
    fun getByIds(user1 : Int, user2 : Int) = Chat.find{((Chats.user2 eq user1).and( Chats.user1 eq user2))
        .or((Chats.user2 eq user2).and(Chats.user1 eq user1))  }.firstOrNull()

    fun delete(id : Int) {
        val chat =  Chat.findById(id) ?: throw IdNotFoundException(id, "Chat")
        chat.delete()
    }
    @OptIn(ExperimentalTime::class)
    fun createMessage(chatId : Int, messageContent : String, sender : Int,  sessionRequestId: Int? = null) : Message {
        return Message.new{
            this.sender = User[sender]
            this.chat = Chat[chatId]
            this.content = messageContent
            this.timeStamp = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()) //TODO handle time zones?
            this.isRead = false
            this.request = if(sessionRequestId != null) SessionRequest.findById(sessionRequestId) else null
        }
    }
    fun getMessages(chatId : Int): SizedIterable<Message> {
        return Message.find{ Messages.chatId eq chatId }.orderBy(Messages.chatId to SortOrder.ASC)
    }
    fun getLastMessage(chatId :Int) : Message? {
        println(Message.find{ Messages.chatId eq chatId }.orderBy(Messages.chatId to SortOrder.ASC).firstOrNull()?.content)
        return Message.find{ Messages.chatId eq chatId }.orderBy(Messages.id to SortOrder.ASC).toList().firstOrNull()
    }
    fun getUserChats(userId : Int): List<Chat> {
        val chats = Chat.find{(Chats.user1 eq userId) or (Chats.user2 eq userId)}
            .map{it.load(Chat::messages, Chat::user1, Chat::user2)}
            .toList()
            .sortedByDescending { getLastMessage(it.id.value)?.timeStamp}
        return chats
    }
    fun markChatAsRead(chatId : Int, userId : Int) = transaction {
        Messages.update({
            (Messages.chatId eq chatId) and
                    (Messages.senderId neq userId) and
                    (Messages.isRead eq false)
        }) {
            it[isRead] = true
        }
    }
}

