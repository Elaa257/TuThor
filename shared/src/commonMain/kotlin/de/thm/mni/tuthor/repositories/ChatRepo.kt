package de.thm.mni.tuthor.repositories

import de.thm.mni.tuthor.api.ChatApi
import de.thm.mni.tuthor.types.ChatFullViewResponseDTO
import de.thm.mni.tuthor.types.ChatUiModel
import de.thm.mni.tuthor.types.ChatViewResponseDTO
import de.thm.mni.tuthor.types.Message

class ChatRepo(private val api: ChatApi) {

    suspend fun getMessages(chatId: Int): List<Message> {
        return api.getMessages(chatId)
    }

    suspend fun sendMessage(chatId: Int, content: String): Message? {
        return api.sendMessage(chatId, content)
    }

    suspend fun createChat(user1Id: Int, user2Id: Int): ChatUiModel? {
        return api.createChat(user1Id, user2Id)
    }

    suspend fun getChat(chatId: Int): ChatFullViewResponseDTO? {
        return api.getChat(chatId)
    }

    suspend fun getUserChats(): List<ChatViewResponseDTO> {
        return api.getUserChats()
    }
}