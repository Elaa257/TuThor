package de.thm.mni.tuthor.templates

import org.jetbrains.exposed.v1.dao.IntEntity

abstract class Service<E : IntEntity, D>(
    protected val repository: Repository<E>,
    protected val toDTO: (E) -> D
){
    fun getById(id: Int): D? {
        val row = repository.getById(id) ?: return null
        return toDTO(row)
    }
}