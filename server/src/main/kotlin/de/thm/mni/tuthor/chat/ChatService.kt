package de.thm.mni.tuthor.chat

import de.thm.mni.tuthor.auth.AuthenticatedUser
import de.thm.mni.tuthor.auth.Role
import de.thm.mni.tuthor.helpers.IdNotFoundException
import de.thm.mni.tuthor.helpers.NotAuthorizedException
import org.jetbrains.exposed.v1.dao.load
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

class ChatService {
    val repository = ChatRepo()
    fun createChat(chat : ChatCreateDTO) : ChatResponseDTO {
       return transaction{ repository.create(chat.user1, chat.user2).toResponseDTO()}
    }
    fun getChat(id : Int) : ChatResponseDTO {
        return transaction{ val chat = repository.getById(id) ?: throw IdNotFoundException(id, "Chat")
            return@transaction chat.toResponseDTO()

        }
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
        return@transaction repository.createMessage(messageContent = message, sender = user.id, chatId = chatId).toResponseDTO()
    }
    fun getChatMessages(user : AuthenticatedUser, chatId : Int) = transaction{
        val chat = repository.getById(chatId)?.load(Chat::messages, Chat::user1, Chat::user2) ?: throw IdNotFoundException(chatId, "Chat")
        if(user.id != chat.user1.id.value && user.id != chat.user2.id.value && user.role != Role.ADMIN) throw NotAuthorizedException("User does not have permission to view this chat")
        return@transaction chat.messages.map{it.toResponseDTO()}
    }
    fun getUserChats(user: AuthenticatedUser) =transaction{
            return@transaction repository.getUserChats(user.id).map{
                it ->
                val otherUser = if(user.id == it.user1.id.value) it.user1.toChatViewDTO()
                    else{it.user2.toChatViewDTO()}

                ChatViewResponseDTO(
                    otherUser = otherUser,
                    chatId = it.id.value,
                    lastMessage = it.messages.maxByOrNull { it.timeStamp }?.toResponseDTO()
                )
            }
        }

}