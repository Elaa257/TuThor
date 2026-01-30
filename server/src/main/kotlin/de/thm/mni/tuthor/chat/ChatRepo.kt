package de.thm.mni.tuthor.chat

import de.thm.mni.tuthor.chat.models.*
import de.thm.mni.tuthor.user.basic.models.User
import de.thm.mni.tuthor.user.basic.toDomain
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.exposed.v1.core.*
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.jetbrains.exposed.v1.jdbc.update
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

interface IChatRepo {
    fun getById(id: Int): ChatDomain?
    fun getOrCreate(user1: Int, user2: Int): ChatDomain
    fun delete(id: Int): Boolean

    fun createMessage(chatId: Int, senderId: Int, content: String): MessageDomain
    fun getMessages(chatId: Int): List<MessageDomain>
    fun getLastMessage(chatId: Int): MessageDomain?

    fun getUserChats(userId: Int): List<ChatOverviewDomain>
    fun markChatAsRead(chatId: Int, userId: Int)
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

    override fun delete(id: Int): Boolean = transaction {
        Chat.findById(id)?.let {
            it.delete()
            true
        } ?: false
    }

    @OptIn(ExperimentalTime::class)
    override fun createMessage(
        chatId: Int,
        senderId: Int,
        content: String
    ): MessageDomain = transaction {

        Message.new {
            sender = User[senderId]
            chat = Chat[chatId]
            this.content = content
            timeStamp =
                Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
        }.toDomain()
    }

    override fun getMessages(chatId: Int): List<MessageDomain> = transaction {
        Message.find { Messages.chatId eq chatId }
            .orderBy(Messages.id to SortOrder.ASC)
            .map { it.toDomain() }
    }

    override fun getLastMessage(chatId: Int): MessageDomain? = transaction {
        Message.find { Messages.chatId eq chatId }
            .orderBy(Messages.id to SortOrder.DESC)
            .limit(1)
            .firstOrNull()
            ?.toDomain()
    }

    override fun getUserChats(userId: Int): List<ChatOverviewDomain> = transaction {
        Chat.find {
            (Chats.user1 eq userId) or (Chats.user2 eq userId)
        }.map { chat ->
            chat.toOverviewDomain()
        }
    }

    override fun markChatAsRead(chatId: Int, userId: Int) {
        transaction {
            Messages.update({
                (Messages.chatId eq chatId) and
                        (Messages.senderId neq userId) and
                        (Messages.isRead eq false)
            }) {
                it[isRead] = true
            }
        }
    }
}

/* =========================
   Mapping (top-level, public)
   ========================= */

fun Chat.toOverviewDomain(): ChatOverviewDomain {
    return ChatOverviewDomain(
        id = id.value,
        user1 = user1.id.value,
        user2 = user2.id.value,
        lastMessage = messages.orderBy(Messages.id to SortOrder.DESC).firstOrNull()?.toDomain(),
    )
}
fun Chat.toDomain(): ChatDomain = ChatDomain(
    id = id.value,
    user1 = user1.toDomain(),
    user2 = user2.toDomain(),
    messages = messages.map{it->it.toDomain()}
)


fun Message.toDomain(): MessageDomain {
    return MessageDomain(
        id = id.value,
        sender = sender.id.value,
        chat = chat.id.value,
        content = content,
        timestamp = timeStamp ,
        isRequest = isRequest,
        isRead = isRead
    )
}
