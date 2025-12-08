package de.thm.mni.tuthor.university
import de.thm.mni.tuthor.Greeting
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

class UniversityController {
    val service = UniversityService()
    fun universityRoutes(route : Route) {
        route.route("/university") {
            get("/{id}"){
                val id = call.parameters["id"]?.toIntOrNull()
                    ?: return@get call.respond(HttpStatusCode.BadRequest, "Invalid or missing ID")
                val universityDTO = service.getById(id) ?: return@get call.respond(HttpStatusCode.NotFound, "University not found")
                call.respond(universityDTO.toString())
            }
        }
    }
}