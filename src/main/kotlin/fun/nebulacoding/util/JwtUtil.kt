package `fun`.nebulacoding.util

import `fun`.nebulacoding.schema.User
import `fun`.nebulacoding.schema.UserRole
import `fun`.nebulacoding.schema.Users
import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import com.auth0.jwt.exceptions.JWTVerificationException
import io.ktor.server.auth.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.transactions.transaction
import java.util.*

/**
 * 从请求中提取JWT令牌
 */
fun ApplicationRequest.extractJwtFromCookie(): String? {
    val cookieValue = cookies["auth_token"]
    return if (!cookieValue.isNullOrEmpty()) cookieValue else null
}

/**
 * 验证JWT令牌并获取用户信息
 */
suspend fun verifyJwtAndGetUser(jwtToken: String?): Pair<User?, Boolean> {
    if (jwtToken.isNullOrEmpty()) {
        return Pair(null, false)
    }

    try {
        val jwtSecret = System.getenv("JWT_SECRET") ?: "secret"
        val jwtAudience = System.getenv("JWT_AUDIENCE") ?: "jwt-audience"
        val jwtDomain = System.getenv("JWT_ISSUER") ?: "https://jwt-provider-domain/"

        val verifiedToken = JWT.require(Algorithm.HMAC256(jwtSecret))
            .withAudience(jwtAudience)
            .withIssuer(jwtDomain)
            .build()
            .verify(jwtToken)

        val userId = verifiedToken.getClaim("userId").asInt()

        val user = transaction {
            Users.selectAll().where { Users.id eq userId }.firstOrNull()?.let { row ->
                User(
                    id = row[Users.id],
                    username = row[Users.username],
                    uuid = row[Users.uuid],
                    email = row[Users.email],
                    phone = row[Users.phone],
                    fullName = row[Users.fullName],
                    role = UserRole.valueOf(row[Users.role]),
                    balance = row[Users.balance],
                    createdAt = row[Users.createdAt],
                    updatedAt = row[Users.updatedAt]
                )
            }
        }

        return Pair(user, true)
    } catch (e: JWTVerificationException) {
        println("JWT verification failed: ${e.message}")
        return Pair(null, false)
    } catch (e: Exception) {
        println("Error verifying JWT: ${e.message}")
        return Pair(null, false)
    }
}

/**
 * 生成JWT令牌
 */
fun generateJwtToken(user: User): String {
    val jwtAudience = System.getenv("JWT_AUDIENCE") ?: "jwt-audience"
    val jwtDomain = System.getenv("JWT_ISSUER") ?: "https://jwt-provider-domain/"
    val jwtSecret = System.getenv("JWT_SECRET") ?: "secret"

    return JWT.create()
        .withAudience(jwtAudience)
        .withIssuer(jwtDomain)
        .withClaim("userId", user.id)
        .withClaim("username", user.username)
        .withClaim("role", user.role.name)
        .withExpiresAt(Date(System.currentTimeMillis() + 3600000)) // 1小时后过期
        .sign(Algorithm.HMAC256(jwtSecret))
}

/**
 * 重定向到SSO认证中心
 */
suspend fun RoutingCall.redirectToSso(currentUri: String) {
    val clientId = System.getenv("SSO_CLIENT_ID") ?: "your_client_id"
    val callbackUrl = currentUri // 使用当前URI作为回调地址

    val ssoRedirectUrl = buildString {
        append(System.getenv("SSO_AUTH_URL") ?: "http://localhost:8080/sso/auth")
        append("?client_id=").append(clientId)
        append("&redirect_uri=").append(callbackUrl)
        append("&response_type=code")
    }

    respondRedirect(ssoRedirectUrl)
}