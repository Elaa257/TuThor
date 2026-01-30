package de.thm.mni.tuthor.rating.models

import kotlinx.serialization.Serializable

@Serializable
data class RatingResponseDTO(val id : Int, val raterId : Int, val rateeId : Int,val rating : Int, val description: String)

@Serializable
data class RatingCreateDTO(val raterId : Int, val rateeId : Int,val rating : Int, val description: String)

@Serializable
data class RatingUpdateDTO(val id : Int,val rating: Int, val description: String)