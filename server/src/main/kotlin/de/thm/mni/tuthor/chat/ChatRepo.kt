package de.thm.mni.tuthor.chat

import de.thm.mni.tuthor.chat.models.Chat
import de.thm.mni.tuthor.chat.models.ChatDomain
import de.thm.mni.tuthor.chat.models.ChatOverviewDomain
import de.thm.mni.tuthor.chat.models.Chats
import de.thm.mni.tuthor.chat.models.Message
import de.thm.mni.tuthor.chat.models.MessageDomain
import de.thm.mni.tuthor.chat.models.Messages
import de.thm.mni.tuthor.sessionRequests.models.SessionRequest
import de.thm.mni.tuthor.sessionRequests.toDomain
import de.thm.mni.tuthor.user.basic.models.User
import de.thm.mni.tuthor.user.basic.toDomain
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.exposed.v1.core.SortOrder
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.neq
import org.jetbrains.exposed.v1.core.or
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.jetbrains.exposed.v1.jdbc.update
import kotlin.time.Clock
import kotlin.time.ExperimentalTime


interface IChatRepo {
    fun getById(id: Int): ChatDomain?
    fun getOrCreate(user1: Int, user2: Int): ChatDomain
    fun delete(id: Int): Boolean

    fun createMessage(chatId : Int, messageContent : String, sender : Int,  sessionRequestId: Int? = null): MessageDomain
    fun getMessages(chatId: Int): List<MessageDomain>
    fun getLastMessage(chatId: Int): MessageDomain?

    fun getUserChats(userId: Int): List<ChatOverviewDomain>
    fun markChatAsRead(chatId: Int, userId: Int): Boolean
}

class ChatRepo : IChatRepo {

    override fun getById(id: Int): ChatDomain? = transaction {
        Chat.findById(id)?.toDomain()
    }

    override fun getOrCreate(user1: Int, user2: Int): ChatDomain = transaction {
        Chat.find {
            ((Chats.user1 eq user1) and (Chats.user2 eq user2)) or
                    ((Chats.user1 eq user2) and (Chats.user2 eq user1))
        }.firstOrNull()?.toDomain()
            ?: Chat.new {
                this.user1 = User[user1]
                this.user2 = User[user2]
            }.toDomain()
    }

    override fun delete(id : Int): Boolean {
        return transaction {
            val chat = Chat.findById(id) ?: return@transaction false
            chat.delete()
            return@transaction true
        }
    }


    @OptIn(ExperimentalTime::class)
    override fun createMessage(chatId : Int, messageContent : String, sender : Int,  sessionRequestId: Int?) : MessageDomain {
        return transaction{ Message.new{
            this.sender = User[sender]
            this.chat = Chat[chatId]
            this.content = messageContent
            this.timeStamp = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()) //TODO handle time zones?
            this.isRead = false
            this.request = if(sessionRequestId != null) SessionRequest.findById(sessionRequestId) else null
        }.toDomain()}
    }

    override fun getMessages(chatId: Int): List<MessageDomain> {
        return transaction {
            Chat.findById(chatId)?.messages?.orderBy(Messages.timestamp to SortOrder.ASC)?.map { it.toDomain() } ?: emptyList()
        }
    }

    override fun getLastMessage(chatId: Int): MessageDomain? = transaction {
        Message.find { Messages.chatId eq chatId }
            .orderBy(Messages.timestamp to SortOrder.DESC)
            .limit(1)
            .firstOrNull()
            ?.toDomain()
    }

    override fun getUserChats(userId: Int): List<ChatOverviewDomain> = transaction {
        Chat.find {
            (Chats.user1 eq userId) or (Chats.user2 eq userId)
        }.map { chat ->
            chat.toOverviewDomain()
        }.sortedByDescending{it.lastMessage?.timestamp}
    }
    override fun markChatAsRead(chatId : Int, userId : Int): Boolean =
        transaction {
            var wasRead = false
            Messages.update({
                (Messages.chatId eq chatId) and
                        (Messages.senderId neq userId) and
                        (Messages.isRead eq false)
            }) {
                it[isRead] = true
                wasRead = true
            }
            return@transaction wasRead
        }
}


fun Chat.toOverviewDomain(): ChatOverviewDomain {
    return ChatOverviewDomain(
        id = id.value,
        user1 = user1.id.value,
        user2 = user2.id.value,
        lastMessage = messages.orderBy(Messages.timestamp to SortOrder.DESC).firstOrNull()?.toDomain(),
    )
}
fun Chat.toDomain(): ChatDomain = ChatDomain(
    id = id.value,
    user1 = user1.toDomain(),
    user2 = user2.toDomain(),
    messages = messages.map{ it->it.toDomain()}.sortedBy{it.timestamp}
)


fun Message.toDomain(): MessageDomain {
    return MessageDomain(
        id = id.value,
        sender = sender.id.value,
        chat = chat.id.value,
        content = content,
        timestamp = timeStamp ,
        isRead = isRead,
        request = request?.toDomain()
    )
}
