package de.thm.mni.tuthor.user


import de.thm.mni.tuthor.User.UserRepo


class UserService(
    private val userRepo : UserRepo = UserRepo()
){

    fun getById(id: Int): UserResponseDTO {
        return userRepo.getById(id).toResponseDTO()
    }
    fun create(dto: UserCreateDTO): UserResponseDTO {
        return userRepo.create(dto.hashPassword()).toResponseDTO()
    }

    fun findByName(name: String): List<UserResponseDTO> {
        return userRepo.findByName(name).map{it.toResponseDTO()}
    }
    fun getAllUsers(): List<UserResponseDTO> {
        return userRepo.getAll().map{it.toResponseDTO()}
    }
    fun update(dto: UserUpdateDTO): UserResponseDTO? {
        if(dto.name ==null) return null
        return userRepo.update(dto).toResponseDTO()
    }
    fun delete(id : Int) : Boolean{
        return userRepo.delete(id)
    }

}
