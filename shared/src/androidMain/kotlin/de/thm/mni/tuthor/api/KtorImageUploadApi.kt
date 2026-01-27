package de.thm.mni.tuthor.api

import android.content.Context
import android.net.Uri
import android.util.Log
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

class KtorImageUploadApi(private val context: Context): ImageUploadApi {
    override suspend fun uploadProfilePicture(uriString: String) {
        Log.d("upload", "upload")
        //require(imageFile.exists()) { "File does not exist" }

        val uri = Uri.parse(uriString)
        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            ?: throw IllegalStateException("Cannot read image from URI $uri")

        //Log.d("upload", "file exists=${imageFile.exists()} size=${imageFile.length()}")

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
        Log.d("upload", "response $response")

        if (!response.status.isSuccess()) {
            Log.d("upload", "$response")
            throw IllegalStateException(
                "Upload failed with ${response.status}"
            )
        }
    }
}
