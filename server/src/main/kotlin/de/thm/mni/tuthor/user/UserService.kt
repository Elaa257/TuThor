package de.thm.mni.tuthor.user


import de.thm.mni.tuthor.helpers.IdNotFoundException
import de.thm.mni.tuthor.skills.SkillResponseDTO
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import java.io.File
import java.nio.file.Files
import kotlin.io.path.Path


class UserService(
    private val userRepo : UserRepo = UserRepo()
){

    fun getById(id: Int): UserResponseDTO {
        return transaction {
            userRepo.getById(id)?.toResponseDTO() ?:throw IdNotFoundException(id,"User")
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
    fun update(dto: UserUpdateDTO): UserResponseDTO {

        if(dto.profilePicture != null && dto.profilePicture) {
            Files.deleteIfExists(Path("uploads/${dto.id}/profileImage.jpg"))
        }


        return transaction {
            userRepo.update(dto).toResponseDTO()
        }

    }
    fun delete(id : Int) : Boolean{
        return userRepo.delete(id)
    }

}
