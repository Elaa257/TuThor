package de.thm.mni.tuthor.templates

import io.ktor.http.HttpStatusCode
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.route
import kotlin.text.toIntOrNull


inline fun <reified Res : Any> Route.getByID(entityName : String  = "Data Table Entry", path : String, crossinline fetch : suspend (Int) -> Res? ){
    route(path = path){
        get("/{id}"){
            val id = call.parameters["id"]?.toIntOrNull()
                ?: return@get call.respond(HttpStatusCode.BadRequest)
            val objectDTO = fetch(id) ?: return@get call.respond(HttpStatusCode.NotFound, "$entityName $id not found")
            call.response.status(HttpStatusCode.Found)
            call.respond(objectDTO)
        }
    }
}
inline fun  Route.deleteEntity(entityName : String  = "Data Table Entry", path : String, crossinline deleteFun : suspend (Int) -> Boolean ){
    route(path = path){
        delete("/{id}"){
            val id = call.parameters["id"]?.toIntOrNull()
                ?: return@delete call.respond(HttpStatusCode.BadRequest)
            val deleted = deleteFun(id)
            if (deleted) {
                call.respond(message = "$entityName $id deleted")
            }
            else call.respond(HttpStatusCode.BadRequest, "Could not delete entity $entityName with id $id")
        }
    }
}


