package de.thm.mni.tuthor.sessions

import de.thm.mni.tuthor.templates.IdNotFoundException
import de.thm.mni.tuthor.templates.Repository
import de.thm.mni.tuthor.user.User
import org.jetbrains.exposed.v1.jdbc.transactions.transaction



class SessionRepo : Repository<Session>{
    override val entityClass = Session
    override val entityName: String = "Session"

    fun create(dto : SessionCreateDTO): Session {
             return transaction { Session.new {
                 user = User[dto.userId]
                 provider = User[dto.providerId]
                 date = dto.date
                 start = dto.start
                 end = dto.end
                 free = dto.free
                 series = dto.series
             } }

    }


     fun update(dto: SessionUpdateDTO): Session {


        return transaction{ Session.findByIdAndUpdate(dto.id) {
            it.user = User[dto.userId ?: it.user.id.value]
            it.provider = User[dto.providerId ?: it.provider.id.value]
            it.date = dto.date ?: it.date
            it.start = dto.start ?: it.start
            it.end = dto.end ?: it.end
            it.free = dto.free ?: it.free
            it.series = dto.series ?: it.series
             }?:throw IdNotFoundException(dto.id, entityName)
        }
    }
}