package de.thm.mni.tuthor.university
import de.thm.mni.tuthor.templates.*
import de.thm.mni.tuthor.templates.getByID
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.*


class UniversityController(val route: Route)  {
    val service = UniversityService()
     val path = "/universities"
     val entityName = "university"

    fun routes(){
        byId()
        createUniversity()
        getUniversities()
        updateUniversity()
        deleteUniversity()
    }

    fun createUniversity() {
        route.route(path = path) {
            post {


                val requestDTO = call.receive<UniversityCreateDTO>()
                val createdDTO = service.create(requestDTO) ?: return@post call.respond(HttpStatusCode.BadRequest)
                call.response.status(HttpStatusCode.Created)
                call.respond(createdDTO)

            }
        }
    }

    fun byId(){
        route.getByID<UniversityResponseDTO>(
            entityName = entityName,
            path = path,
            fetch = { x -> service.getById(x) } //TODO Does this Work?
        )
    }
    fun getUniversities(){
        route.route(path = path){
            get(){
                val name = call.request.queryParameters["name"]
                val universities = if(name ==null){
                    service.getAllUniversities()}
                else{service.findByName(name)}
                call.response.status(HttpStatusCode.Found)
                call.respond(universities)

            }
        }
    }

    fun updateUniversity(){
        route.route(path = path) {
            patch{
                val request = call.receive<UniversityUpdateDTO>()
                val updatedDTO = service.update(request) ?: return@patch call.respond(HttpStatusCode.OK, "Update request was empty")
                call.respond(updatedDTO)
            }
        }
    }
    fun deleteUniversity(){
        route.deleteEntity(entityName = entityName,
            path = path,
            deleteFun = {x -> service.delete(x)})

    }




}