package `fun`.nebulacoding.router

import `fun`.nebulacoding.handler.*
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route

fun Route.paymentRoutes() {
    route("/payments") {
        // Get all payment records
        get {
            getAllPaymentRecords(call)
        }

        // Create a new payment record
        post {
            createPaymentRecord(call)
        }

        route("/{id}") {
            // Get a specific payment record
            get {
                getPaymentRecordById(call)
            }
        }
        
        // Get payment records by user ID
        get("/user/{userId}") {
            getPaymentRecordsByUserId(call)
        }
    }
}