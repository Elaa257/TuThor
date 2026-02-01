package de.thm.mni.tuthor.sessions

import de.thm.mni.tuthor.helpers.IdNotFoundException
import de.thm.mni.tuthor.helpers.Repository
import de.thm.mni.tuthor.sessionRequests.models.SessionRequest
import de.thm.mni.tuthor.sessionRequests.models.Status
import de.thm.mni.tuthor.sessions.models.Session
import de.thm.mni.tuthor.sessions.models.SessionCreateDTO
import de.thm.mni.tuthor.sessions.models.SessionDomain
import de.thm.mni.tuthor.sessions.models.SessionResponseDTO
import de.thm.mni.tuthor.sessions.models.SessionUpdateDTO
import de.thm.mni.tuthor.sessions.models.Sessions
import de.thm.mni.tuthor.user.basic.models.User
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.isNull
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

interface ISessionRepo {
    fun create(dto: SessionCreateDTO): SessionDomain
    fun getById(id: Int): SessionDomain?
    fun update(dto: SessionUpdateDTO): SessionDomain
    fun deleteForUser(userId: Int): Boolean
    fun getFreeForUser(userId: Int): List<SessionDomain>
    fun getAllFromProvider(providerId: Int): List<SessionDomain>
    fun delete(id: Int): Boolean
}

class SessionRepo : ISessionRepo {

    override fun create(dto: SessionCreateDTO): SessionDomain = transaction {
        try {
            Session.new {
                user = dto.userId?.let { User[it] }
                provider = User[dto.providerId]
                date = LocalDate.parse(dto.date)
                start = LocalTime.parse(dto.start)
                end = LocalTime.parse(dto.end)
                series = dto.series
            }.toDomain()
        } catch (_: IllegalArgumentException) {
            throw IllegalArgumentException("Illegal input on date or time")
        }
        catch(_ : IllegalArgumentException){
            throw IllegalAccessException("Illegal input on date or time")
        }
    }
    override fun getById(id: Int): SessionDomain? = transaction {
        Session.findById(id)?.toDomain()
    }

    override fun update(dto: SessionUpdateDTO): SessionDomain = transaction {

        val request = dto.sessionRequest?.let {
            SessionRequest.findById(it)
                ?: throw IdNotFoundException(it, "SessionRequest")
        }

        if (request != null && dto.accepted != null) {
            request.status =
                if (dto.accepted) Status.ACCEPTED else Status.REJECTED
        }

        Session.findByIdAndUpdate(dto.id) {
            dto.userId?.let { uid ->
                it.user = User.findById(uid) ?: it.user
            }

            dto.providerId?.let { pid ->
                it.provider = User[pid]
            }

            dto.date?.let { d -> it.date = LocalDate.parse(d) }
            dto.start?.let { s -> it.start = LocalTime.parse(s) }
            dto.end?.let { e -> it.end = LocalTime.parse(e) }
            dto.series?.let { s -> it.series = s }
        }?.toDomain() ?: throw IdNotFoundException(dto.id, "Session")
    }

    override fun deleteForUser(userId: Int) = transaction {
        Session.find { Sessions.providerId eq userId }
            .forEach { it.delete() }
        true
    }

    override fun getFreeForUser(userId: Int): List<SessionDomain> = transaction {
        Session.find {
            (Sessions.providerId eq userId) and
                    Sessions.userId.isNull()
        }.map { it.toDomain() }
    }

    override fun getAllFromProvider(providerId: Int): List<SessionDomain> = transaction {
        Session.find { Sessions.providerId eq providerId }
            .map { it.toDomain() }
    }
    override fun delete(id: Int) = transaction {
        val session = Session.findById(id)
        if (session != null) {
            session.delete()
            return@transaction true
        }
        return@transaction false
    }
}

fun Session.toDomain(): SessionDomain  {
    return SessionDomain(
        id = this.id.value,
        userId = user?.id?.value,
        providerId =provider.id.value,
        date = date ,
        start = start,
        end = end,
        series = series
    )
}