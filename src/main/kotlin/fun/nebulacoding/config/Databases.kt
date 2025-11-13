package `fun`.nebulacoding.config

import io.ktor.server.application.*
import org.jetbrains.exposed.sql.Database

fun Application.configureDatabases() {
    val database = environment.config.property("storage.jdbc.url").getString()
    val driver = environment.config.property("storage.jdbc.driver").getString()
    val user = environment.config.property("storage.jdbc.user").getString()
    val password = environment.config.property("storage.jdbc.password").getString()
    
    Database.connect(
        url = database,
        driver = driver,
        user = user,
        password = password
    )
}