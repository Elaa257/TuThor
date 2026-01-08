package de.thm.mni.tuthor.templates

import io.ktor.http.HttpStatusCode
import io.ktor.server.application.ApplicationCall
import io.ktor.server.response.respond
import kotlin.text.toIntOrNull


suspend fun <T> ApplicationCall.getById(entityName : String,
    find: suspend (Int) -> T
) {
    val id = parameters["id"]?.toIntOrNull()
        ?: return respond(HttpStatusCode.BadRequest)

    val entity = find(id)
        ?: throw IdNotFoundException(id, entityName)

   return respond(entity)
}
suspend fun ApplicationCall.deleteById(
    entityName: String,
    delete: suspend (Int) -> Boolean
) {
    val id = parameters["id"]?.toIntOrNull()
        ?: return respond(HttpStatusCode.BadRequest)

    val deleted = delete(id)
    if (!deleted) {
        throw IdNotFoundException(id,entityName)
    } else {
        respond(HttpStatusCode.OK, "$entityName $id deleted")
    }
}
