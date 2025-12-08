package de.thm.mni.tuthor.templates

import org.jetbrains.exposed.v1.dao.IntEntity
import org.jetbrains.exposed.v1.dao.IntEntityClass
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

abstract class Repository<E : IntEntity>(
    protected val entityClass: IntEntityClass<E>
)  {

     public fun getAll(): List<E> = transaction {
        entityClass.all().toList()
    }

     public fun getById(id: Int): E? = transaction {
        entityClass.findById(id)
    }

     public fun delete(id: Int): Boolean = transaction {
        val entity = entityClass.findById(id)
        entity?.delete()
        entity != null
    }
}
