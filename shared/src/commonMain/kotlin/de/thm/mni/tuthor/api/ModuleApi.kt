package de.thm.mni.tuthor.api

import de.thm.mni.tuthor.types.Module

/*TODO: replace?*/
interface ModuleApi {
    suspend fun getModules(): List<Module>
}