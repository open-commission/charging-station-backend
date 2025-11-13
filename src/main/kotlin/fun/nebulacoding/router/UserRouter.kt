package `fun`.nebulacoding.router

import `fun`.nebulacoding.handler.*
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import io.ktor.server.routing.route

fun Route.userRoutes() {
    route("/users") {
        // Get all users
        get {
            getAllUsers(call)
        }

        // Create a new user
        post {
            createUser(call)
        }

        route("/{id}") {
            // Get a specific user
            get {
                getUserById(call)
            }

            // Update a user
            put {
                updateUser(call)
            }

            // Delete a user
            delete {
                deleteUser(call)
            }
        }
        
        // Get user by username
        get("/username/{username}") {
            getUserByUsername(call)
        }
    }
}