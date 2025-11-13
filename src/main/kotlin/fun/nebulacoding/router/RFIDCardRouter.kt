package `fun`.nebulacoding.router

import `fun`.nebulacoding.handler.*
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import io.ktor.server.routing.route

fun Route.rfidCardRoutes() {
    route("/cards") {
        // Get all RFID cards
        get {
            getAllRFIDCards(call)
        }

        // Create a new RFID card
        post {
            createRFIDCard(call)
        }

        route("/{id}") {
            // Get a specific RFID card
            get {
                getRFIDCardById(call)
            }

            // Update a RFID card
            put {
                updateRFIDCard(call)
            }

            // Delete a RFID card
            delete {
                deleteRFIDCard(call)
            }
        }
        
        // Get RFID card by card number
        get("/number/{cardNumber}") {
            getRFIDCardByNumber(call)
        }
    }
}