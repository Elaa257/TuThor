package de.thm.mni.tuthor.user


import de.thm.mni.tuthor.skills.SkillResponseDTO
import org.jetbrains.exposed.v1.jdbc.transactions.transaction


class UserService(
    private val userRepo : UserRepo = UserRepo()
){

    fun getById(id: Int): UserResponseDTO {
        return transaction {
            userRepo.getById(id).toResponseDTO()
        }
    }
    fun create(dto: UserCreateDTO): UserResponseDTO {
        return transaction{userRepo.create(dto.hashPassword()).toResponseDTO()
    }}

    fun findByName(name: String): List<UserResponseDTO> {
        return transaction {
            userRepo.findByName(name).map { it.toResponseDTO() }
        }
    }
    fun getAllUsers(): List<UserResponseDTO> {
        return transaction{userRepo.getAll().map{it.toResponseDTO()}}
    }
    fun update(dto: UserUpdateDTO): UserResponseDTO? {
        if(dto.name ==null) return null
        return transaction {
            userRepo.update(dto).toResponseDTO()
        }
    }
    fun delete(id : Int) : Boolean{
        return userRepo.delete(id)
    }
    private fun getAllSkills(userId : Int): List<SkillResponseDTO> = transaction {userRepo.getById(userId).skills.map{it.toResponseDTO()} }
    private fun getAllCourses(userId : Int) = transaction {userRepo.getById(userId).courses.map{it.toResponseDTO()}}

}
