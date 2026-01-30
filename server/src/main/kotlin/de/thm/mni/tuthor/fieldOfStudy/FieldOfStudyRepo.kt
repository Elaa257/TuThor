package de.thm.mni.tuthor.fieldOfStudy

import de.thm.mni.tuthor.fieldOfStudy.models.FieldOfStudy
import de.thm.mni.tuthor.fieldOfStudy.models.FieldOfStudyCreateDTO
import de.thm.mni.tuthor.fieldOfStudy.models.FieldOfStudyDomain
import de.thm.mni.tuthor.fieldOfStudy.models.FieldOfStudyUpdateDTO
import de.thm.mni.tuthor.fieldOfStudy.models.FieldsOfStudy
import de.thm.mni.tuthor.helpers.IdNotFoundException
import org.jetbrains.exposed.v1.core.SortOrder
import org.jetbrains.exposed.v1.core.like
import org.jetbrains.exposed.v1.core.lowerCase
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

interface IFieldOfStudyRepo {
    fun create(dto: FieldOfStudyCreateDTO): FieldOfStudyDomain
    fun getById(id: Int): FieldOfStudyDomain?
    fun getAll(): List<FieldOfStudyDomain>
    fun findByName(name: String): List<FieldOfStudyDomain>
    fun update(dto: FieldOfStudyUpdateDTO): FieldOfStudyDomain
    fun delete(id: Int): Boolean
}

class FieldOfStudyRepo : IFieldOfStudyRepo {

    override fun create(dto: FieldOfStudyCreateDTO): FieldOfStudyDomain = transaction {
        FieldOfStudy.new {
            name = dto.name
        }.toDomain()
    }

    override fun getById(id: Int): FieldOfStudyDomain? = transaction {
        FieldOfStudy.findById(id)?.toDomain()
    }

    override fun getAll(): List<FieldOfStudyDomain> = transaction {
        FieldOfStudy.all()
            .orderBy(FieldsOfStudy.id to SortOrder.ASC)
            .map { it.toDomain() }
    }

    override fun findByName(name: String): List<FieldOfStudyDomain> = transaction {
        FieldOfStudy.find {
            FieldsOfStudy.name.lowerCase() like "%${name.lowercase()}%"
        }
            .orderBy(FieldsOfStudy.id to SortOrder.ASC)
            .map { it.toDomain() }
    }

    override fun update(dto: FieldOfStudyUpdateDTO): FieldOfStudyDomain = transaction {
        FieldOfStudy.findByIdAndUpdate(dto.id) {
            it.name = dto.name ?: it.name
        }?.toDomain() ?: throw IdNotFoundException(dto.id, "FieldOfStudy")
    }

    override fun delete(id: Int): Boolean = transaction {
        FieldOfStudy.findById(id)?.let {
            it.delete()
            true
        } ?: false
    }
}
    fun FieldOfStudy.toDomain(): FieldOfStudyDomain {
        return FieldOfStudyDomain(
            id = id.value,
            name = name
        )
    }

