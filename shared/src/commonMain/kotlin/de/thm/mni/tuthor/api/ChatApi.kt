package de.thm.mni.tuthor.api

import de.thm.mni.tuthor.dto.ChatFullViewResponseDTO
import de.thm.mni.tuthor.dto.ChatUiModel
import de.thm.mni.tuthor.dto.ChatViewResponseDTO
import de.thm.mni.tuthor.dto.Message

/**
 * Base interface for chat api
 */
interface ChatApi {
    suspend fun getMessages(chatId: Int): List<Message>

    suspend fun sendMessage(chatId: Int, content: String): Message?

    suspend fun createChat(user1Id: Int, user2Id: Int): ChatUiModel?

    suspend fun getChat(chatId: Int): ChatFullViewResponseDTO?

    suspend fun getUserChats(): List<ChatViewResponseDTO>
}