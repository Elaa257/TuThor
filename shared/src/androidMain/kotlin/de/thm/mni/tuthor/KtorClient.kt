package de.thm.mni.tuthor

import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.HttpResponseValidator
import io.ktor.http.HttpStatusCode
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json


val client = HttpClient(CIO) {
    install(ContentNegotiation) { json() }

    install(Auth) {
        bearer {
            loadTokens {
                AuthManager.token?.let {
                    BearerTokens(
                        accessToken = it,
                        refreshToken = ""
                    )
                }
            }
        }
    }

    HttpResponseValidator {
        validateResponse { response ->
            if (response.status == HttpStatusCode.Unauthorized) {
                AuthEventBus.triggerLogout()
            }
        }
    }
}

//Port-Forwarding
//adb reverse tcp:8080 tcp:8080
val baseUrl = "http://localhost:8080"

val baseUrlEmulator = "http://10.0.2.2:8080"