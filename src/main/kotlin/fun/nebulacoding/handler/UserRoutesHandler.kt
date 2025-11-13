package `fun`.nebulacoding.handler

import `fun`.nebulacoding.schema.User
import `fun`.nebulacoding.schema.Users
import `fun`.nebulacoding.util.TimeUtil
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.ApplicationCall
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq

// 处理获取所有用户的逻辑
suspend fun getAllUsers(call: ApplicationCall) {
    try {
        val users = Users.selectAll().map { row ->
            User(
                id = row[Users.id],
                username = row[Users.username],
                email = row[Users.email],
                phone = row[Users.phone],
                fullName = row[Users.fullName],
                balance = row[Users.balance],
                createdAt = row[Users.createdAt],
                updatedAt = row[Users.updatedAt]
            )
        }
        call.respond(HttpStatusCode.OK, users)
    } catch (e: Exception) {
        call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Failed to retrieve users"))
    }
}

// 处理创建用户的逻辑
suspend fun createUser(call: ApplicationCall) {
    try {
        val user = call.receive<User>()
        val id = Users.insert {
            it[username] = user.username
            it[email] = user.email
            it[phone] = user.phone
            it[fullName] = user.fullName
            it[balance] = user.balance
            it[createdAt] = user.createdAt
            it[updatedAt] = user.updatedAt
        }[Users.id]
        call.respond(HttpStatusCode.Created, mapOf("id" to id))
    } catch (e: Exception) {
        call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid user data"))
    }
}

// 处理获取单个用户的逻辑
suspend fun getUserById(call: ApplicationCall) {
    try {
        val id = call.parameters["id"]?.toInt() ?: throw IllegalArgumentException("Invalid ID")
        val user = Users.selectAll().where { Users.id eq id }.map { row ->
            User(
                id = row[Users.id],
                username = row[Users.username],
                email = row[Users.email],
                phone = row[Users.phone],
                fullName = row[Users.fullName],
                balance = row[Users.balance],
                createdAt = row[Users.createdAt],
                updatedAt = row[Users.updatedAt]
            )
        }.singleOrNull()
        
        if (user != null) {
            call.respond(HttpStatusCode.OK, user)
        } else {
            call.respond(HttpStatusCode.NotFound, mapOf("error" to "User not found"))
        }
    } catch (e: Exception) {
        call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid ID"))
    }
}

// 处理更新用户的逻辑
suspend fun updateUser(call: ApplicationCall) {
    try {
        val id = call.parameters["id"]?.toInt() ?: throw IllegalArgumentException("Invalid ID")
        val user = call.receive<User>()
        val updated = Users.update({ Users.id eq id }) {
            it[username] = user.username
            it[email] = user.email
            it[phone] = user.phone
            it[fullName] = user.fullName
            it[balance] = user.balance
            it[updatedAt] = TimeUtil.getCurrentTime()
        } > 0
        
        if (updated) {
            call.respond(HttpStatusCode.OK, mapOf("message" to "User updated successfully"))
        } else {
            call.respond(HttpStatusCode.NotFound, mapOf("error" to "User not found"))
        }
    } catch (e: Exception) {
        call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid data or ID"))
    }
}

// 处理删除用户的逻辑
suspend fun deleteUser(call: ApplicationCall) {
    try {
        val id = call.parameters["id"]?.toInt() ?: throw IllegalArgumentException("Invalid ID")
        val deleted = Users.deleteWhere { Users.id.eq(id) } > 0
        
        if (deleted) {
            call.respond(HttpStatusCode.OK, mapOf("message" to "User deleted successfully"))
        } else {
            call.respond(HttpStatusCode.NotFound, mapOf("error" to "User not found"))
        }
    } catch (e: Exception) {
        call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid ID"))
    }
}

// 处理根据用户名获取用户的逻辑
suspend fun getUserByUsername(call: ApplicationCall) {
    try {
        val username = call.parameters["username"] ?: throw IllegalArgumentException("Invalid username")
        val user = Users.selectAll().where { Users.username eq username }.map { row ->
            User(
                id = row[Users.id],
                username = row[Users.username],
                email = row[Users.email],
                phone = row[Users.phone],
                fullName = row[Users.fullName],
                balance = row[Users.balance],
                createdAt = row[Users.createdAt],
                updatedAt = row[Users.updatedAt]
            )
        }.singleOrNull()
        
        if (user != null) {
            call.respond(HttpStatusCode.OK, user)
        } else {
            call.respond(HttpStatusCode.NotFound, mapOf("error" to "User not found"))
        }
    } catch (e: Exception) {
        call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid username"))
    }
}