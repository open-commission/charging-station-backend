package `fun`.nebulacoding.router

import `fun`.nebulacoding.handler.*
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import io.ktor.server.routing.route

fun Route.alarmRecordRoutes() {
    route("/alarm-records") {
        // Get all alarm records
        get {
            getAllAlarmRecords(call)
        }

        // Create a new alarm record
        post {
            createAlarmRecord(call)
        }

        route("/{id}") {
            // Get a specific alarm record
            get {
                getAlarmRecordById(call)
            }

            // Update an alarm record (process alarm)
            put {
                updateAlarmRecord(call)
            }

            // Delete an alarm record
            delete {
                deleteAlarmRecord(call)
            }
        }
    }
}