package `fun`.nebulacoding.router

import `fun`.nebulacoding.handler.*
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import io.ktor.server.routing.route

fun Route.chargingStationRoutes() {
    route("/stations") {
        // Get all charging stations
        get {
            getAllChargingStations(call)
        }

        // Create a new charging station
        post {
            createChargingStation(call)
        }

        route("/{id}") {
            // Get a specific charging station
            get {
                getChargingStationById(call)
            }

            // Update a charging station
            put {
                updateChargingStation(call)
            }

            // Delete a charging station
            delete {
                deleteChargingStation(call)
            }
        }
    }
}