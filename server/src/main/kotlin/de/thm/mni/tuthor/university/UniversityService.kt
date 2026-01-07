package de.thm.mni.tuthor.university





class UniversityService(
    private val universityRepo : UniversityRepo = UniversityRepo()
){

    fun getById(id: Int): UniversityResponseDTO? {
        return universityRepo.getById(id)?.toResponseDTO()
    }
    fun create(dto: UniversityCreateDTO): UniversityResponseDTO? {
        return universityRepo.create(dto)?.toResponseDTO()
    }

    fun findByName(name: String): List<UniversityResponseDTO> {
        return universityRepo.findByName(name).map{it.toResponseDTO()}
    }
    fun getAllUniversities(): List<UniversityResponseDTO> {
        return universityRepo.getAll().map{it.toResponseDTO()}
    }
    fun update(dto: UniversityUpdateDTO): UniversityResponseDTO? {
        if(dto.name ==null) return null
        return universityRepo.update(dto)?.toResponseDTO()
    }
    fun delete(id : Int) : Boolean{
        return universityRepo.delete(id)
    }

}
