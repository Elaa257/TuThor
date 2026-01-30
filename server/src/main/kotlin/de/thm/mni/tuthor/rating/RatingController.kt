package de.thm.mni.tuthor.rating

import de.thm.mni.tuthor.auth.Role
import de.thm.mni.tuthor.auth.getAuthenticatedUser
import de.thm.mni.tuthor.auth.requireSameIdOrAdmin
import de.thm.mni.tuthor.helpers.deleteById
import de.thm.mni.tuthor.helpers.getById
import de.thm.mni.tuthor.rating.models.RatingCreateDTO
import de.thm.mni.tuthor.rating.models.RatingUpdateDTO
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.plugins.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

class RatingController(val route: Route) {

    private val service = RatingService()
    private val path = "/ratings"
    private val entityName = "Rating"

    fun routes() {
        create()
        getAll()
        byId()
        update()
        delete()
    }


    fun create() {
        route.route(path) {

            authenticate {
                /**
                 * Create a new rating
                 * @body application/json [RatingCreateDTO] The rating data
                 * @response 201 [de.thm.mni.tuthor.rating.models.RatingResponseDTO] Rating created
                 * @response 400 The request was invalid
                 * @tag Rating
                 */
                post {
                    val requestDTO = call.receive<RatingCreateDTO>()
                    requireSameIdOrAdmin(listOf(requestDTO.raterId))
                    val createdDTO = service.create(requestDTO)

                    call.respond(HttpStatusCode.Created, createdDTO)
                }
            }
        }
    }


    fun getAll() {
        route.route(path) {

            authenticate {
                /**
                 * Get all ratings, optionally filtered by name
                 * @response 200 [de.thm.mni.tuthor.rating.models.RatingResponseDTO] A list of all ratings
                 * @tag Rating
                 */
                get {
                    val user = getAuthenticatedUser()
                    val ratings = if (user.role == Role.ADMIN) {
                        service.getAll()
                    } else{
                        service.getAll().filter{it.raterId == user.id}
                    }


                    call.respond(HttpStatusCode.OK, ratings)
                }
            }
        }
    }


    fun byId() {
        route.route(path) {
            /**
             * Get a single rating
             * @path id The ID of the rating
             * @response 404 The rating was not found
             * @response 200 [de.thm.mni.tuthor.rating.models.RatingResponseDTO] The rating
             * @tag Rating
             */
            get("/{id}") {

                call.getById(
                    entityName = entityName,
                    find = service::getById
                )
            }
        }
    }


    fun update() {
        route.route(path) {

            authenticate {
                /**
                 * Update an existing rating
                 * @body application/json [RatingUpdateDTO] The update data
                 * @response 200 [de.thm.mni.tuthor.rating.models.RatingResponseDTO] Rating updated
                 * @response 400 The update request was empty or invalid
                 * @tag Rating
                 */
            patch {
                val request = call.receive<RatingUpdateDTO>()
                val user = getAuthenticatedUser()
                val updatedDTO = service.update(request,user)

                call.respond(HttpStatusCode.OK, updatedDTO)
            }
        }
    }
    }


    fun delete() {
        route.route(path) {
            authenticate {
                /**
                 * Delete a single rating
                 * @path id The ID of the rating
                 * @response 404 The rating was not found
                 * @response 200 The rating was deleted
                 * @tag Rating
                 */
                delete("/{id}") {
                    val id = call.parameters["id"]?.toInt() ?: throw BadRequestException("Missing id parameter")
                    val rating = service.getById(id)
                    requireSameIdOrAdmin(listOf(rating.raterId))
                    val user = getAuthenticatedUser()
                   service.delete(id, user)
                }
            }
        }
    }
}
