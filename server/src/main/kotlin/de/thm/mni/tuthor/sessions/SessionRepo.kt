package de.thm.mni.tuthor.sessions

import de.thm.mni.tuthor.templates.IdNotFoundException
import de.thm.mni.tuthor.templates.Repository
import de.thm.mni.tuthor.user.User
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime


class SessionRepo : Repository<Session>{
    override val entityClass = Session
    override val entityName: String = "Session"

    fun create(dto : SessionCreateDTO): Session {
        try {
             return   Session.new {
                    user = User[dto.userId]
                    provider = User[dto.providerId]
                    date = LocalDate.parse(dto.date)
                    start = LocalTime.parse(dto.start)
                    end = LocalTime.parse(dto.end)
                    free = dto.free
                    series = dto.series
                }
        }
        catch(_ : IllegalArgumentException){
            throw IllegalAccessException("Illegal input on date or time")
        }
    }


     fun update(dto: SessionUpdateDTO): Session {


        return  Session.findByIdAndUpdate(dto.id) {
            it.user = User[dto.userId ?: it.user.id.value]
            it.provider = User[dto.providerId ?: it.provider.id.value]
            it.date =  if (dto.date != null) LocalDate.parse(dto.date) else it.date
            it.start = if (dto.start != null) LocalTime.parse(dto.start) else it.start
            it.end = if (dto.end != null) LocalTime.parse(dto.end) else it.end
            it.free = dto.free ?: it.free
            it.series = dto.series ?: it.series
        }?:throw IdNotFoundException(dto.id, entityName)

    }
}