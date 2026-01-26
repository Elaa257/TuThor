package de.thm.mni.tuthor


import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import de.thm.mni.tuthor.auth.LoginController
import de.thm.mni.tuthor.chat.ChatController
import de.thm.mni.tuthor.chat.Chats
import de.thm.mni.tuthor.course.CourseController
import de.thm.mni.tuthor.course.Courses
import de.thm.mni.tuthor.fieldOfStudy.FieldOfStudyController
import de.thm.mni.tuthor.fieldOfStudy.FieldsOfStudy
import de.thm.mni.tuthor.helpers.HttpException
import de.thm.mni.tuthor.helpers.KeyLoader.Companion.loadPrivateKey
import de.thm.mni.tuthor.helpers.KeyLoader.Companion.loadPublicKey
import de.thm.mni.tuthor.helpers.PathNotFoundException
import de.thm.mni.tuthor.junctionTables.UserCourses
import de.thm.mni.tuthor.junctionTables.UserSkills
import de.thm.mni.tuthor.messages.Messages
import de.thm.mni.tuthor.profilePicture.ProfilePictureController

import de.thm.mni.tuthor.rating.RatingController
import de.thm.mni.tuthor.rating.Ratings
import de.thm.mni.tuthor.sessions.SessionController
import de.thm.mni.tuthor.sessions.Sessions
import de.thm.mni.tuthor.skills.SkillController
import de.thm.mni.tuthor.skills.Skills
import de.thm.mni.tuthor.university.Universities
import de.thm.mni.tuthor.university.UniversityController
import de.thm.mni.tuthor.user.UserController
import de.thm.mni.tuthor.user.Users
import de.thm.mni.tuthor.userProfile.UserProfileController
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.auth.Authentication
import io.ktor.server.auth.jwt.JWTPrincipal
import io.ktor.server.auth.jwt.jwt
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.plugins.cors.routing.CORS
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.plugins.swagger.swaggerUI
import io.ktor.server.request.path
import io.ktor.server.response.respond
import io.ktor.server.response.respondText
import io.ktor.server.routing.IgnoreTrailingSlash
import io.ktor.server.routing.get
import io.ktor.server.routing.route
import io.ktor.server.routing.routing
import io.ktor.server.websocket.WebSockets
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.engine.*
import io.ktor.server.http.content.staticFiles
import io.ktor.server.netty.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.plugins.cors.routing.*

import io.ktor.server.plugins.statuspages.*
import io.ktor.server.plugins.swagger.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import org.jetbrains.exposed.v1.exceptions.ExposedSQLException
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.SchemaUtils
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import java.io.File


fun main() {

    Database.connect(
        url = "jdbc:postgresql://localhost:5432/mydb",
        driver = "org.postgresql.Driver",
        user = "myuser",
        password = "mypassword"
    )
    transaction {
        SchemaUtils.create(Universities)
        SchemaUtils.create(Users)
        SchemaUtils.create(FieldsOfStudy)
        SchemaUtils.create(Courses)
        SchemaUtils.create(Skills)
        SchemaUtils.create(Ratings)
        SchemaUtils.create(UserSkills)
        SchemaUtils.create(UserCourses)
        SchemaUtils.create(Sessions)
        SchemaUtils.create(Chats)
        SchemaUtils.create(Messages)
    }

        embeddedServer(Netty, port = SERVER_PORT, host = "0.0.0.0", module = Application::module)
        .start(wait = true)


}


fun Application.module() {
    val publicKey = loadPublicKey("server/src/main/resources/public.pem")
    val privateKey = loadPrivateKey("server/src/main/resources/private.pem")

    val jwtIssuer = "de.thm.mni.tuthor"
    val jwtAudience = "tuthor-users"

    install(StatusPages) {

        status(HttpStatusCode.OK) { _, _ ->
            // ignore normal 200 responses
        }
        exception<ExposedSQLException> { call, ex ->
            // Unwrap the root cause
            val root = generateSequence(ex as Throwable) { it.cause }.lastOrNull() ?: ex

            when {
                root.message?.contains("duplicate key") == true -> {
                    call.respond(HttpStatusCode.Conflict, "Request violates Unique constraint.")
                }
                else -> {
                    call.respond(HttpStatusCode.InternalServerError, "Database error: ${root.message}")
                }
            }
        }

        exception<HttpException> { call, ex ->
            call.response.status(ex.statusCode)
            call.respond( "Error: ${ex.message}")
        }
        exception<Throwable> { call, ex ->
            call.respond(HttpStatusCode.InternalServerError, "Unexpected error: ${ex.message}")
        }
    }


    install(IgnoreTrailingSlash)
    install(ContentNegotiation) {
        json(Json {
            prettyPrint = true
            encodeDefaults = true
            isLenient = true
            serializersModule = SerializersModule {
            }
        })

        clearIgnoredTypes()
    }


    install(CORS) {
        anyHost()
        allowHeader(HttpHeaders.ContentType)
    }
    install(Authentication) {
        jwt {
            realm = "tuthor-app"
            verifier(
                JWT.require(Algorithm.RSA256(publicKey, null))
                    .withIssuer(jwtIssuer)
                    .withAudience(jwtAudience)
                    .build()
            )
            validate { credential ->
                if (credential.payload.audience.contains(jwtAudience)) {
                    JWTPrincipal(credential.payload)
                } else null
            }
        }
    }

    install(WebSockets) {
        java.time.Duration.ofSeconds(15)
        java.time.Duration.ofSeconds(30)
        maxFrameSize = Long.MAX_VALUE
        masking = false
    }



    routing {
        swaggerUI(path = "swagger", swaggerFile = "server/build/openapi/open-api.json")
        val universityController = UniversityController(this)
        universityController.routes()
        val userController = UserController(this)
        userController.routes()
        val fieldOfStudyController = FieldOfStudyController(this)
        fieldOfStudyController.routes()
        val courseController = CourseController(this)
        courseController.routes()
        val skillController = SkillController(this)
        skillController.routes()
        val ratingController = RatingController(this)
        ratingController.routes()
        val sessionController = SessionController(this)
        sessionController.routes()
        val loginController = LoginController(this,privateKey)
        loginController.login()
        loginController.register()
        val userProfileController = UserProfileController(this)
        userProfileController.routes()
        val chatController = ChatController(this)
        chatController.routes()
        val profilePictureController = ProfilePictureController(this)
        profilePictureController.upload()
        staticFiles("/profile-pics", File("uploads"))





            get("/") {
                call.respondText("Ktor: ${Greeting().greet()}")
            }

       route("{...}"){
           handle{
               throw PathNotFoundException(call.request.path())
           }
       }


    }
}