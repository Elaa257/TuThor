package de.thm.mni.tuthor.api

import android.util.Log
import de.thm.mni.tuthor.client
import de.thm.mni.tuthor.socketBaseUrl
import de.thm.mni.tuthor.types.ChatViewResponseDTO
import io.ktor.client.plugins.websocket.webSocketSession
import io.ktor.client.request.url
import io.ktor.websocket.Frame
import io.ktor.websocket.WebSocketSession
import io.ktor.websocket.close
import io.ktor.websocket.readText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json

class ChatOverviewSocketManager {

    private var session: WebSocketSession? = null

    suspend fun connect(scope: CoroutineScope, onUpdate: (ChatViewResponseDTO) -> Unit) {
        Log.d("sockets", "overview connected")
        session = client.webSocketSession {
            url("${socketBaseUrl}/chat/overview/ws")
        }
        listen(scope, onUpdate)
    }

    private fun listen(scope: CoroutineScope, onUpdate: (ChatViewResponseDTO) -> Unit) {
        Log.d("sockets", "overview listen")
        val ws = session ?: return

        scope.launch(Dispatchers.IO) {
            try {
                for (frame in ws.incoming) {
                    if (!isActive) break
                    if (frame is Frame.Text) {
                        val json = frame.readText()
                        val update = Json.Default.decodeFromString<ChatViewResponseDTO>(json)
                        onUpdate(update)
                    }
                }
            } catch (e: Exception) {
                Log.e("sockets", "Overview WebSocket listen error", e)
            }
        }
    }

    suspend fun disconnect() {
        session?.close()
        session = null
    }
}