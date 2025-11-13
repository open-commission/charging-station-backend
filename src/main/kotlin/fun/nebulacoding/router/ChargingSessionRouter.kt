package `fun`.nebulacoding.router

import `fun`.nebulacoding.handler.*
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import io.ktor.server.routing.route

fun Route.chargingSessionRoutes() {
    route("/sessions") {
        // Get all charging sessions
        get {
            getAllChargingSessions(call)
        }

        // Create a new charging session
        post {
            createChargingSession(call)
        }

        route("/{id}") {
            // Get a specific charging session
            get {
                getChargingSessionById(call)
            }

            // Update a charging session
            put {
                updateChargingSession(call)
            }
        }
        
        // Get active sessions by station ID
        get("/station/{stationId}") {
            getActiveSessionsByStationId(call)
        }
    }
}