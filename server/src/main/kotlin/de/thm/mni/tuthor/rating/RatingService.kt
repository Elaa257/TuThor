package de.thm.mni.tuthor.rating

import kotlin.collections.map


class RatingService(
    private val ratingRepo : RatingRepo = RatingRepo()
){

    fun getById(id: Int): RatingResponseDTO {
        return ratingRepo.getById(id).toResponseDTO()
    }
    fun create(dto: RatingCreateDTO): RatingResponseDTO {
        return ratingRepo.create(dto).toResponseDTO()
    }


    fun getAll(): List<RatingResponseDTO> {
        return ratingRepo.getAll().map{it.toResponseDTO()}
    }
    fun update(dto: RatingUpdateDTO): RatingResponseDTO {

        return ratingRepo.update(dto).toResponseDTO()
    }
    fun delete(id : Int) : Boolean{
        return ratingRepo.delete(id)
    }

}
