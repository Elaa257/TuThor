package de.thm.mni.tuthor.templates

import io.ktor.http.HttpStatusCode

open class HttpException : Exception() {
    open val statusCode : HttpStatusCode = HttpStatusCode.InternalServerError
}
class IdNotFoundException(id: Int, name : String = "Entity") : HttpException(){
    override val message = "$name with id $id not found"
    override val statusCode  = HttpStatusCode.NotFound
}

class PathNotFoundException(path: String) : HttpException() {
    override val message = "Path '$path' not found"
    override val statusCode = HttpStatusCode.NotFound
}
