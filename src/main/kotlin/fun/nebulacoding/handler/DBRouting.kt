package `fun`.nebulacoding.handler

import `fun`.nebulacoding.schema.ExposedUser
import `fun`.nebulacoding.schema.UserService
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.ApplicationCall
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import kotlin.text.toInt

fun Route.userRoutes(userService: UserService) {
    // Create user
    post("/users") {
        val user = call.receive<ExposedUser>()
        val id = userService.create(user)
        call.respond(HttpStatusCode.Created, id)
    }

    // Read user
    get("/users/{id}") {
        val id = call.parameters["id"]?.toInt() ?: throw IllegalArgumentException("Invalid ID")
        val user = userService.read(id)
        if (user != null) {
            call.respond(HttpStatusCode.OK, user)
        } else {
            call.respond(HttpStatusCode.NotFound)
        }
    }

    // Update user
    put("/users/{id}") {
        val id = call.parameters["id"]?.toInt() ?: throw IllegalArgumentException("Invalid ID")
        val user = call.receive<ExposedUser>()
        userService.update(id, user)
        call.respond(HttpStatusCode.OK)
    }

    // Delete user
    delete("/users/{id}") {
        val id = call.parameters["id"]?.toInt() ?: throw IllegalArgumentException("Invalid ID")
        userService.delete(id)
        call.respond(HttpStatusCode.OK)
    }
}