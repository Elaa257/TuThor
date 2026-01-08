package de.thm.mni.tuthor.templates


import org.jetbrains.exposed.v1.core.SortOrder
import org.jetbrains.exposed.v1.dao.IntEntity
import org.jetbrains.exposed.v1.dao.IntEntityClass
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

interface Repository<E : IntEntity> {

    val entityClass: IntEntityClass<E>
    val entityName:String


    fun getById(id: Int): E = transaction {
        entityClass.findById(id)?: throw IdNotFoundException(id, entityName )
    }


    fun getAll(): List<E> = transaction {
        entityClass.all().orderBy(entityClass.table.id to SortOrder.ASC).toList()
    }

    fun delete(id: Int): Boolean = transaction {
        val entity = entityClass.findById(id) ?: return@transaction false
        entity.delete()
        true
    }

}

