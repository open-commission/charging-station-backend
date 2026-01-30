package `fun`.nebulacoding.config

import `fun`.nebulacoding.router.*
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.plugins.statuspages.*
import io.ktor.server.resources.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.sse.*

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

        // 认证相关路由不需要认证
        authRoutes()

        // 受保护的路由 - 需要JWT认证
        authenticate("auth-jwt") {
            // Mount all charging station related routes
            chargingStationRoutes()
            chargingSessionRoutes()
            userRoutes()
            paymentRoutes()
            alarmConfigRoutes()
            alarmRecordRoutes()
        }
    }
}