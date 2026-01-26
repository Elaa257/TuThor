package de.thm.mni.tuthor.profilePicture

import de.thm.mni.tuthor.auth.getAuthenticatedUser
import de.thm.mni.tuthor.user.User
import de.thm.mni.tuthor.user.UserRepo
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.PartData
import io.ktor.http.content.forEachPart
import io.ktor.server.auth.authenticate
import io.ktor.server.request.receiveMultipart
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import io.ktor.server.routing.route
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

class ProfilePictureController(val route : Route) {
    val path = "/profile-picture"
    val service = ProfilePictureService()
    fun upload(){
        route.route(path){
            authenticate {
                post() {
                   val userId = getAuthenticatedUser().id
                    val multipart = call.receiveMultipart()
                    var success = false

                    multipart.forEachPart { part ->
                        if (part is PartData.FileItem) {
                            // provider() returns ByteReadChannel
                            val channel = part.provider()

                            service.saveImage(userId, channel)
                            success = true
                        }
                        part.dispose()
                    }

                    if (success) {
                        call.respond(HttpStatusCode.OK, "Upload successful")
                    } else {
                        call.respond(HttpStatusCode.BadRequest, "No file found in request")
                    }
                }




            }
        }
    }


}