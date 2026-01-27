package de.thm.mni.tuthor.api

interface ImageUploadApi {
    suspend fun uploadProfilePicture(uriString: String)
}