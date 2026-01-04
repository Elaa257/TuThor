package de.thm.mni.tuthor.university
import de.thm.mni.tuthor.templates.DTO
import de.thm.mni.tuthor.templates.Repository
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

class UniversityRepo: Repository<University>(University) {
    fun findByName(name: String): University? =

        transaction {
            University.find { Universities.name eq name }.firstOrNull()
        }

    override fun create(entity : DTO): University {
        require (entity is UniversityDTO){ "Expected UniversityDTO, got ${entity::class}"}
        return transaction{ University.new {name = entity.name }}
    }
}