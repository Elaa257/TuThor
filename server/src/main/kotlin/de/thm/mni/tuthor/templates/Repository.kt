package de.thm.mni.tuthor.templates


import org.jetbrains.exposed.v1.dao.IntEntityClass
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

abstract class Repository<E : DataTable>(
    protected val entityClass: IntEntityClass<E>
) {

    fun getAll(): List<E> = transaction {
        entityClass.all().toList()
    }

    fun getById(id: Int): E? = transaction {
        entityClass.findById(id)
    }

    fun delete(id: Int): Boolean = transaction {
        val entity = entityClass.findById(id)
        entity?.delete()
        entity != null
    }

    abstract fun create(entity: DTO): E

}

