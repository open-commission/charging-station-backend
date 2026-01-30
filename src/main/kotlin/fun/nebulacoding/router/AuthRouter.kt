package `fun`.nebulacoding.router

import `fun`.nebulacoding.handler.*
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route

fun Route.authRoutes() {
    route("/auth") {
        // SSO认证入口
        get("/sso") {
            handleSsoAuth(call)
        }
        
        // SSO回调处理
        get("/sso/callback") {
            handleSsoCallback(call)
        }
        
        // 验证当前用户JWT
        get("/current-user") {
            validateJwtAndGetUser(call)
        }
    }
}