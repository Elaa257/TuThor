package de.thm.mni.tuthor.api

import android.util.Log
import de.thm.mni.tuthor.baseUrl
import de.thm.mni.tuthor.client
import de.thm.mni.tuthor.types.Module
import io.ktor.client.call.body
import io.ktor.client.request.get

/**
 * Ktor-based implementation of the [ModuleApi].
 *
 * This class retrieves module (course) data from the backend using HTTP GET requests
 * and maps the responses to [ModuleApi] objects.
 */
class KtorModuleApi : ModuleApi {

    private val path = "$baseUrl/courses"

    override suspend fun getModules(): List<Module> {
        return try {
            val response = client.get(path) {}

            response.body()
        } catch (e: Exception) {
            Log.e("CourseApi", "Failed to load courses", e)
            emptyList()
        }
    }
}
