package de.thm.mni.tuthor.sessionRequests.models

import de.thm.mni.tuthor.sessions.models.SessionDomain
import de.thm.mni.tuthor.sessions.models.SessionResponseDTO
import de.thm.mni.tuthor.user.basic.models.UserDomain

data class SessionRequestDomain(val id : Int, val session : SessionDomain, val user : UserDomain, val status : Status  )
data class SessionRequestCreate(val session : Int, val user : Int, val status : Status = Status.PENDING )
data class SessionRequestUpdate(val id : Int,val session : Int? = null, val user : Int? = null, val status : Status? = null )