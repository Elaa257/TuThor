package de.thm.mni.tuthor.rating

import de.thm.mni.tuthor.helpers.IdNotFoundException
import de.thm.mni.tuthor.rating.models.*
import de.thm.mni.tuthor.user.basic.models.User
import de.thm.mni.tuthor.user.basic.models.Users
import de.thm.mni.tuthor.user.basic.toDomain
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

interface IRatingRepo {
    fun create(dto: RatingCreateDTO): RatingDomain
    fun getById(id: Int): RatingDomain?
    fun getAll(): List<RatingDomain>
    fun getAllByRaterId(raterId: Int): List<RatingDomain>
    fun update(dto: RatingUpdateDTO): RatingDomain
    fun delete(id: Int): Boolean
}

class RatingRepo : IRatingRepo {

    override fun create(dto: RatingCreateDTO): RatingDomain = transaction {
        Rating.new {
            rater = User[EntityID(dto.raterId, Users)]
            ratee = User[EntityID(dto.rateeId, Users)]
            description = dto.description
            rating = dto.rating
        }.toDomain()
    }

    override fun getById(id: Int): RatingDomain? = transaction {
        Rating.findById(id)?.toDomain()
    }

    override fun getAll(): List<RatingDomain> = transaction {
        Rating.all().map { it.toDomain() }
    }

    override fun getAllByRaterId(raterId: Int): List<RatingDomain> = transaction {
        Rating.find {
            Ratings.raterId eq raterId
        }.map { it.toDomain() }
    }

    override fun update(dto: RatingUpdateDTO): RatingDomain = transaction {
        Rating.findByIdAndUpdate(dto.id) {
            it.rating = dto.rating
            it.description = dto.description
        }?.toDomain() ?: throw IdNotFoundException(dto.id, "Rating")
    }

    override fun delete(id: Int): Boolean = transaction {
        Rating.findById(id)?.let {
            it.delete()
            true
        } ?: false
    }
}


fun Rating.toDomain(): RatingDomain {
    return RatingDomain(
        id = id.value,
        rater = rater.toDomain(),
        ratee = ratee.toDomain(),
        rating = rating,
        description = description
    )
}
