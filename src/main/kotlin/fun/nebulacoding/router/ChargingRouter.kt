package `fun`.nebulacoding.router

import `fun`.nebulacoding.schema.*
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.call
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.*
import java.lang.IllegalArgumentException

fun Route.chargingStationRoutes(chargingStationService: ChargingStationService) {
    route("/stations") {
        // Get all charging stations
        get {
            try {
                val stations = chargingStationService.getAllChargingStations()
                call.respond(HttpStatusCode.OK, stations)
            } catch (e: Exception) {
                call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Failed to retrieve charging stations"))
            }
        }

        // Create a new charging station
        post {
            try {
                val station = call.receive<ChargingStation>()
                val id = chargingStationService.createChargingStation(station)
                call.respond(HttpStatusCode.Created, mapOf("id" to id))
            } catch (e: Exception) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid charging station data"))
            }
        }

        route("/{id}") {
            // Get a specific charging station
            get {
                try {
                    val id = call.parameters["id"]?.toInt() ?: throw IllegalArgumentException("Invalid ID")
                    val station = chargingStationService.getChargingStationById(id)
                    if (station != null) {
                        call.respond(HttpStatusCode.OK, station)
                    } else {
                        call.respond(HttpStatusCode.NotFound, mapOf("error" to "Charging station not found"))
                    }
                } catch (e: Exception) {
                    call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid ID"))
                }
            }

            // Update a charging station
            put {
                try {
                    val id = call.parameters["id"]?.toInt() ?: throw IllegalArgumentException("Invalid ID")
                    val station = call.receive<ChargingStation>()
                    val updated = chargingStationService.updateChargingStation(id, station)
                    if (updated) {
                        call.respond(HttpStatusCode.OK, mapOf("message" to "Charging station updated successfully"))
                    } else {
                        call.respond(HttpStatusCode.NotFound, mapOf("error" to "Charging station not found"))
                    }
                } catch (e: Exception) {
                    call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid data or ID"))
                }
            }

            // Delete a charging station
            delete {
                try {
                    val id = call.parameters["id"]?.toInt() ?: throw IllegalArgumentException("Invalid ID")
                    val deleted = chargingStationService.deleteChargingStation(id)
                    if (deleted) {
                        call.respond(HttpStatusCode.OK, mapOf("message" to "Charging station deleted successfully"))
                    } else {
                        call.respond(HttpStatusCode.NotFound, mapOf("error" to "Charging station not found"))
                    }
                } catch (e: Exception) {
                    call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid ID"))
                }
            }
        }
    }

    route("/sessions") {
        // Get all charging sessions
        get {
            try {
                val sessions = chargingStationService.getAllChargingSessions()
                call.respond(HttpStatusCode.OK, sessions)
            } catch (e: Exception) {
                call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Failed to retrieve charging sessions"))
            }
        }

        // Create a new charging session
        post {
            try {
                val session = call.receive<ChargingSession>()
                val id = chargingStationService.createChargingSession(session)
                call.respond(HttpStatusCode.Created, mapOf("id" to id))
            } catch (e: Exception) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid charging session data"))
            }
        }

        route("/{id}") {
            // Get a specific charging session
            get {
                try {
                    val id = call.parameters["id"]?.toInt() ?: throw IllegalArgumentException("Invalid ID")
                    val session = chargingStationService.getChargingSessionById(id)
                    if (session != null) {
                        call.respond(HttpStatusCode.OK, session)
                    } else {
                        call.respond(HttpStatusCode.NotFound, mapOf("error" to "Charging session not found"))
                    }
                } catch (e: Exception) {
                    call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid ID"))
                }
            }

            // Update a charging session
            put {
                try {
                    val id = call.parameters["id"]?.toInt() ?: throw IllegalArgumentException("Invalid ID")
                    val session = call.receive<ChargingSession>()
                    val updated = chargingStationService.updateChargingSession(id, session)
                    if (updated) {
                        call.respond(HttpStatusCode.OK, mapOf("message" to "Charging session updated successfully"))
                    } else {
                        call.respond(HttpStatusCode.NotFound, mapOf("error" to "Charging session not found"))
                    }
                } catch (e: Exception) {
                    call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid data or ID"))
                }
            }
        }
        
        // Get active sessions by station ID
        get("/station/{stationId}") {
            try {
                val stationId = call.parameters["stationId"]?.toInt() ?: throw IllegalArgumentException("Invalid station ID")
                val sessions = chargingStationService.getActiveSessionsByStationId(stationId)
                call.respond(HttpStatusCode.OK, sessions)
            } catch (e: Exception) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid station ID"))
            }
        }
    }

    route("/cards") {
        // Get all RFID cards
        get {
            try {
                val cards = chargingStationService.getAllRFIDCards()
                call.respond(HttpStatusCode.OK, cards)
            } catch (e: Exception) {
                call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Failed to retrieve RFID cards"))
            }
        }

        // Create a new RFID card
        post {
            try {
                val card = call.receive<RFIDCard>()
                val id = chargingStationService.createRFIDCard(card)
                call.respond(HttpStatusCode.Created, mapOf("id" to id))
            } catch (e: Exception) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid RFID card data"))
            }
        }

        route("/{id}") {
            // Get a specific RFID card
            get {
                try {
                    val id = call.parameters["id"]?.toInt() ?: throw IllegalArgumentException("Invalid ID")
                    val card = chargingStationService.getRFIDCardById(id)
                    if (card != null) {
                        call.respond(HttpStatusCode.OK, card)
                    } else {
                        call.respond(HttpStatusCode.NotFound, mapOf("error" to "RFID card not found"))
                    }
                } catch (e: Exception) {
                    call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid ID"))
                }
            }

            // Update a RFID card
            put {
                try {
                    val id = call.parameters["id"]?.toInt() ?: throw IllegalArgumentException("Invalid ID")
                    val card = call.receive<RFIDCard>()
                    val updated = chargingStationService.updateRFIDCard(id, card)
                    if (updated) {
                        call.respond(HttpStatusCode.OK, mapOf("message" to "RFID card updated successfully"))
                    } else {
                        call.respond(HttpStatusCode.NotFound, mapOf("error" to "RFID card not found"))
                    }
                } catch (e: Exception) {
                    call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid data or ID"))
                }
            }

            // Delete a RFID card
            delete {
                try {
                    val id = call.parameters["id"]?.toInt() ?: throw IllegalArgumentException("Invalid ID")
                    val deleted = chargingStationService.deleteRFIDCard(id)
                    if (deleted) {
                        call.respond(HttpStatusCode.OK, mapOf("message" to "RFID card deleted successfully"))
                    } else {
                        call.respond(HttpStatusCode.NotFound, mapOf("error" to "RFID card not found"))
                    }
                } catch (e: Exception) {
                    call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid ID"))
                }
            }
        }
        
        // Get RFID card by card number
        get("/number/{cardNumber}") {
            try {
                val cardNumber = call.parameters["cardNumber"] ?: throw IllegalArgumentException("Invalid card number")
                val card = chargingStationService.getRFIDCardByNumber(cardNumber)
                if (card != null) {
                    call.respond(HttpStatusCode.OK, card)
                } else {
                    call.respond(HttpStatusCode.NotFound, mapOf("error" to "RFID card not found"))
                }
            } catch (e: Exception) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid card number"))
            }
        }
    }

    route("/users") {
        // Get all users
        get {
            try {
                val users = chargingStationService.getAllUsers()
                call.respond(HttpStatusCode.OK, users)
            } catch (e: Exception) {
                call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Failed to retrieve users"))
            }
        }

        // Create a new user
        post {
            try {
                val user = call.receive<User>()
                val id = chargingStationService.createUser(user)
                call.respond(HttpStatusCode.Created, mapOf("id" to id))
            } catch (e: Exception) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid user data"))
            }
        }

        route("/{id}") {
            // Get a specific user
            get {
                try {
                    val id = call.parameters["id"]?.toInt() ?: throw IllegalArgumentException("Invalid ID")
                    val user = chargingStationService.getUserById(id)
                    if (user != null) {
                        call.respond(HttpStatusCode.OK, user)
                    } else {
                        call.respond(HttpStatusCode.NotFound, mapOf("error" to "User not found"))
                    }
                } catch (e: Exception) {
                    call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid ID"))
                }
            }

            // Update a user
            put {
                try {
                    val id = call.parameters["id"]?.toInt() ?: throw IllegalArgumentException("Invalid ID")
                    val user = call.receive<User>()
                    val updated = chargingStationService.updateUser(id, user)
                    if (updated) {
                        call.respond(HttpStatusCode.OK, mapOf("message" to "User updated successfully"))
                    } else {
                        call.respond(HttpStatusCode.NotFound, mapOf("error" to "User not found"))
                    }
                } catch (e: Exception) {
                    call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid data or ID"))
                }
            }

            // Delete a user
            delete {
                try {
                    val id = call.parameters["id"]?.toInt() ?: throw IllegalArgumentException("Invalid ID")
                    val deleted = chargingStationService.deleteUser(id)
                    if (deleted) {
                        call.respond(HttpStatusCode.OK, mapOf("message" to "User deleted successfully"))
                    } else {
                        call.respond(HttpStatusCode.NotFound, mapOf("error" to "User not found"))
                    }
                } catch (e: Exception) {
                    call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid ID"))
                }
            }
        }
        
        // Get user by username
        get("/username/{username}") {
            try {
                val username = call.parameters["username"] ?: throw IllegalArgumentException("Invalid username")
                val user = chargingStationService.getUserByUsername(username)
                if (user != null) {
                    call.respond(HttpStatusCode.OK, user)
                } else {
                    call.respond(HttpStatusCode.NotFound, mapOf("error" to "User not found"))
                }
            } catch (e: Exception) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid username"))
            }
        }
    }

    route("/payments") {
        // Get all payment records
        get {
            try {
                val payments = chargingStationService.getAllPaymentRecords()
                call.respond(HttpStatusCode.OK, payments)
            } catch (e: Exception) {
                call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Failed to retrieve payment records"))
            }
        }

        // Create a new payment record
        post {
            try {
                val record = call.receive<PaymentRecord>()
                val id = chargingStationService.createPaymentRecord(record)
                call.respond(HttpStatusCode.Created, mapOf("id" to id))
            } catch (e: Exception) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid payment record data"))
            }
        }

        route("/{id}") {
            // Get a specific payment record
            get {
                try {
                    val id = call.parameters["id"]?.toInt() ?: throw IllegalArgumentException("Invalid ID")
                    val record = chargingStationService.getPaymentRecordById(id)
                    if (record != null) {
                        call.respond(HttpStatusCode.OK, record)
                    } else {
                        call.respond(HttpStatusCode.NotFound, mapOf("error" to "Payment record not found"))
                    }
                } catch (e: Exception) {
                    call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid ID"))
                }
            }
        }
        
        // Get payment records by user ID
        get("/user/{userId}") {
            try {
                val userId = call.parameters["userId"]?.toInt() ?: throw IllegalArgumentException("Invalid user ID")
                val records = chargingStationService.getPaymentRecordsByUserId(userId)
                call.respond(HttpStatusCode.OK, records)
            } catch (e: Exception) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid user ID"))
            }
        }
    }
}