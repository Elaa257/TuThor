package de.thm.mni.tuthor.rating

import de.thm.mni.tuthor.auth.AuthenticatedUser
import de.thm.mni.tuthor.auth.Role
import de.thm.mni.tuthor.helpers.IdNotFoundException
import de.thm.mni.tuthor.helpers.NotAuthorizedException
import org.jetbrains.exposed.v1.jdbc.transactions.transaction


class RatingService(
    private val ratingRepo : RatingRepo = RatingRepo()
){

    fun getById(id: Int): RatingResponseDTO {
        return ratingRepo.getById(id)?.toResponseDTO() ?: throw IdNotFoundException(id,"Rating")
    }
    fun create(dto: RatingCreateDTO): RatingResponseDTO {
        return ratingRepo.create(dto).toResponseDTO()
    }


    fun getAll(): List<RatingResponseDTO> = transaction {
        ratingRepo.getAll().map{it.toResponseDTO()}
    }
    fun update(dto: RatingUpdateDTO, user : AuthenticatedUser): RatingResponseDTO {
        if(user.role != Role.ADMIN && user.id != (ratingRepo.getById(dto.id)?.rater?.id?.value
                ?: throw IdNotFoundException(dto.id, "Rating"))
        ){throw NotAuthorizedException()
        }

        return ratingRepo.update(dto).toResponseDTO()
    }
    fun delete(id : Int) : Boolean{
        return ratingRepo.delete(id)
    }

}
