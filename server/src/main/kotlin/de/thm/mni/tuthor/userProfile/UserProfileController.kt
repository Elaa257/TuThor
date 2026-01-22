package de.thm.mni.tuthor.userProfile

import de.thm.mni.tuthor.auth.requireSameIdOrAdmin
import de.thm.mni.tuthor.user.UserRepo
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.plugins.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

class UserProfileController(private val route : Route) {
    private val path = "/user-profile"
    private val service = UserProfileService(UserRepo())


    fun routes() {
        getFullUserInfo()
        patchUserInfo()
    }

    fun getFullUserInfo() {
        route.route(path) {
            /**
             * Get all relevant information for a user's profile
             * @path id The ID of the relevant user
             * @response 200 [UserProfileResponseDTO] was sent
             * @response 400 Bad request
             * @tag UserProfile
             * */
            get("/{userId}") {
                val id = call.parameters["userId"]?.toInt() ?: throw BadRequestException("Bad Request: Id missing")
                val user = service.getUserProfile(id)
                call.respond(HttpStatusCode.OK, user)
            }
            get("/{userId}/courses") {
                val id = call.parameters["userId"]?.toInt() ?: throw BadRequestException("Bad Request: Id missing")
                val courses = service.getAllCourses(id)
                call.respond(HttpStatusCode.OK, courses)

            }
        }
    }
    fun patchUserInfo() {
        route.route("$path/{userId}") {
            authenticate {
                /**
                 * Get all relevant information for a user's profile
                 * @path id The ID of the relevant user
                 * @body application/json [UserSkillsDTO] The new list of Skills for the user
                 * @response 200 [UserProfileResponseDTO] was sent
                 * @response 400 Bad request
                 * @tag UserProfile
                 * */
                patch("/skills") {
                    val newSkillList = call.receive<UserSkillsDTO>().skills
                    val userId =
                        call.parameters["userId"]?.toInt() ?: throw BadRequestException("Bad Request: Id missing")
                    requireSameIdOrAdmin(listOf(userId))
                    val responseDTO = service.syncUserSkills(userId, newSkillList)
                    call.respond(HttpStatusCode.OK, responseDTO)
                }
                /**
                 * Get all relevant information for a user's profile
                 * @path id The ID of the relevant user
                 * @body application/json [UserCoursesDTO] The new list of Skills for the user
                 * @response 200 [UserProfileResponseDTO] was sent
                 * @response 400 Bad request
                 * @tag UserProfile
                 * */
                patch("/courses") {
                    val newCoursesList = call.receive<UserCoursesDTO>().courses
                    val userId =
                        call.parameters["userId"]?.toInt() ?: throw BadRequestException("Bad Request: Id missing")

                    requireSameIdOrAdmin(listOf(userId))

                    val responseDTO = service.syncUserCourses(userId, newCoursesList)
                    call.respond(HttpStatusCode.OK, responseDTO)
                }

            }
        }
    }

    }
