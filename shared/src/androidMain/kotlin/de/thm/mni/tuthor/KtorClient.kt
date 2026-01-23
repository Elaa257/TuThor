package de.thm.mni.tuthor

import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.DefaultRequest
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.header
import io.ktor.http.HttpHeaders
import io.ktor.serialization.kotlinx.json.*

val client = HttpClient(CIO) {
    install(ContentNegotiation) { json() }

    install(DefaultRequest) {
        AuthManager.token?.let { token ->
            header(HttpHeaders.Authorization, "Bearer $token")
        }
    }
}

//Port-Forwarding
//adb reverse tcp:8080 tcp:8080
val baseUrl = "http://localhost:8080"

val baseUrlEmulator = "http://10.0.2.2:8080"