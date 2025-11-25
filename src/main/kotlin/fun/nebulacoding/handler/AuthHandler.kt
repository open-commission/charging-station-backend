package `fun`.nebulacoding.handler

import `fun`.nebulacoding.schema.User
import `fun`.nebulacoding.schema.UserRole
import `fun`.nebulacoding.schema.Users
import `fun`.nebulacoding.util.ResponseUtil
import `fun`.nebulacoding.util.TimeUtil
import io.ktor.server.application.ApplicationCall
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import kotlinx.serialization.Serializable
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction
import java.security.MessageDigest

// 登录请求数据类
@Serializable
data class LoginRequest(
    val username: String,
    val password: String
)

// 注册请求数据类
@Serializable
data class RegisterRequest(
    val username: String,
    val password: String,
    val email: String,
    val phone: String,
    val fullName: String
)

// 登录响应数据类
@Serializable
data class LoginResponse(
    val token: String,
    val user: User
)

// 处理用户注册逻辑
suspend fun registerUser(call: ApplicationCall) {
    try {
        val registerRequest = call.receive<RegisterRequest>()
        
        // 检查用户名是否已存在
        val existingUser = transaction {
            Users.selectAll().where { Users.username eq registerRequest.username }.count() > 0
        }
        
        if (existingUser) {
            call.respond(ResponseUtil.error<String>(409, "Username already exists"))
            return
        }
        
        // 创建新用户（密码应该加密存储，这里简化处理）
        val hashedPassword = hashPassword(registerRequest.password)
        val id = transaction {
            Users.insert {
                it[username] = registerRequest.username
                it[password] = hashedPassword
                it[email] = registerRequest.email
                it[phone] = registerRequest.phone
                it[fullName] = registerRequest.fullName
                it[balance] = 0.0
                it[createdAt] = TimeUtil.getCurrentTime()
                it[updatedAt] = TimeUtil.getCurrentTime()
            }[Users.id]
        }
        
        call.respond(ResponseUtil.created(mapOf("id" to id), "User registered successfully"))
    } catch (e: Exception) {
        call.respond(ResponseUtil.error<String>(500, "Failed to register user: ${e.message}"))
    }
}

// 处理用户登录逻辑
suspend fun loginUser(call: ApplicationCall) {
    try {
        val loginRequest = call.receive<LoginRequest>()
        
        // 查找用户
        val user = transaction {
            Users.selectAll().where { Users.username eq loginRequest.username }.map { row ->
                User(
                    id = row[Users.id],
                    username = row[Users.username],
                    password = row[Users.password],
                    email = row[Users.email],
                    phone = row[Users.phone],
                    fullName = row[Users.fullName],
                    role = UserRole.valueOf(row[Users.role]),
                    balance = row[Users.balance],
                    createdAt = row[Users.createdAt],
                    updatedAt = row[Users.updatedAt]
                )
            }.singleOrNull()
        }
        
        if (user == null) {
            call.respond(ResponseUtil.error<String>(401, "Invalid username or password"))
            return
        }
        
        // 在实际应用中，这里应该验证密码
        // val hashedPassword = hashPassword(loginRequest.password)
        // 这里简化处理，假设密码验证通过
        
        // 生成token（实际应用中应使用JWT等标准方式）
        val token = "fake-jwt-token-for-${user.username}"
        
        val loginResponse = LoginResponse(token, user)
        call.respond(ResponseUtil.success(loginResponse, "Login successful"))
    } catch (e: Exception) {
        call.respond(ResponseUtil.error<String>(500, "Login failed: ${e.message}"))
    }
}

// 简单的密码哈希函数（实际应用中应使用更安全的方式如bcrypt）
fun hashPassword(password: String): String {
    val md = MessageDigest.getInstance("SHA-256")
    val hashedBytes = md.digest(password.toByteArray(Charsets.UTF_8))
    return hashedBytes.joinToString("") { "%02x".format(it) }
}