package de.thm.mni.tuthor.rating

import de.thm.mni.tuthor.templates.IdNotFoundException
import de.thm.mni.tuthor.templates.Repository
import de.thm.mni.tuthor.user.User
import de.thm.mni.tuthor.user.Users
import org.jetbrains.exposed.v1.core.SortOrder
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.core.like
import org.jetbrains.exposed.v1.core.lowerCase
import org.jetbrains.exposed.v1.jdbc.transactions.transaction


class RatingRepo : Repository<Rating>{
    override val entityClass = Rating
    override val entityName: String = "Rating"

    fun create(dto : RatingCreateDTO): Rating {
             return transaction { Rating.new {
             rater = User[EntityID(dto.raterId, Users)]
             ratee = User[EntityID(dto.rateeId, Users)]
             description = dto.description
             rating = dto.rating} }

    }


     fun update(dto: RatingUpdateDTO): Rating {


        return transaction{ Rating.findByIdAndUpdate(dto.id) {
            it.rating = dto.rating
            it.description = dto.description
        }?:throw IdNotFoundException(dto.id, entityName)
        }
    }
}