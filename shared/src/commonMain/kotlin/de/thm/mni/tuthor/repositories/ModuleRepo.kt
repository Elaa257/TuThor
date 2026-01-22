package de.thm.mni.tuthor.repositories

import de.thm.mni.tuthor.api.ModuleApi
import de.thm.mni.tuthor.types.Module

class ModuleRepo (private val api: ModuleApi) {
    suspend fun getAllModules(): List<Module> {
        return api.getModules()
    }

    suspend fun getModulesById(ids: List<Int>): List<Module> {
        return api.getModulesById(ids)
    }
}