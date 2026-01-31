package de.thm.mni.tuthor.api

import android.util.Log
import de.thm.mni.tuthor.auth.AuthEventBus
import de.thm.mni.tuthor.client
import de.thm.mni.tuthor.socketBaseUrl
import de.thm.mni.tuthor.dto.ChatViewResponseDTO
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
 * Manages a WebSocket connection for receiving chat overview updates.
 *
 * This class connects to the `/chat/overview/ws` endpoint, listens for incoming
 * WebSocket messages, deserializes them into [ChatViewResponseDTO], and forwards
 * updates via a callback. It also handles proper connection cleanup.
 */
class ChatOverviewSocketManager {

    private var session: WebSocketSession? = null

    suspend fun connect(scope: CoroutineScope, onUpdate: (ChatViewResponseDTO) -> Unit) {
        try {
            session = client.webSocketSession {
                url("${socketBaseUrl}/chat/overview/ws")
            }
            listen(scope, onUpdate)
        } catch (e: NoTransformationFoundException) {
            Log.e("ws-overview", "401 Unauthorized", e)
            AuthEventBus.triggerLogout()
        } catch (e: ClientRequestException) {
            if (e.response.status == HttpStatusCode.Unauthorized) {
                Log.e("ws-overview", "401 Unauthorized", e)
                AuthEventBus.triggerLogout()
            }
        } catch (e: Exception) {
            Log.e("ws-overview", "Connect failed", e)
        }
    }


    private fun listen(scope: CoroutineScope, onUpdate: (ChatViewResponseDTO) -> Unit) {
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