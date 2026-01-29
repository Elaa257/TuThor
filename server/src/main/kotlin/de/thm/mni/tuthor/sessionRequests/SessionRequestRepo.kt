package de.thm.mni.tuthor.sessionRequests

import de.thm.mni.tuthor.helpers.IdNotFoundException
import de.thm.mni.tuthor.sessionRequests.models.SessionRequest
import de.thm.mni.tuthor.sessionRequests.models.SessionRequestCreate
import de.thm.mni.tuthor.sessionRequests.models.SessionRequestCreateDTO
import de.thm.mni.tuthor.sessionRequests.models.SessionRequestDomain
import de.thm.mni.tuthor.sessionRequests.models.SessionRequestResponseDTO
import de.thm.mni.tuthor.sessionRequests.models.SessionRequestUpdate
import de.thm.mni.tuthor.sessionRequests.models.SessionRequests
import de.thm.mni.tuthor.sessionRequests.models.SessionRequests.status
import de.thm.mni.tuthor.sessions.Session
import de.thm.mni.tuthor.user.User
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

interface ISessionRequestRepo{
    fun create(request : SessionRequestCreate) : SessionRequestDomain
    fun getById(id : Int) : SessionRequestDomain?
    fun update( request : SessionRequestUpdate) : SessionRequestDomain
    fun delete(id : Int) : Boolean
    fun getByUserId(userId : Int) : List<SessionRequestDomain>
}
class SessionRequestRepo : ISessionRequestRepo {
    override fun create(request : SessionRequestCreate)= transaction{
        SessionRequest.find{ (SessionRequests.user eq request.user) and (SessionRequests.session eq request.session)}.firstOrNull()?.toDomain()?:
        SessionRequest.new{
        this.user = User.findById(request.user) ?: throw IdNotFoundException(request.user,"User")
        this.session = Session.findById(request.session) ?: throw IdNotFoundException(request.session,"Session")
        this.status = request.status
    }.toDomain()
    }

    override fun getById(id : Int) =
        transaction{
            SessionRequest.findById(id)?.toDomain()
        }

    override fun getByUserId(userId : Int) =
        transaction{
        SessionRequest.find { SessionRequests.user eq userId }.map { it.toDomain() }
    }
    override fun update(request : SessionRequestUpdate) = transaction{
        SessionRequest.findByIdAndUpdate(request.id){
           it->
            request.user?.let { userId ->
                it.user = User.findById(userId) ?: throw IdNotFoundException(userId, "User")
            }
            request.session?.let { session ->
                it.session = Session.findById(session) ?: throw IdNotFoundException(session, "Session")
            }
            request.status?.let { status ->
                it.status = status
            }

        }?.toDomain() ?: throw IdNotFoundException(request.id,"Session Request")
    }

override fun delete(id : Int) = transaction{
        val toDelete = SessionRequest.findById(id)
        toDelete?.let{
            it-> it.delete()
            true
        } ?: false
    }


}

internal fun SessionRequest.toDomain() : SessionRequestDomain {
    return SessionRequestDomain(
        id = id.value,
        user = user.toResponseDTO(),
        session = session.toResponseDTO(),
        status = status
    )
}
