package `fun`.nebulacoding.config

import `fun`.nebulacoding.router.chargingStationRoutes
import `fun`.nebulacoding.schema.ChargingStationService
import io.ktor.http.*
import io.ktor.resources.*
import io.ktor.server.application.*
import io.ktor.server.plugins.statuspages.*
import io.ktor.server.resources.*
import io.ktor.server.resources.Resources
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.sse.*
import io.ktor.sse.*
import kotlinx.serialization.Serializable
import org.jetbrains.exposed.sql.Database

fun Application.configureRouting() {
    install(Resources)
    install(SSE)
    install(StatusPages) {
        exception<Throwable> { call, cause ->
            call.respondText(text = "500: $cause", status = HttpStatusCode.InternalServerError)
        }
    }
    
    // Initialize database service
    val database = environment.config.property("storage.jdbc.url").getString()
    val driver = environment.config.property("storage.jdbc.driver").getString()
    val user = environment.config.property("storage.jdbc.user").getString()
    val password = environment.config.property("storage.jdbc.password").getString()
    
    val db = Database.connect(
        url = database,
        driver = driver,
        user = user,
        password = password
    )
    
    val chargingStationService = ChargingStationService(db)
    
    routing {
        get("/") {
            call.respondText("Hello World!")
        }
        
        // Mount all charging station related routes
        chargingStationRoutes(chargingStationService)
    }
}