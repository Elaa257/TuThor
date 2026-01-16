package de.thm.mni.tuthor


import de.thm.mni.tuthor.course.CourseController
import de.thm.mni.tuthor.course.Courses
import de.thm.mni.tuthor.fieldOfStudy.FieldOfStudyController
import de.thm.mni.tuthor.fieldOfStudy.FieldsOfStudy
import de.thm.mni.tuthor.junctionTables.UserSkills
import de.thm.mni.tuthor.rating.RatingController
import de.thm.mni.tuthor.rating.Ratings
import de.thm.mni.tuthor.sessions.SessionController
import de.thm.mni.tuthor.sessions.Sessions
import de.thm.mni.tuthor.skills.SkillController
import de.thm.mni.tuthor.skills.Skills
import de.thm.mni.tuthor.templates.HttpException
import de.thm.mni.tuthor.templates.PathNotFoundException
import de.thm.mni.tuthor.university.Universities
import de.thm.mni.tuthor.university.UniversityController
import de.thm.mni.tuthor.user.UserController
import de.thm.mni.tuthor.user.Users
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.plugins.cors.routing.CORS
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.plugins.swagger.swaggerUI
import io.ktor.server.request.path
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import org.jetbrains.exposed.v1.exceptions.ExposedSQLException
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.SchemaUtils
import org.jetbrains.exposed.v1.jdbc.transactions.transaction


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
    SchemaUtils.create(Sessions)

}

        embeddedServer(Netty, port = SERVER_PORT, host = "0.0.0.0", module = Application::module)
        .start(wait = true)


}


fun Application.module() {
    install(StatusPages) {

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