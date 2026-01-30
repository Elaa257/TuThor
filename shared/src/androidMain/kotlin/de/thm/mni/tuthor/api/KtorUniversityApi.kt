package de.thm.mni.tuthor.api

import android.util.Log
import de.thm.mni.tuthor.baseUrl
import de.thm.mni.tuthor.client
import de.thm.mni.tuthor.types.University
import io.ktor.client.call.body
import io.ktor.client.request.get

/**
 * Ktor-based implementation of the [UniversityApi].
 *
 * This class retrieves university data from the backend using HTTP GET requests
 * and maps the responses to [UniversityApi] objects.
 */
class KtorUniversityApi : UniversityApi {

    private val path = "$baseUrl/universities"

    override suspend fun getUniversities(): List<University> {
        return try {
            val response = client.get(path) {}

            response.body()
        } catch (e: Exception) {
            Log.e("UniversityApi", "Failed to load universities", e)
            emptyList()
        }
    }
}
