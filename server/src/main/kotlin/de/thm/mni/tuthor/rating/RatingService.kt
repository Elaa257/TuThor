package de.thm.mni.tuthor.rating

import de.thm.mni.tuthor.auth.AuthenticatedUser
import de.thm.mni.tuthor.auth.Role
import de.thm.mni.tuthor.helpers.IdNotFoundException
import de.thm.mni.tuthor.helpers.NotAuthorizedException
import de.thm.mni.tuthor.rating.models.RatingCreateDTO
import de.thm.mni.tuthor.rating.models.RatingDomain
import de.thm.mni.tuthor.rating.models.RatingResponseDTO
import de.thm.mni.tuthor.rating.models.RatingUpdateDTO

class RatingService(
    private val ratingRepo: IRatingRepo = RatingRepo()
) {

    fun getById(id: Int): RatingResponseDTO {
        return ratingRepo.getById(id)
            ?.toResponseDTO()
            ?: throw IdNotFoundException(id, "Rating")
    }

    fun create(dto: RatingCreateDTO): RatingResponseDTO {
        return ratingRepo.create(dto).toResponseDTO()
    }

    fun getAll(): List<RatingResponseDTO> {
        return ratingRepo.getAll().map { it.toResponseDTO() }
    }

    fun update(dto: RatingUpdateDTO, user: AuthenticatedUser): RatingResponseDTO {
        val rating = ratingRepo.getById(dto.id)
            ?: throw IdNotFoundException(dto.id, "Rating")

        if (user.role != Role.ADMIN && user.id != rating.rater.id) {
            throw NotAuthorizedException("Only the rater or an admin may update this rating")
        }

        return ratingRepo.update(dto).toResponseDTO()
    }

    fun delete(id: Int, user: AuthenticatedUser): Boolean {
        val rating = ratingRepo.getById(id)
            ?: throw IdNotFoundException(id, "Rating")

        if (user.role != Role.ADMIN && user.id != rating.rater.id) {
            throw NotAuthorizedException("Only the rater or an admin may delete this rating")
        }

        return ratingRepo.delete(id)
    }
}

fun RatingDomain.toResponseDTO(): RatingResponseDTO {
    return RatingResponseDTO(
        id = id,
        raterId = rater.id,
        rateeId = ratee.id,
        rating = rating,
        description = description
    )
}