package de.thm.mni.tuthor.api

/**
 * Base interface for image api
 */
interface ImageUploadApi {
    suspend fun uploadProfilePicture(uriString: String)
}