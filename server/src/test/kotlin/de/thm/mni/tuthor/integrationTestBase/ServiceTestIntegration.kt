package de.thm.mni.tuthor.integrationTestBase

import de.thm.mni.tuthor.user.basic.models.User
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertNotNull

open class ServiceTestIntegration {
    companion object {
        lateinit var db: Database
        var initialized = false

        fun initDatabase() {
            if (!initialized) {
                db = Database.connect(
                    url = "jdbc:postgresql://localhost:5433/mydb",
                    driver = "org.postgresql.Driver",
                    user = "myuser",
                    password = "mypassword"
                )
                initialized = true
            }
        }
    }

    @BeforeTest
    open fun setup() {
        initDatabase()
        // Optionally, clear tables or run SQL initialization here
    }

    @Test
    fun databaseConnected() {
        transaction(db) {
            // Ensure there is a connection and we can query the User table
            val users = User.all().toList()
            assertNotNull(users)
        }
    }

}
