package de.thm.mni.tuthor.user.basic

import de.thm.mni.tuthor.fieldOfStudy.toResponseDTO
import de.thm.mni.tuthor.helpers.IdNotFoundException
import de.thm.mni.tuthor.university.toResponseDTO
import de.thm.mni.tuthor.user.basic.models.UserCreateDTO
import de.thm.mni.tuthor.user.basic.models.UserDomain
import de.thm.mni.tuthor.user.basic.models.UserResponseDTO
import de.thm.mni.tuthor.user.basic.models.UserUpdateDTO
import java.nio.file.Files
import kotlin.io.path.Path

class UserService(
    private val userRepo: IUserRepo = UserRepo()
) {

    fun getById(id: Int): UserResponseDTO {
        return userRepo.getById(id)
            ?.toResponseDTO()
            ?: throw IdNotFoundException(id, "User")
    }

    fun create(dto: UserCreateDTO): UserResponseDTO {
        return userRepo.create(dto).toResponseDTO()
    }

    fun getAllUsers(): List<UserResponseDTO> {
        return userRepo.getAll().map { it.toResponseDTO() }
    }

    fun update(dto: UserUpdateDTO): UserResponseDTO {

        if(dto.profilePicture != null && !dto.profilePicture) {
            Files.deleteIfExists(Path("uploads/${dto.id}/profileImage.jpg"))
        }

        return userRepo.update(dto).toResponseDTO()
    }

    fun delete(id: Int): Boolean {
        return userRepo.delete(id)
    }
}
fun UserDomain.toResponseDTO(): UserResponseDTO {
    return UserResponseDTO(
        id = this.id,
        name = this.name,
        email = this.email,
        university = this.university.toResponseDTO(),
        hourlyRate = this.hourlyRate,
        fieldOfStudy = this.fieldOfStudy.toResponseDTO(),
    )
}