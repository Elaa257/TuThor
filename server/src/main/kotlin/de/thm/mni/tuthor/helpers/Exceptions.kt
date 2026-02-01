package de.thm.mni.tuthor.helpers

import io.ktor.http.*

open class HttpException(
    override val message: String = "Internal Server Error",
    open val statusCode: HttpStatusCode = HttpStatusCode.InternalServerError
) : Exception(message)

class IdNotFoundException(
    id: Int,
    name: String = "Entity",
    customMessage: String? = null
) : HttpException(
    message = customMessage ?: "$name with id $id not found",
    statusCode = HttpStatusCode.NotFound
)

class PathNotFoundException(
    path: String,
    customMessage: String? = null
) : HttpException(
    message = customMessage ?: "Path '$path' not found",
    statusCode = HttpStatusCode.NotFound
)

class NotAuthorizedException(
    customMessage: String? = null
) : HttpException(
    message = customMessage ?: "Users need to be an admin to access this resource",
    statusCode = HttpStatusCode.Unauthorized
)

class NotAuthenticatedException(
    customMessage: String? = null
) : HttpException(
    message = customMessage ?: "Users need to be logged in to access this resource",
    statusCode = HttpStatusCode.Unauthorized
)

class NotAllowedException(customMessage: String = "Action is not allowed in this context") :
    HttpException(customMessage, HttpStatusCode.Forbidden)
