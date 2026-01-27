package de.thm.mni.tuthor.repositories

import de.thm.mni.tuthor.api.ImageUploadApi

class ImageUploadRepo (private val api: ImageUploadApi) {
    suspend fun uploadImage(url: String) {
        api.uploadProfilePicture(url)
    }
}