package de.thm.mni.tuthor.api

import android.util.Log
import de.thm.mni.tuthor.baseUrl
import de.thm.mni.tuthor.client
import de.thm.mni.tuthor.types.ChatFullViewResponseDTO
import de.thm.mni.tuthor.types.ChatUiModel
import de.thm.mni.tuthor.types.ChatViewResponseDTO
import de.thm.mni.tuthor.types.Message
import de.thm.mni.tuthor.types.MessageCreateDTO
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

class KtorChatApi : ChatApi{

    private val path = "$baseUrl/chat"

    override suspend fun getMessages(chatId: Int): List<Message> {
        return try {
            val response = client.get("$path/$chatId/messages") {}
            Log.d("ChatApi", "GET /chat/$chatId/messages → ${response.status}")
            response.body()
        } catch (e: Exception) {
            Log.e("ChatApi", "Failed to load messages for chat $chatId", e)
            emptyList()
        }
    }

    override suspend fun sendMessage(chatId: Int, content: String): Message? {
        return try {
            val response = client.post("$path/$chatId/message") {
                contentType(ContentType.Application.Json)
                setBody(MessageCreateDTO(content))
            }
            Log.d("ChatApi", "POST /chat/$chatId/message → ${response.status}")
            response.body()
        } catch (e: Exception) {
            Log.e("ChatApi", "Failed to send message to chat $chatId", e)
            null
        }
    }

    override suspend fun createChat(user1Id: Int, user2Id: Int): ChatUiModel? {
        return try {
            val response = client.post(path) {
                contentType(ContentType.Application.Json)
                setBody(mapOf("user1" to user1Id, "user2" to user2Id))
            }
            Log.d("ChatApi", "POST /chat → ${response.status}")
            response.body()
        } catch (e: Exception) {
            Log.e("ChatApi", "Failed to create chat", e)
            null
        }
    }

    override suspend fun getChat(chatId: Int): ChatFullViewResponseDTO? {
        return try {
            val response = client.get("$path/$chatId")

            Log.d("ChatApi", "GET /chat/$chatId → ${response.status}")
            response.body()
        } catch (e: Exception) {
            Log.e("ChatApi", "Failed to load chat", e)
            null
        }
    }

    override suspend fun getUserChats(): List<ChatViewResponseDTO> {
        return try {
            val response = client.get(path)

            Log.d("ChatApi", "GET /chat → ${response}")
            response.body()
        } catch (e: Exception) {
            Log.e("ChatApi", "Failed to load user chats", e)
            emptyList()
        }
    }
}
