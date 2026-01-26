package de.thm.mni.tuthor.chat

import de.thm.mni.tuthor.auth.AuthenticatedUser
import de.thm.mni.tuthor.auth.Role
import de.thm.mni.tuthor.helpers.IdNotFoundException
import de.thm.mni.tuthor.helpers.NotAuthorizedException
import org.jetbrains.exposed.v1.dao.load
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

class ChatService {
    val repository = ChatRepo()
    fun createChat(chat : ChatCreateDTO, user : AuthenticatedUser) : ChatResponseDTO {
        if(chat.user1 != user.id && chat.user2 != user.id && user.role != Role.ADMIN) {
            throw NotAuthorizedException()
        }
       return transaction{ repository.create(chat.user1, chat.user2).toResponseDTO()}
    }
    fun getChat(id : Int, user : AuthenticatedUser) : ChatResponseDTO {
        return transaction{ val chat = repository.getById(id) ?: throw IdNotFoundException(id, "Chat")
            requireMemberOrAdmin(user, chat)
            return@transaction chat.toResponseDTO()

        }
    }
    fun deleteChat(chatId: Int, user : AuthenticatedUser) {
        transaction{
            val chat = repository.getById(chatId) ?: throw IdNotFoundException(chatId, "Chat")
            requireMemberOrAdmin(user, chat)
            chat.delete()

        }
    }
    fun addMessage(message :String, user : AuthenticatedUser, chatId : Int) = transaction{
        val chat = repository.getById(chatId)?.load(Chat::messages) ?: throw IdNotFoundException(chatId, "Chat")
       requireMemberOrAdmin(user, chat)
        return@transaction repository.createMessage(messageContent = message, sender = user.id, chatId = chatId).toResponseDTO()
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
    fun requireMemberOrAdmin(user : AuthenticatedUser, chat : Chat) {
        if(user.id != chat.user1.id.value && user.id != chat.user2.id.value && user.role != Role.ADMIN) throw NotAuthorizedException("User does not have permission to view this chat")
    }
}