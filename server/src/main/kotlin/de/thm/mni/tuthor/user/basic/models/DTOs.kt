package de.thm.mni.tuthor.user.basic.models

import de.thm.mni.tuthor.fieldOfStudy.models.FieldOfStudyResponseDTO
import de.thm.mni.tuthor.helpers.HashingUtils
import de.thm.mni.tuthor.university.models.UniversityResponseDTO
import kotlinx.serialization.Serializable

@Serializable
data class UserResponseDTO(val id : Int, val university : UniversityResponseDTO, val name : String, val email : String, val hourlyRate : Int?, val fieldOfStudy : FieldOfStudyResponseDTO)

@Serializable
data class UserCreateDTO(val name : String, val university : Int, val email : String, val password : String, val fieldOfStudy : Int){
    fun hashPassword(): UserCreateDTO{
        return UserCreateDTO(this.name, this.university, this.email, HashingUtils.Companion.hashPW(this.password), this.fieldOfStudy)

    }
}

@Serializable
data class UserUpdateDTO(val id : Int, val name : String? = null, val university : Int? = null, val fieldOfStudy : Int? = null, val hourlyRate: Int? = null, val profilePicture : Boolean?)