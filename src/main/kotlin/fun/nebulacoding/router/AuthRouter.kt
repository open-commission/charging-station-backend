package `fun`.nebulacoding.router

import `fun`.nebulacoding.handler.loginUser
import `fun`.nebulacoding.handler.registerUser
import io.ktor.server.application.call
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import io.ktor.server.routing.route

fun Route.authRoutes() {
    route("/auth") {
        // 用户注册
        post("/register") {
            registerUser(call)
        }
        
        // 用户登录
        post("/login") {
            loginUser(call)
        }
    }
}