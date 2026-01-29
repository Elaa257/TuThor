package de.thm.mni.tuthor.university

import de.thm.mni.tuthor.helpers.IdNotFoundException
import de.thm.mni.tuthor.university.models.*
import org.jetbrains.exposed.v1.core.SortOrder
import org.jetbrains.exposed.v1.core.like
import org.jetbrains.exposed.v1.core.lowerCase
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

interface IUniversityRepo {
    fun create(dto: UniversityCreateDTO): UniversityDomain
    fun getById(id: Int): UniversityDomain?
    fun getAll(): List<UniversityDomain>
    fun findByName(name: String): List<UniversityDomain>
    fun update(dto: UniversityUpdateDTO): UniversityDomain
    fun delete(id: Int): Boolean
}

class UniversityRepo : IUniversityRepo {

    override fun create(dto: UniversityCreateDTO): UniversityDomain = transaction {
        University.new {
            name = dto.name
        }.toDomain()
    }

    override fun getById(id: Int): UniversityDomain? = transaction {
        University.findById(id)?.toDomain()
    }

    override fun getAll(): List<UniversityDomain> = transaction {
        University.all()
            .orderBy(Universities.id to SortOrder.ASC)
            .map { it.toDomain() }
    }

    override fun findByName(name: String): List<UniversityDomain> = transaction {
        University.find {
            Universities.name.lowerCase() like "%${name.lowercase()}%"
        }
            .orderBy(Universities.id to SortOrder.ASC)
            .map { it.toDomain() }
    }

    override fun update(dto: UniversityUpdateDTO): UniversityDomain = transaction {
        University.findByIdAndUpdate(dto.id) {
            it.name = dto.name ?: it.name
        }?.toDomain() ?: throw IdNotFoundException(dto.id, "University")
    }

    override fun delete(id: Int): Boolean = transaction {
        University.findById(id)?.let {
            it.delete()
            true
        } ?: false
    }

    private fun University.toDomain(): UniversityDomain {
        return UniversityDomain(
            id = id.value,
            name = name
        )
    }
}
