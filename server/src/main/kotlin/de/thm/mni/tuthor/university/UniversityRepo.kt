package de.thm.mni.tuthor.university
import de.thm.mni.tuthor.templates.Repository
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.dao.IntEntityClass
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

class UniversityRepo: Repository<University>(University) {
    public fun findByName(name: String): University? =

        transaction {
            University.find { Universities.name eq name }.firstOrNull()
        }
}