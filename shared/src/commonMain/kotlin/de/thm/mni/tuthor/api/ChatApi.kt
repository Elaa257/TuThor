package de.thm.mni.tuthor.api

import de.thm.mni.tuthor.types.ChatFullViewResponseDTO
import de.thm.mni.tuthor.types.ChatUiModel
import de.thm.mni.tuthor.types.ChatViewResponseDTO
import de.thm.mni.tuthor.types.Message

interface ChatApi {
    suspend fun getMessages(chatId: Int): List<Message>

    suspend fun sendMessage(chatId: Int, content: String): Message?

    suspend fun createChat(user1Id: Int, user2Id: Int): ChatUiModel?

    suspend fun getChat(chatId: Int): ChatFullViewResponseDTO?

    suspend fun getUserChats(): List<ChatViewResponseDTO>
}