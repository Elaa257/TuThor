package de.thm.mni.tuthor.testData

import de.thm.mni.tuthor.api.ModuleApi
import de.thm.mni.tuthor.types.Module

/*
class FakeModuleApi : ModuleApi {
    private val allModules = listOf(
        Module(id = 1, name = "Mathematik I"),
        Module(id = 2, name = "Datenbanken"),
        Module(id = 3, name = "Programmieren"),
        Module(id = 4, name = "Software Engineering")
    )

    override suspend fun getModules(): List<Module> {
        return allModules
    }

    override suspend fun getModuleById(id: Int): Module {
        return allModules.find { it.id == id }
            ?: error("Module with id=$id not found")
    }

    override suspend fun getModulesById(ids: List<Int>): List<Module> {
        val modules = allModules.filter { it.id in ids }
        if (modules.size != ids.size) {
            val missingIds = ids - modules.map { it.id }
            error("Modules with ids $missingIds not found")
        }
        return modules
    }
}*/