package de.thm.mni.tuthor.fieldOfStudy
import de.thm.mni.tuthor.templates.IdNotFoundException
import de.thm.mni.tuthor.templates.Repository
import org.jetbrains.exposed.v1.core.SortOrder
import org.jetbrains.exposed.v1.core.like
import org.jetbrains.exposed.v1.core.lowerCase
import org.jetbrains.exposed.v1.jdbc.transactions.transaction


class FieldOfStudyRepo : Repository<FieldOfStudy>{
    override val entityClass = FieldOfStudy
    override val entityName: String = "FieldOfStudy"

    fun create(dto : FieldOfStudyCreateDTO): FieldOfStudy {
             return transaction { FieldOfStudy.new { name = dto.name } }

    }

    fun findByName(name : String) : List<FieldOfStudy>{
       return transaction { FieldOfStudy.find { FieldsOfStudy.name.lowerCase() like "%$name%".lowercase() }
           .orderBy(FieldsOfStudy.id to SortOrder.ASC)
           .toList() }
    }

     fun update(dto: FieldOfStudyUpdateDTO): FieldOfStudy {


        return transaction{ FieldOfStudy.findByIdAndUpdate(dto.id) {
            it.name = dto.name ?: it.name }?:throw IdNotFoundException(dto.id, entityName)
        }
    }
}