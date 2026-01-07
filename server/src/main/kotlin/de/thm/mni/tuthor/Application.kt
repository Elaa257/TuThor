package de.thm.mni.tuthor


import de.thm.mni.tuthor.university.UniversityController
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import org.jetbrains.exposed.v1.jdbc.Database


fun main() {

    Database.connect(
        url = "jdbc:postgresql://localhost:5432/mydb",
        driver = "org.postgresql.Driver",
        user = "myuser",
        password = "mypassword"
    )

        embeddedServer(Netty, port = SERVER_PORT, host = "0.0.0.0", module = Application::module)
        .start(wait = true)


}


fun Application.module() {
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
    routing {
        val universityController = UniversityController(this)
        universityController.routes()





            get("/") {
                call.respondText("Ktor: ${Greeting().greet()}")
            }


    }
}