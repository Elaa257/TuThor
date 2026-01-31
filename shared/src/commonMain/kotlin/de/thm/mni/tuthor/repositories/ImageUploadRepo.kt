package de.thm.mni.tuthor.repositories

import de.thm.mni.tuthor.api.ImageUploadApi

/**
 * Repository implementation for image-related API operations.
 *
 * @property api The underlying [ImageUploadApi] service for HTTP communication
 */
class ImageUploadRepo (private val api: ImageUploadApi) {
    suspend fun uploadImage(url: String) {
        api.uploadProfilePicture(url)
    }
}