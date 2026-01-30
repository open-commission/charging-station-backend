package `fun`.nebulacoding.config

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.request.uri
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Application.configureSecurity() {
    // 从环境变量或默认值获取JWT配置
    val jwtAudience = System.getenv("JWT_AUDIENCE") ?: "jwt-audience"
    val jwtDomain = System.getenv("JWT_ISSUER") ?: "https://jwt-provider-domain/"
    val jwtRealm = System.getenv("JWT_REALM") ?: "ktor sample app"
    val jwtSecret = System.getenv("JWT_SECRET") ?: "secret"
    
    authentication {
        jwt("auth-jwt") {
            realm = jwtRealm
            verifier(
                JWT
                    .require(Algorithm.HMAC256(jwtSecret))
                    .withAudience(jwtAudience)
                    .withIssuer(jwtDomain)
                    .build()
            )
            validate { credential ->
                if (credential.payload.audience.contains(jwtAudience)) {
                    JWTPrincipal(credential.payload)
                } else {
                    null
                }
            }
            challenge { _, _ ->
                // 当JWT验证失败时，重定向到SSO认证
                call.respondRedirect("${System.getenv("SSO_AUTH_URL") ?: "http://localhost:8080/sso/auth"}?client_id=${System.getenv("SSO_CLIENT_ID") ?: "your_client_id"}&redirect_uri=${call.request.uri}")
            }
        }
    }
}