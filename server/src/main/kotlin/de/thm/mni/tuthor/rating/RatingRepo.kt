package de.thm.mni.tuthor.rating

import de.thm.mni.tuthor.helpers.IdNotFoundException
import de.thm.mni.tuthor.helpers.Repository
import de.thm.mni.tuthor.user.basic.models.User
import de.thm.mni.tuthor.user.basic.models.Users
import org.jetbrains.exposed.v1.core.dao.id.EntityID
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
    fun getAllByRaterId(raterId : Int) : List<Rating> {
        return Rating.all().filter{it.rater.id.value == raterId}
    }

     fun update(dto: RatingUpdateDTO): Rating {


        return transaction{ Rating.findByIdAndUpdate(dto.id) {
            it.rating = dto.rating
            it.description = dto.description
        }?:throw IdNotFoundException(dto.id, entityName)
        }
    }
}