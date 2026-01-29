package de.thm.mni.tuthor.repositories

import de.thm.mni.tuthor.api.ChatApi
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

    suspend fun createChat(user1Id: Int, user2Id: Int): Int? {
        return api.createChat(user1Id, user2Id)
    }

    suspend fun getChat(chatId: Int): ChatUiModel? {
        return api.getChat(chatId)
    }

    suspend fun getUserChats(): List<ChatViewResponseDTO> {
        return api.getUserChats()
    }

    suspend fun getOrCreateChat(otherUserId: Int): Int {
        TODO()
    }

    suspend fun sendBookingRequest(
        chatId: Int,
        date: String,
        start: String,
        end: String,
        price: String
    ) {
        val content = "Anfrage für $date von $start bis $end"
        val meta = mapOf("date" to date, "start" to start, "end" to end, "price" to price)

        TODO()
    }
}