package `fun`.nebulacoding.handler

import `fun`.nebulacoding.schema.User
import `fun`.nebulacoding.schema.UserRole
import `fun`.nebulacoding.schema.Users
import `fun`.nebulacoding.util.ResponseUtil
import `fun`.nebulacoding.util.generateJwtToken
import `fun`.nebulacoding.util.verifyJwtAndGetUser
import io.ktor.http.Cookie
import io.ktor.server.application.ApplicationCall
import io.ktor.server.plugins.origin
import io.ktor.server.request.path
import io.ktor.server.response.respond
import io.ktor.server.response.respondRedirect
import io.ktor.server.response.respondText
import io.ktor.server.util.*
import kotlinx.datetime.toKotlinLocalDateTime
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.transactions.transaction
import java.time.LocalDateTime
import java.util.*

/**
 * SSO认证处理函数
 */
suspend fun handleSsoAuth(call: ApplicationCall) {
    val ssoClientId = call.request.queryParameters["client_id"] ?: ""
    val redirectUri = call.request.queryParameters["redirect_uri"] ?: ""

    if (ssoClientId.isEmpty() || redirectUri.isEmpty()) {
        call.respondText(
            text = "Missing client_id or redirect_uri",
            status = io.ktor.http.HttpStatusCode.BadRequest
        )
        return
    }

    // 重定向到SSO认证中心
    val ssoUrl = buildString {
        append(System.getenv("SSO_AUTH_URL") ?: "http://localhost:8080/sso/auth")
        append("?client_id=").append(ssoClientId)
        append("&redirect_uri=").append(redirectUri)
        append("&response_type=code")
    }

    call.respondRedirect(ssoUrl)
}

/**
 * SSO回调处理函数
 */
suspend fun handleSsoCallback(call: ApplicationCall) {
    val code = call.request.queryParameters["code"]
    val error = call.request.queryParameters["error"]

    if (!error.isNullOrEmpty()) {
        call.respondText(
            text = "SSO authentication failed: $error",
            status = io.ktor.http.HttpStatusCode.BadRequest
        )
        return
    }

    if (code.isNullOrEmpty()) {
        call.respondText(
            "Missing authorization code",
            status = io.ktor.http.HttpStatusCode.BadRequest
        )
        return
    }

    try {
        // 这里应该向SSO认证中心发起请求获取用户信息
        // 为了演示，我们模拟从SSO获取的用户信息
        val username = call.request.queryParameters["username"] ?: "temp_user"
        val userUuid = call.request.queryParameters["user_uuid"] ?: UUID.randomUUID().toString()
        val roleStr = call.request.queryParameters["role"] ?: "USER"

        // 根据UUID查找用户，如果不存在则创建新用户
        val user = findOrCreateUser(username, userUuid, roleStr)

        if (user != null) {
            // 生成JWT并设置Cookie
            val jwtToken = generateJwtToken(user)

            // 设置JWT到Cookie
            call.response.cookies.append(
                Cookie(
                    name = "auth_token",
                    value = jwtToken,
                    maxAge = 3600, // 1小时
                    path = "/",
                    httpOnly = true,
                    secure = false, // 在开发环境中设为false，生产环境应为true
                )
            )

            // 重定向到原始页面
            val redirectUri = call.request.queryParameters["redirect_uri"] ?: "/"
            call.respondRedirect(redirectUri)
        } else {
            call.respondText(
                "Failed to create or find user",
                status = io.ktor.http.HttpStatusCode.InternalServerError
            )
        }
    } catch (e: Exception) {
        e.printStackTrace()
        call.respondText(
            "Authentication failed: ${e.message}",
            status = io.ktor.http.HttpStatusCode.InternalServerError
        )
    }
}

/**
 * 验证JWT并获取用户信息
 */
suspend fun validateJwtAndGetUser(call: ApplicationCall) {
    val token = call.request.cookies["auth_token"]

    if (token.isNullOrEmpty()) {
        // 如果没有token，则重定向到SSO认证
        redirectToSso(call)
        return
    }

    try {
        val (user, isValid) = verifyJwtAndGetUser(token)

        if (isValid && user != null) {
            call.respond(ResponseUtil.success(user))
        } else {
            // Token无效或过期，重定向到SSO
            redirectToSso(call)
        }
    } catch (e: Exception) {
        e.printStackTrace()
        // Token无效或过期，重定向到SSO
        redirectToSso(call)
    }
}

/**
 * 重定向到SSO认证中心
 */
private suspend fun redirectToSso(call: ApplicationCall) {
    val clientId = System.getenv("SSO_CLIENT_ID") ?: "your_client_id"
    val currentPath = call.request.origin.run {
        "${scheme}://${serverHost}:${serverPort}${call.request.path()}"
    }

    val ssoRedirectUrl = buildString {
        append(System.getenv("SSO_AUTH_URL") ?: "http://localhost:8080/sso/auth")
        append("?client_id=").append(clientId)
        append("&redirect_uri=").append(currentPath)
        append("&response_type=code")
    }

    call.respondRedirect(ssoRedirectUrl)
}

/**
 * 查找或创建用户
 */
private suspend fun findOrCreateUser(username: String, uuid: String, roleStr: String): User? {
    return transaction {
        // 首先尝试根据UUID查找用户（使用用户名字段存储UUID）
        var user = Users.selectAll().where { Users.username eq uuid }.firstOrNull()

        if (user != null) {
            // 更新用户信息
            Users.update({ Users.username eq uuid }) {
                it[Users.username] = username
                it[Users.updatedAt] = LocalDateTime.now().toKotlinLocalDateTime()
            }

            user = Users.selectAll().where { Users.username eq uuid }.firstOrNull()
        } else {
            // 尝试根据用户名查找用户
            user = Users.selectAll().where { Users.username eq username }.firstOrNull()

            if (user == null) {
                // 创建新用户
                val newUser = User(
                    username = username,
                    uuid = uuid,
                    email = "",
                    phone = "",
                    fullName = username,
                    role = try {
                        UserRole.valueOf(roleStr.uppercase())
                    } catch (e: IllegalArgumentException) {
                        UserRole.USER
                    },
                    balance = 0.0
                )

                val id = Users.insert {
                    it[Users.username] = newUser.username
                    it[Users.uuid] = newUser.uuid
                    it[Users.email] = newUser.email
                    it[Users.phone] = newUser.phone
                    it[Users.fullName] = newUser.fullName
                    it[Users.role] = newUser.role.name
                    it[Users.balance] = newUser.balance
                    it[Users.createdAt] = LocalDateTime.now().toKotlinLocalDateTime()
                    it[Users.updatedAt] = LocalDateTime.now().toKotlinLocalDateTime()
                }[Users.id]

                user = Users.selectAll().where { Users.id eq id }.firstOrNull()
            }
        }

        if (user != null) {
            User(
                id = user[Users.id],
                username = user[Users.username],
                uuid = user[Users.uuid],
                email = user[Users.email],
                phone = user[Users.phone],
                fullName = user[Users.fullName],
                role = UserRole.valueOf(user[Users.role]),
                balance = user[Users.balance],
                createdAt = user[Users.createdAt],
                updatedAt = user[Users.updatedAt]
            )
        } else {
            null
        }
    }
}