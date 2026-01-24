package de.thm.mni.tuthor.chat

import de.thm.mni.tuthor.auth.AuthenticatedUser
import de.thm.mni.tuthor.auth.Role
import de.thm.mni.tuthor.helpers.IdNotFoundException
import de.thm.mni.tuthor.helpers.NotAuthorizedException
import org.jetbrains.exposed.v1.dao.load
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

class ChatService {
    val repository = ChatRepo()
    fun createChat(chat : ChatCreateDTO) : Chat {
       return transaction{ repository.create(chat.user1, chat.user2)}
    }
    fun getChat(id : Int) : Chat {
        return transaction{ repository.getById(id)} ?: throw IdNotFoundException(id, "Chat")
    }
    fun deleteChat(chatId: Int, user : AuthenticatedUser) {
        transaction{
            val chat = repository.getById(chatId) ?: throw IdNotFoundException(chatId, "Chat")
            if (chat.user1.id.value == user.id || chat.user2.id.value == user.id || user.role == Role.ADMIN) {
                chat.delete()
            } else throw NotAuthorizedException("User ${user.id} is not authorized to delete this chat")
        }
    }
    fun addMessage(message :String, user : AuthenticatedUser, chatId : Int) = transaction{
        val chat = repository.getById(chatId)?.load(Chat::messages) ?: throw IdNotFoundException(chatId, "Chat")
        repository.createMessage(messageContent = message, sender = user.id, chatId = chatId)
    }
    fun getChatMessages(user : AuthenticatedUser, chatId : Int) = transaction{
        val chat = repository.getById(chatId)?.load(Chat::messages, Chat::user1, Chat::user2) ?: throw IdNotFoundException(chatId, "Chat")
        if(user.id != chat.user1.id.value && user.id != chat.user2.id.value && user.role != Role.ADMIN) throw NotAuthorizedException("User does not have permission to view this chat")
        return@transaction chat.messages.map{it.toResponseDTO()}
    }

}