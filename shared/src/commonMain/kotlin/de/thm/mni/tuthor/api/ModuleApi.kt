package de.thm.mni.tuthor.api

import de.thm.mni.tuthor.types.Module

/**
 * Base interface for module api
 */
interface ModuleApi {
    suspend fun getModules(): List<Module>
}