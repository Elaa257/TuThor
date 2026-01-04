package de.thm.mni.tuthor.templates


abstract class Service<E : DataTable>(
    protected val repository: Repository<E>
){
    fun getById(id: Int): DTO? {
        val row = repository.getById(id) ?: return null
        val dto = row.toDTO()
        print(dto)
        return dto
    }

    fun create(data : DTO ): DTO {
        val dto = repository.create(data).toDTO()
        print(dto)
        return dto

    }
}