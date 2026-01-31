package de.thm.mni.tuthor.repositories

import de.thm.mni.tuthor.api.ModuleApi
import de.thm.mni.tuthor.types.Module

/**
 * Repository implementation for module-related API operations.
 *
 * @property api The underlying [ModuleApi] service for HTTP communication
 */
class ModuleRepo (private val api: ModuleApi) {
    suspend fun getAllModules(): List<Module> {
        return api.getModules()
    }
}