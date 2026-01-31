package de.thm.mni.tuthor.api

import android.content.Context
import android.net.Uri
import de.thm.mni.tuthor.baseUrl
import de.thm.mni.tuthor.client
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.isSuccess

/**
 * Ktor-based implementation of the [ImageUploadApi].
 *
 * This class uploads a user profile picture to the backend using a multipart
 * HTTP request. The image data is read from a local [Uri] and sent as form data.
 */
class KtorImageUploadApi(private val context: Context): ImageUploadApi {
    override suspend fun uploadProfilePicture(uriString: String) {

        val uri = Uri.parse(uriString)
        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            ?: throw IllegalStateException("Cannot read image from URI $uri")

        val fileName = "profile_image.jpg"

        val response = client.post("$baseUrl/profile-picture") {
            setBody(
                MultiPartFormDataContent(
                    formData {
                        append(
                            key = "file",
                            value = bytes,
                            headers = Headers.build {
                                append(
                                    HttpHeaders.ContentDisposition,
                                    "form-data; name=\"file\"; filename=\"${fileName}\""
                                )
                                append(
                                    HttpHeaders.ContentType,
                                    ContentType.Image.Any.toString()
                                )
                            }
                        )
                    }
                )
            )
        }

        if (!response.status.isSuccess()) {
            throw IllegalStateException(
                "Upload failed with ${response.status}"
            )
        }
    }
}
