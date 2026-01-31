package de.thm.mni.tuthor.api

import android.util.Log
import de.thm.mni.tuthor.baseUrl
import de.thm.mni.tuthor.client
import de.thm.mni.tuthor.types.FieldOfStudy
import io.ktor.client.call.body
import io.ktor.client.request.get

/**
 * Ktor-based implementation of the [FieldOfStudyApi].
 *
 * This class retrieves field of study data from the backend using HTTP GET requests
 * and maps the responses to [FieldOfStudy] objects.
 */
class KtorFieldOfStudyApi : FieldOfStudyApi {

    private val path = "$baseUrl/fields-of-study"

    override suspend fun getAllFieldsOfStudy(): List<FieldOfStudy> {
        return try {
            val response = client.get(path) {}

            response.body()
        } catch (e: Exception) {
            Log.e("FieldOfStudyApi", "Failed to load fields of study", e)
            emptyList()
        }
    }
}
