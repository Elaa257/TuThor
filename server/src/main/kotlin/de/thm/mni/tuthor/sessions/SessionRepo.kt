package de.thm.mni.tuthor.sessions

import de.thm.mni.tuthor.helpers.IdNotFoundException
import de.thm.mni.tuthor.helpers.Repository
import de.thm.mni.tuthor.sessionRequests.models.SessionRequest
import de.thm.mni.tuthor.sessionRequests.models.Status
import de.thm.mni.tuthor.user.basic.models.User
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.isNull
import org.jetbrains.exposed.v1.jdbc.transactions.transaction


class SessionRepo : Repository<Session>{
    override val entityClass = Session
    override val entityName: String = "Session"

    fun create(dto : SessionCreateDTO): Session {
        try {
             return   Session.new {
                    user = if(dto.userId != null) User[dto.userId] else null
                    provider = User[dto.providerId]
                    date = LocalDate.parse(dto.date)
                    start = LocalTime.parse(dto.start)
                    end = LocalTime.parse(dto.end)
                    series = dto.series
                }
        }
        catch(_ : IllegalArgumentException){
            throw IllegalAccessException("Illegal input on date or time")
        }
    }



     fun update(dto: SessionUpdateDTO): Session {
         var request : SessionRequest? = null
         if(dto.sessionRequest != null && dto.accepted != null){
             request = SessionRequest.findById(dto.sessionRequest) ?: throw IdNotFoundException(dto.sessionRequest, "Session request")
                 if (dto.accepted) request.status = Status.ACCEPTED
                 else request.status = Status.REJECTED

         }
        return  Session.findByIdAndUpdate(dto.id) {
            it.user = request?.user ?: User.findById(dto.userId!!) ?: it.user
            it.provider = User[dto.providerId ?: it.provider.id.value]
            it.date =  if (dto.date != null) LocalDate.parse(dto.date) else it.date
            it.start = if (dto.start != null) LocalTime.parse(dto.start) else it.start
            it.end = if (dto.end != null) LocalTime.parse(dto.end) else it.end
            it.series = dto.series ?: it.series
        }?:throw IdNotFoundException(dto.id, entityName)

    }
    fun deleteForUser(userId: Int): Boolean = transaction {
        val sessions = Session.find { Sessions.providerId eq userId }
        sessions.forEach { it.delete() }
        true
    }
    fun getFreeForUser(userId: Int) : List<SessionResponseDTO> {
      return transaction {

                return@transaction Session.find { Sessions.providerId eq userId and Sessions.userId.isNull() }
                    .map { it.toResponseDTO() }

        }
    }
    fun getAllFromProvider(providerId: Int) : List<SessionResponseDTO> {
        return transaction {
            Session.find { Sessions.providerId eq providerId }.map { it.toResponseDTO() }
        }
    }
}