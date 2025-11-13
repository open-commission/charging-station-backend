package `fun`.nebulacoding.config

import `fun`.nebulacoding.router.userRoutes
import `fun`.nebulacoding.schema.UserService
import io.ktor.server.application.*
import io.ktor.server.routing.*
import org.jetbrains.exposed.sql.Database

fun Application.configureDatabases() {
    val database = Database.connect(
        url = "jdbc:h2:mem:test;DB_CLOSE_DELAY=-1",
        user = "root",
        driver = "org.h2.Driver",
        password = "",
    )
    val userService = UserService(database)
    routing {
        userRoutes(userService)
    }
}
