package de.thm.mni.tuthor.api

import de.thm.mni.tuthor.types.Module

interface ModuleApi {
    suspend fun getModules(): List<Module>
    suspend fun getModuleById(id: Int): Module

    suspend fun getModulesById(ids: List<Int>): List<Module>
}