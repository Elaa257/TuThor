package de.thm.mni.tuthor.repositories

import de.thm.mni.tuthor.api.ModuleApi
import de.thm.mni.tuthor.types.Module

class ModuleRepo (private val api: ModuleApi) {
    /*TODO: use pager?*/
    suspend fun getAllModules(): List<Module> {
        return api.getModules()
    }
}