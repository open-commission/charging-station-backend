package `fun`.nebulacoding.router

import `fun`.nebulacoding.handler.*
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import io.ktor.server.routing.route

fun Route.alarmConfigRoutes() {
    route("/alarm-configs") {
        // Get all alarm configs
        get {
            getAllAlarmConfigs(call)
        }

        // Create a new alarm config
        post {
            createAlarmConfig(call)
        }

        route("/{id}") {
            // Get a specific alarm config
            get {
                getAlarmConfigById(call)
            }

            // Update an alarm config
            put {
                updateAlarmConfig(call)
            }

            // Delete an alarm config
            delete {
                deleteAlarmConfig(call)
            }
        }
    }
}