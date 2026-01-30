package de.thm.mni.tuthor.api

import android.util.Log
import de.thm.mni.tuthor.auth.AuthEventBus
import de.thm.mni.tuthor.client
import de.thm.mni.tuthor.socketBaseUrl
import de.thm.mni.tuthor.dto.Message
import io.ktor.client.call.NoTransformationFoundException
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.websocket.webSocketSession
import io.ktor.client.request.url
import io.ktor.http.HttpStatusCode
import io.ktor.websocket.Frame
import io.ktor.websocket.WebSocketSession
import io.ktor.websocket.close
import io.ktor.websocket.readText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json

/**
 * Manages a WebSocket connection for a single chat conversation.
 *
 * This class connects to a chat-specific WebSocket endpoint, sends outgoing
 * text messages, listens for incoming messages, deserializes them into
 * [Message] objects, and forwards them via a callback. It also handles
 * proper connection cleanup.
 */
class ChatSocketManager() {

    private var session: WebSocketSession? = null

    suspend fun connect(chatId: Int) {
        try {
            session = client.webSocketSession {
                url("${socketBaseUrl}/chat/$chatId/ws")
            }
        } catch (e: NoTransformationFoundException) {
            Log.e("ws", "WebSocket 401 - Token invalid", e)
            AuthEventBus.triggerLogout()
        } catch (e: ClientRequestException) {
            if (e.response.status == HttpStatusCode.Unauthorized) {
                Log.e("ws", "WebSocket 401 Unauthorized", e)
                AuthEventBus.triggerLogout()
            } else {
                Log.e("ws", "WebSocket connect failed", e)
            }
        } catch (e: Exception) {
            Log.e("ws", "Unexpected WebSocket error", e)
        }
    }


    suspend fun sendMessage(text: String) {
        session?.send(Frame.Text(text))
    }

    fun listen(scope: CoroutineScope, onMessage: (Message) -> Unit) {
        val ws = session ?: return

        scope.launch(Dispatchers.IO) {
            try {
                for (frame in ws.incoming) {
                    if (!isActive) break
                    if (frame is Frame.Text) {
                        val messageJson = frame.readText()
                        val message = Json.Default.decodeFromString<Message>(messageJson)
                        onMessage(message)
                    }
                }
            } catch (e: Exception) {
                Log.e("sockets", "WebSocket listen error", e)
            }
        }
    }

    suspend fun disconnect() {
        session?.close()
        session = null
    }
}