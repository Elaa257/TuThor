package de.thm.mni.tuthor

import de.thm.mni.tuthor.auth.AuthEventBus
import de.thm.mni.tuthor.auth.AuthManager
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.HttpResponseValidator
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.websocket.WebSockets
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json

/**
 * Global HTTP client configuration for API communication with automatic authentication and logout handling.
 *
 * Configured with JSON serialization, WebSocket support, automatic Bearer token injection from [AuthManager],
 * automatic connection check via [ConnectivityEventBus] and automatic logout trigger on 401 Unauthorized responses via [AuthEventBus].
 *
 * Singleton instance - reuse across the application for connection pooling.
 */
val client = HttpClient(CIO) {
    install(ContentNegotiation) { json() }

    install(WebSockets) {}

    defaultRequest {
        header("Accept", "application/json")

        AuthManager.token?.let { token ->
            header("Authorization", "Bearer $token")
        }
    }

    engine {
        requestTimeout = 5_000
    }

    HttpResponseValidator {
        validateResponse { response ->
            if (response.status == HttpStatusCode.Unauthorized) {
                AuthEventBus.triggerLogout()
            }
        }
    }
}

suspend fun isServerReachable(): Boolean {
    return try {
        client.get("$baseUrl/") {}
        true
    } catch (_: Exception) {
        false
    }
}


//Port-Forwarding
//adb reverse tcp:8080 tcp:8080
val baseUrl = "http://localhost:8080"

val socketBaseUrl = "ws://localhost:8080"