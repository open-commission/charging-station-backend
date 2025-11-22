package `fun`.nebulacoding.config

import `fun`.nebulacoding.router.*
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
    
    routing {
        get("/") {
            call.respondText("Hello World!")
        }
        
        // Mount all charging station related routes
        chargingStationRoutes()
        chargingSessionRoutes()
        userRoutes()
        paymentRoutes()
        authRoutes()
        alarmConfigRoutes()
        alarmRecordRoutes()
    }
}