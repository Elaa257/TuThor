package de.thm.mni.tuthor.templates

import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.dao.IntEntity

abstract class DataTable(id : EntityID<Int>) : IntEntity(id) {
   abstract fun toDTO() : DTO



}