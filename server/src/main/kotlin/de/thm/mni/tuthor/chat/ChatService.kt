package de.thm.mni.tuthor.chat

import de.thm.mni.tuthor.auth.AuthenticatedUser
import de.thm.mni.tuthor.auth.Role
import de.thm.mni.tuthor.helpers.IdNotFoundException
import de.thm.mni.tuthor.helpers.NotAuthorizedException
import de.thm.mni.tuthor.messages.MessageResponseDTO
import io.ktor.server.websocket.DefaultWebSocketServerSession
import io.ktor.websocket.Frame
import kotlinx.serialization.json.Json
import org.jetbrains.exposed.v1.dao.load
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import java.util.Collections
import java.util.concurrent.ConcurrentHashMap

class ChatService {
    val repository = ChatRepo()
    fun createChat(chat : ChatCreateDTO, user : AuthenticatedUser) : ChatResponseDTO {
        if(chat.user1 != user.id && chat.user2 != user.id && user.role != Role.ADMIN) {
            throw NotAuthorizedException()
        }
       return transaction{ repository.create(chat.user1, chat.user2).toResponseDTO()}
    }
    fun getChat(id : Int, user : AuthenticatedUser) : ChatFullViewResponseDTO {
        return transaction{ val chat = repository.getById(id) ?: throw IdNotFoundException(id, "Chat")
            requireMemberOrAdmin(user, chat)
            val otherUser = (if (chat.user1.id.value != user.id) chat.user1 else chat.user2)
            return@transaction ChatFullViewResponseDTO(otherUser.toChatViewDTO(),chat.toResponseDTO())

        }
    }
    fun deleteChat(chatId: Int, user : AuthenticatedUser) {
        transaction{
            val chat = repository.getById(chatId) ?: throw IdNotFoundException(chatId, "Chat")
            requireMemberOrAdmin(user, chat)
            chat.delete()

        }
    }
    fun addMessage(message :String, user : AuthenticatedUser, chatId : Int, sessionRequestId: Int? = null) = transaction{
        val chat = repository.getById(chatId)?.load(Chat::messages) ?: throw IdNotFoundException(chatId, "Chat")
        requireMemberOrAdmin(user, chat)
        return@transaction repository.createMessage(messageContent = message, sender = user.id, chatId = chatId, sessionRequestId = sessionRequestId).toResponseDTO()
    }
    fun getChatMessages(user : AuthenticatedUser, chatId : Int) = transaction{
        val chat = repository.getById(chatId)?.load(Chat::messages, Chat::user1, Chat::user2) ?: throw IdNotFoundException(chatId, "Chat")
        requireMemberOrAdmin(user, chat)
        return@transaction chat.messages.map{it.toResponseDTO()}
    }
    fun getUserChats(user: AuthenticatedUser) =transaction{
            return@transaction repository.getUserChats(user.id).map{
                it ->
                val otherUser = if(user.id == it.user1.id.value) it.user2.toChatViewDTO()
                    else{it.user1.toChatViewDTO()}

                ChatViewResponseDTO(
                    otherUser = otherUser,
                    chatId = it.id.value,
                    lastMessage = it.messages.maxByOrNull { it.timeStamp }?.toResponseDTO()
                )
            }
        }

    private val sessions =
        ConcurrentHashMap<Int, MutableSet<DefaultWebSocketServerSession>>()

    private val overviewSessions = Collections.synchronizedSet<DefaultWebSocketServerSession>(mutableSetOf())

    fun addSessionToOverview(session: DefaultWebSocketServerSession) {
        overviewSessions.add(session)
    }

    fun removeSessionFromOverview(session: DefaultWebSocketServerSession) {
        overviewSessions.remove(session)
    }

    fun join(
        chatId: Int,
        userId: Int,
        session: DefaultWebSocketServerSession
    ) {
        sessions.getOrPut(chatId) { mutableSetOf() }.add(session)
    }

    fun leave(chatId: Int, session: DefaultWebSocketServerSession) {
        sessions[chatId]?.remove(session)
    }

    suspend fun broadcast(chatId: Int, message: MessageResponseDTO) {
        val json = Json.encodeToString(message)
        sessions[chatId]?.forEach {
            it.send(Frame.Text(json))
        }
    }

    suspend fun broadcastChatOverviewUpdate(user: AuthenticatedUser, chatId: Int, message: MessageResponseDTO) {
        overviewSessions.forEach { session ->
            if (!userIsInChat(chatId, user.id)) return@forEach

            val chat = getChat(chatId, user)

            val otherUser = if(user.id == chat.chat.user1.id) chat.chat.user1
            else{chat.chat.user2}

            val overviewUpdate = ChatViewResponseDTO(
                otherUser = otherUser,
                chatId = chatId,
                lastMessage = message
            )

            val json = Json.encodeToString(overviewUpdate)
            session.send(Frame.Text(json))
        }
    }

    fun markChatAsRead(chatId: Int, userId : Int) = transaction{
        repository.markChatAsRead(chatId, userId)
    }


    fun userIsInChat(chatId: Int, userId: Int): Boolean = transaction {
        val chat = repository.getById(chatId) ?: return@transaction false
        chat.user1.id.value == userId || chat.user2.id.value == userId
    }



    fun requireMemberOrAdmin(user : AuthenticatedUser, chat : Chat) {
        if(user.id != chat.user1.id.value && user.id != chat.user2.id.value && user.role != Role.ADMIN) throw NotAuthorizedException("User does not have permission to view this chat")
    }
}