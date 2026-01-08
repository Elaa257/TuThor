package de.thm.mni.tuthor.university
import de.thm.mni.tuthor.templates.IdNotFoundException
import de.thm.mni.tuthor.templates.Repository
import org.jetbrains.exposed.v1.core.SortOrder
import org.jetbrains.exposed.v1.core.like
import org.jetbrains.exposed.v1.core.lowerCase
import org.jetbrains.exposed.v1.jdbc.transactions.transaction


class UniversityRepo : Repository<University>{
    override val entityClass = University
    override val entityName: String = "University"

    fun create(dto : UniversityCreateDTO): University {
             return transaction { University.new { name = dto.name } }

    }

    fun findByName(name : String) : List<University>{
       return transaction { University.find { Universities.name.lowerCase() like "%$name%".lowercase() }
           .orderBy(Universities.id to SortOrder.ASC)
           .toList() }
    }

     fun update(dto: UniversityUpdateDTO): University {


        return transaction{ University.findByIdAndUpdate(dto.id) {
            it.name = dto.name ?: it.name }?:throw IdNotFoundException(dto.id, University::class.java.name)
        }
    }
}