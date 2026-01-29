package de.thm.mni.tuthor.sessionRequests.models

import de.thm.mni.tuthor.sessions.SessionResponseDTO
import de.thm.mni.tuthor.user.UserResponseDTO

data class SessionRequestDomain(val id : Int, val session : SessionResponseDTO, val user : UserResponseDTO, val status : Status  )
data class SessionRequestCreate(val session : Int, val user : Int, val status : Status = Status.PENDING )
data class SessionRequestUpdate(val id : Int,val session : Int? = null, val user : Int? = null, val status : Status? = null )