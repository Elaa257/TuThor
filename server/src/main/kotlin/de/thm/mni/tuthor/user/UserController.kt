package de.thm.mni.tuthor.user

import de.thm.mni.tuthor.templates.*
import de.thm.mni.tuthor.templates.getByID
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.*


class UserController(val route: Route)  {
    val service = UserService()
    val path = "/users"
    val entityName = "User"

    fun routes(){
        byId()
        createUser()
        getUsers()
        updateUser()
        deleteUser()
    }

    fun createUser() {
        route.route(path = path) {
            post {


                val requestDTO = call.receive<UserCreateDTO>()
                val createdDTO = service.create(requestDTO) ?: return@post call.respond(HttpStatusCode.BadRequest)
                call.response.status(HttpStatusCode.Created)
                call.respond(createdDTO)

            }
        }
    }

    fun byId(){
        route.getByID<UserResponseDTO>(
            entityName = entityName,
            path = path,
            fetch = { x -> service.getById(x) } //TODO Does this Work?
        )
    }
    fun getUsers(){
        route.route(path = path){
            get(){
                val name = call.request.queryParameters["name"]
                val users = if(name ==null){
                    service.getAllUsers()}
                else{service.findByName(name)}
                call.response.status(HttpStatusCode.Found)
                call.respond(users)

            }
        }
    }

    fun updateUser(){
        route.route(path = path) {
            patch{
                val request = call.receive<UserUpdateDTO>()
                val updatedDTO = service.update(request) ?: return@patch call.respond(HttpStatusCode.OK, "Update request was empty")
                call.respond(updatedDTO)
            }
        }
    }
    fun deleteUser(){
        route.deleteEntity(entityName = entityName,
            path = path,
            deleteFun = {x -> service.delete(x)})

    }




}