package de.thm.mni.tuthor.sessionRequests

import de.thm.mni.tuthor.auth.getAuthenticatedUser
import de.thm.mni.tuthor.fieldOfStudy.FieldOfStudyCreateDTO
import de.thm.mni.tuthor.fieldOfStudy.FieldOfStudyResponseDTO
import de.thm.mni.tuthor.sessionRequests.models.SessionRequestCreateDTO
import de.thm.mni.tuthor.sessionRequests.models.*
import io.ktor.http.HttpStatusCode
import io.ktor.server.auth.authenticate
import io.ktor.server.plugins.BadRequestException
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Routing
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.patch
import io.ktor.server.routing.post
import io.ktor.server.routing.route


class SessionRequestController(val route : Routing, val service : SessionRequestService) {
    val path = "/session-request"

    fun routes(){
        create()
        delete()
        getById()
        update()
    }

    fun create(){
        route.route(path){
            authenticate {

                /**
                 * Create a new Session Request
                 * @body application/json [SessionRequestCreateDTO] The data for the request
                 * @response 201 [SessionRequestResponseDTO] Request has been created
                 * @response 400 The request was invalid
                 * @tag SessionRequest
                 */
                post {
                    val user = getAuthenticatedUser()
                    val request = call.receive<SessionRequestCreateDTO>()
                    call.respond(service.create(request, user))
                }
            }
        }
    }
    fun delete(){
        route.route(path){
            authenticate {
                /**
                 * Delete a single sessionRequest by ID
                 * @path id The ID of the sessionRequest to delete
                 * @response 404 The session was not found
                 * @response 200 The session was deleted
                 * @tag SessionRequest
                 */
                delete("/{id}"){
                    val id = call.parameters["id"]?.toInt()?:
                    throw BadRequestException("Bad Request : Id missing")
                    val user = getAuthenticatedUser()
                    if(service.delete(id, user)){
                        call.respond(HttpStatusCode.OK, "User $id deleted successfully")
                    }
                    else call.respond(HttpStatusCode.OK)
                }
            }
        }
    }
    fun getById(){
        route.route(path){
            authenticate {
                /**
                 * Get a single sessionRequest by ID
                 * @path id The ID of the sessionRequest
                 * @response 404 The sessionRequest was not found
                 * @response 200 The sessionRequest was found
                 * @tag SessionRequest
                 */
                get("/{id}"){
                    val id = call.parameters["id"]?.toInt() ?: throw BadRequestException("Bad Request : Id missing")
                    val user = getAuthenticatedUser()
                    val response = service.findById(id, user)
                    call.respond(response)
                }
            }
        }
    }
    fun update(){
        route.route(path){
            authenticate {
                /**
                 * Patch a single sessionRequest
                 * @path id The ID of the session
                 * @response 404 The sessionRequest was not found
                 * @response 200 The sessionRequest was successfully updated
                 * @tag SessionRequest
                 */
                patch{
                    val request = call.receive<SessionRequestUpdateDTO>()
                    val user = getAuthenticatedUser()
                    call.respond(service.update(request, user))
                }
            }
        }
    }
}