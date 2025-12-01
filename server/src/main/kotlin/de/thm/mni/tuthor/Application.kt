package de.thm.mni.tuthor

import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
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
        SchemaUtils.create(Tasks)
    }
    transaction {
        val task1 = Task.new {
            title = "New Task 1"
            description = "This is a description"
        }
    }
    transaction {
        val allTasks = Task.all()

        for (task in allTasks) {
            print(task.title)
        }
    }

    embeddedServer(Netty, port = SERVER_PORT, host = "0.0.0.0", module = Application::module)
        .start(wait = true)


}


fun Application.module() {
    routing {
        get("/") {
            call.respondText("Ktor: ${Greeting().greet()}")
        }

    }
}