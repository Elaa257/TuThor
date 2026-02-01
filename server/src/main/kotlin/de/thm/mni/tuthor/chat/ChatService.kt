package de.thm.mni.tuthor.chat

import de.thm.mni.tuthor.auth.AuthenticatedUser
import de.thm.mni.tuthor.auth.Role
import de.thm.mni.tuthor.chat.models.*
import de.thm.mni.tuthor.helpers.IdNotFoundException
import de.thm.mni.tuthor.helpers.NotAllowedException
import de.thm.mni.tuthor.helpers.NotAuthorizedException
import de.thm.mni.tuthor.sessionRequests.toDTO
import de.thm.mni.tuthor.user.basic.IUserRepo
import de.thm.mni.tuthor.user.basic.UserRepo
import de.thm.mni.tuthor.user.basic.models.UserDomain
import io.ktor.server.websocket.*
import io.ktor.websocket.*
import kotlinx.serialization.json.Json
import java.util.*
import java.util.concurrent.ConcurrentHashMap

class ChatService(
    private val repository: IChatRepo = ChatRepo(),
    private val userRepository: IUserRepo = UserRepo()
) {


    fun createChat(dto: ChatCreateDTO, user: AuthenticatedUser): ChatResponseDTO {
        if (
            user.role != Role.ADMIN &&
            dto.user1 != user.id &&
            dto.user2 != user.id
        ) {
            throw NotAuthorizedException()
        }
        if (dto.user1 == dto.user2) {
            throw NotAllowedException("Chats cannot have the same user twice")
        }

        return repository
            .getOrCreate(dto.user1, dto.user2)
            .toResponseDTO()
    }

    fun getChat(chatId: Int, user: AuthenticatedUser): ChatFullViewResponseDTO {
        val chat = requireChat(chatId)
        requireMemberOrAdmin(user, chat)

        val otherUserId =
            if (chat.user1.id == user.id) chat.user2 else chat.user1

        repository.markChatAsRead(chatId, user.id)

        return ChatFullViewResponseDTO(
            otherUser = otherUserId.toChatViewDTO(),
            chat = chat.toResponseDTO()
        )
    }

    fun deleteChat(chatId: Int, user: AuthenticatedUser) {
        val chat = requireChat(chatId)
        requireMemberOrAdmin(user, chat)

        repository.delete(chatId)
    }

    fun addMessage(
        message: String,
        user: AuthenticatedUser,
        chatId: Int,
        sessionRequestId: Int? = null
    ): MessageResponseDTO {
        val chat = repository.getById(chatId) ?: throw IdNotFoundException(chatId, "Chat")
        requireMemberOrAdmin(user, chat)
        return repository.createMessage(
            chatId = chat.id,
            messageContent = message,
            sender = user.id,
            sessionRequestId = sessionRequestId
        ).toResponseDTO()
    }

    fun getChatMessages(
        user: AuthenticatedUser,
        chatId: Int
    ): List<MessageResponseDTO> {
        val chat = requireChat(chatId)
        requireMemberOrAdmin(user, chat)
        repository.markChatAsRead(chatId, user.id)

        return repository
            .getMessages(chatId)
            .map { it.toResponseDTO() }
    }

    fun getUserChats(user: AuthenticatedUser): List<ChatViewResponseDTO> {
        return repository
            .getUserChats(user.id)
            .map { overview ->
                val otherUserId =
                    if (overview.user1 == user.id) overview.user2 else overview.user1
                val otherUser = userRepository.getById(otherUserId)
                ChatViewResponseDTO(
                    otherUser = otherUser!!.toChatViewDTO(),
                    chatId = overview.id,
                    lastMessage = overview.lastMessage?.toResponseDTO()
                )
            }
    }

    fun markChatAsRead(chatId: Int, userId: Int): Boolean {
        return repository.markChatAsRead(chatId, userId)
    }

    fun userIsInChat(chatId: Int, userId: Int): Boolean {
        val chat = repository.getById(chatId) ?: return false
        return chat.user1.id == userId || chat.user2.id == userId
    }

    /* =========================
       WebSocket handling
       ========================= */

    private val sessions =
        ConcurrentHashMap<Int, MutableSet<DefaultWebSocketServerSession>>()

    private val overviewSessions =
        Collections.synchronizedSet(mutableSetOf<DefaultWebSocketServerSession>())

    fun addSessionToOverview(session: DefaultWebSocketServerSession) {
        overviewSessions.add(session)
    }

    fun removeSessionFromOverview(session: DefaultWebSocketServerSession) {
        overviewSessions.remove(session)
    }

    fun join(chatId: Int, session: DefaultWebSocketServerSession) {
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

    suspend fun broadcastChatOverviewUpdate(
        user: AuthenticatedUser,
        chatId: Int,
        message: MessageResponseDTO
    ) {
        overviewSessions.forEach { session ->
            if (!userIsInChat(chatId, user.id)) return@forEach

            val chat = getChat(chatId, user)

            val otherUser = if (user.id == chat.chat.user1.id) chat.chat.user1
            else {
                chat.chat.user2
            }

            val overviewUpdate = ChatViewResponseDTO(
                otherUser = otherUser,
                chatId = chatId,
                lastMessage = message
            )

            val json = Json.encodeToString(overviewUpdate)
            session.send(Frame.Text(json))
        }
    }

    suspend fun broadcastChatAsRead(chatId: Int, user: AuthenticatedUser) {
        overviewSessions.forEach {
            if (!userIsInChat(chatId, user.id)) return@forEach

            val chat = getChat(chatId, user)

            val readUpdate = ChatViewResponseDTO(
                chatId = chatId,
                lastMessage = chat.chat.messages.last(),
                otherUser = chat.otherUser
            )

            val json = Json.encodeToString(readUpdate)
            it.send(Frame.Text(json))
        }
    }

    /* =========================
       Helpers
       ========================= */

    private fun requireChat(chatId: Int): ChatDomain {
        return repository.getById(chatId)
            ?: throw IdNotFoundException(chatId, "Chat")
    }

    fun requireMemberOrAdmin(user: AuthenticatedUser, chat: ChatDomain) {
        if (
            user.role != Role.ADMIN &&
            user.id != chat.user1.id &&
            user.id != chat.user2.id
        ) {
            throw NotAuthorizedException(
                "User does not have permission to view this chat"
            )
        }
    }
}

fun ChatDomain.toResponseDTO(): ChatResponseDTO =
    ChatResponseDTO(
        user1 = user1.toChatViewDTO(),
        user2 = user2.toChatViewDTO(),
        messages = messages.map { it.toResponseDTO() },
        chatId = id
    )

fun MessageDomain.toResponseDTO(): MessageResponseDTO =
    MessageResponseDTO(
        id = id,
        sender = sender,
        chatId = chat,
        content = content,
        timeStamp = timestamp.toString(),
        isRead = isRead,
        request = request?.toDTO()
    )

fun UserDomain.toChatViewDTO(): UserChatViewDTO {
    return UserChatViewDTO(
        name = name,
        id = id,
        profilePicture = profilePicturePath
    )
}
