package de.thm.mni.tuthor.templates

import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route


abstract class Controller <E : DataTable, D: DTO> ( protected val route : Route) {
    protected open val path = ""
    abstract val service : Service<E>
    open val entityName = "className"
    open fun routes(){
        byId()
        create()
    }
    fun byId(){
        route.route(path = path){
            get("/{id}"){
                    val id = call.parameters["id"]?.toIntOrNull()
                        ?: return@get call.respond(HttpStatusCode.BadRequest)
                    val objectDTO = service.getById(id) ?: return@get call.respond(HttpStatusCode.NotFound, "$entityName not found")
                    print("found Object, now sending")
                    call.respond(objectDTO)
            }
        }
    }
    fun create() {
        route.route(path = path + "{?slash}") {
            post {


                    val requestDTO = call.receive<DTO>()


                    val createdDTO = service.create(requestDTO)
                    call.respond(createdDTO)

            }
        }
    }


}