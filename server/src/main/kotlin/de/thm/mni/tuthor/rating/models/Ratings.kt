package de.thm.mni.tuthor.rating.models


import de.thm.mni.tuthor.user.basic.models.User
import de.thm.mni.tuthor.user.basic.models.UserDomain
import de.thm.mni.tuthor.user.basic.models.Users
import org.jetbrains.exposed.v1.core.between
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.core.dao.id.IntIdTable
import org.jetbrains.exposed.v1.dao.IntEntity

import org.jetbrains.exposed.v1.dao.IntEntityClass

object Ratings : IntIdTable("ratings") {
    val description = varchar("description", 128)
    val raterId = integer("rater_id").references(Users.id)
    val rateeId = integer("ratee_id").references(Users.id)
    var rating = integer("rating").check { it.between(1, 5) }
}

class Rating(id: EntityID<Int>) : IntEntity(id) {
    var description by Ratings.description
    var rating by Ratings.rating
    var rater by User referencedOn Ratings.raterId
    var ratee by User referencedOn Ratings.rateeId

    companion object : IntEntityClass<Rating>(Ratings)

    fun toResponseDTO(): RatingResponseDTO {
        return RatingResponseDTO(
            id = id.value,
            description = description,
            raterId = rater.id.value,
            rateeId = ratee.id.value,
            rating = rating
        )
    }
}

data class RatingDomain(
    val id: Int,
    val description: String,
    val rating: Int,
    val rater: UserDomain,
    val ratee: UserDomain
)

