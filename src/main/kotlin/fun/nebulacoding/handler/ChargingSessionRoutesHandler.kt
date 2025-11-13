package `fun`.nebulacoding.handler

import `fun`.nebulacoding.schema.ChargingSession
import `fun`.nebulacoding.schema.ChargingSessionStatus
import `fun`.nebulacoding.schema.ChargingSessions
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction

// 处理获取所有充电会话的逻辑
suspend fun getAllChargingSessions(call: ApplicationCall) {
    try {
        val sessions = transaction {
            ChargingSessions.selectAll().map { row ->
                ChargingSession(
                    id = row[ChargingSessions.id],
                    stationId = row[ChargingSessions.stationId],
                    userId = row[ChargingSessions.userId],
                    rfidCardId = row[ChargingSessions.rfidCardId],
                    startTime = row[ChargingSessions.startTime],
                    endTime = row[ChargingSessions.endTime],
                    startPower = row[ChargingSessions.startPower],
                    endPower = row[ChargingSessions.endPower],
                    cost = row[ChargingSessions.cost],
                    status = ChargingSessionStatus.valueOf(row[ChargingSessions.status]),
                    createdAt = row[ChargingSessions.createdAt]
                )
            }
        }
        call.respond(HttpStatusCode.OK, sessions)
    } catch (e: Exception) {
        call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Failed to retrieve charging sessions"))
    }
}

// 处理创建充电会话的逻辑
suspend fun createChargingSession(call: ApplicationCall) {
    try {
        val session = call.receive<ChargingSession>()
        val id = ChargingSessions.insert {
            it[stationId] = session.stationId
            it[userId] = session.userId
            it[rfidCardId] = session.rfidCardId
            it[startTime] = session.startTime
            it[startPower] = session.startPower
            it[status] = session.status.name
            it[createdAt] = session.createdAt
        }[ChargingSessions.id]
        call.respond(HttpStatusCode.Created, mapOf("id" to id))
    } catch (e: Exception) {
        call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid charging session data"))
    }
}

// 处理获取单个充电会话的逻辑
suspend fun getChargingSessionById(call: ApplicationCall) {
    try {
        val id = call.parameters["id"]?.toInt() ?: throw IllegalArgumentException("Invalid ID")
        val session = ChargingSessions.selectAll().where { ChargingSessions.id eq id }.map { row ->
            ChargingSession(
                id = row[ChargingSessions.id],
                stationId = row[ChargingSessions.stationId],
                userId = row[ChargingSessions.userId],
                rfidCardId = row[ChargingSessions.rfidCardId],
                startTime = row[ChargingSessions.startTime],
                endTime = row[ChargingSessions.endTime],
                startPower = row[ChargingSessions.startPower],
                endPower = row[ChargingSessions.endPower],
                cost = row[ChargingSessions.cost],
                status = ChargingSessionStatus.valueOf(row[ChargingSessions.status]),
                createdAt = row[ChargingSessions.createdAt]
            )
        }.singleOrNull()
        
        if (session != null) {
            call.respond(HttpStatusCode.OK, session)
        } else {
            call.respond(HttpStatusCode.NotFound, mapOf("error" to "Charging session not found"))
        }
    } catch (e: Exception) {
        call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid ID"))
    }
}

// 处理更新充电会话的逻辑
suspend fun updateChargingSession(call: ApplicationCall) {
    try {
        val id = call.parameters["id"]?.toInt() ?: throw IllegalArgumentException("Invalid ID")
        val session = call.receive<ChargingSession>()
        val updated = ChargingSessions.update({ ChargingSessions.id eq id }) {
            it[endTime] = session.endTime
            it[endPower] = session.endPower
            it[cost] = session.cost
            it[status] = session.status.name
        } > 0
        
        if (updated) {
            call.respond(HttpStatusCode.OK, mapOf("message" to "Charging session updated successfully"))
        } else {
            call.respond(HttpStatusCode.NotFound, mapOf("error" to "Charging session not found"))
        }
    } catch (e: Exception) {
        call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid data or ID"))
    }
}

// 处理获取指定充电桩的活动会话的逻辑
suspend fun getActiveSessionsByStationId(call: ApplicationCall) {
    try {
        val stationId = call.parameters["stationId"]?.toInt() ?: throw IllegalArgumentException("Invalid station ID")
        val sessions = ChargingSessions.selectAll().where {
            (ChargingSessions.stationId eq stationId) and
                    (ChargingSessions.status eq ChargingSessionStatus.ACTIVE.name)
        }.map { row ->
            ChargingSession(
                id = row[ChargingSessions.id],
                stationId = row[ChargingSessions.stationId],
                userId = row[ChargingSessions.userId],
                rfidCardId = row[ChargingSessions.rfidCardId],
                startTime = row[ChargingSessions.startTime],
                endTime = row[ChargingSessions.endTime],
                startPower = row[ChargingSessions.startPower],
                endPower = row[ChargingSessions.endPower],
                cost = row[ChargingSessions.cost],
                status = ChargingSessionStatus.valueOf(row[ChargingSessions.status]),
                createdAt = row[ChargingSessions.createdAt]
            )
        }
        call.respond(HttpStatusCode.OK, sessions)
    } catch (e: Exception) {
        call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid station ID"))
    }
}