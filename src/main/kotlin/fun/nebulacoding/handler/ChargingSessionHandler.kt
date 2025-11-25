package `fun`.nebulacoding.handler

import `fun`.nebulacoding.schema.ChargingSession
import `fun`.nebulacoding.schema.ChargingSessionStatus
import `fun`.nebulacoding.schema.ChargingSessions
import `fun`.nebulacoding.util.ResponseUtil
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import org.jetbrains.exposed.sql.Op
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.SqlExpressionBuilder.greaterEq
import org.jetbrains.exposed.sql.SqlExpressionBuilder.lessEq
import org.jetbrains.exposed.sql.and
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import org.jetbrains.exposed.sql.update

// 处理获取所有充电会话的逻辑
suspend fun getAllChargingSessions(call: ApplicationCall) {
    try {
        val id = call.request.queryParameters["id"]
        val stationId = call.request.queryParameters["stationId"]
        val userId = call.request.queryParameters["userId"]
        val status = call.request.queryParameters["status"]
        val minStartPower = call.request.queryParameters["minStartPower"]?.toDoubleOrNull()
        val maxStartPower = call.request.queryParameters["maxStartPower"]?.toDoubleOrNull()
        val minEndPower = call.request.queryParameters["minEndPower"]?.toDoubleOrNull()
        val maxEndPower = call.request.queryParameters["maxEndPower"]?.toDoubleOrNull()
        val minCost = call.request.queryParameters["minCost"]?.toDoubleOrNull()
        val maxCost = call.request.queryParameters["maxCost"]?.toDoubleOrNull()
        
        val sessions = transaction {
            var query = ChargingSessions.selectAll().where {
                // ID精确匹配
                (id?.toIntOrNull()?.let { ChargingSessions.id eq it } ?: Op.TRUE) and
                // 充电桩ID精确匹配
                (stationId?.toIntOrNull()?.let { ChargingSessions.stationId eq it } ?: Op.TRUE) and
                // 用户ID精确匹配
                (userId?.toIntOrNull()?.let { ChargingSessions.userId eq it } ?: Op.TRUE) and
                // 状态精确匹配
                (status?.let { ChargingSessions.status eq it } ?: Op.TRUE) and
                // 开始电量范围
                (minStartPower?.let { ChargingSessions.startPower greaterEq it } ?: Op.TRUE) and
                (maxStartPower?.let { ChargingSessions.startPower lessEq it } ?: Op.TRUE) and
                // 结束电量范围
                (minEndPower?.let { ChargingSessions.endPower greaterEq it } ?: Op.TRUE) and
                (maxEndPower?.let { ChargingSessions.endPower lessEq it } ?: Op.TRUE) and
                // 费用范围
                (minCost?.let { ChargingSessions.cost greaterEq it } ?: Op.TRUE) and
                (maxCost?.let { ChargingSessions.cost lessEq it } ?: Op.TRUE)
            }
            
            query.map { row ->
                ChargingSession(
                    id = row[ChargingSessions.id],
                    stationId = row[ChargingSessions.stationId],
                    userId = row[ChargingSessions.userId],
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
        call.respond(ResponseUtil.success(sessions))
    } catch (e: Exception) {
        call.respond(ResponseUtil.error<String>(500, "Failed to retrieve charging sessions: ${e.message}"))
    }
}

// 处理创建充电会话的逻辑
suspend fun createChargingSession(call: ApplicationCall) {
    try {
        val session = call.receive<ChargingSession>()
        println(session)
        val id = transaction {
            ChargingSessions.insert {
                it[stationId] = session.stationId
                it[userId] = session.userId
                it[startTime] = session.startTime
                it[startPower] = session.startPower
                it[status] = session.status.name
                it[createdAt] = session.createdAt
            }[ChargingSessions.id]
        }
        call.respond(ResponseUtil.created(mapOf("id" to id)))
    } catch (e: Exception) {
        e.printStackTrace()
        call.respond(ResponseUtil.badRequest<String>("Invalid charging session data"))
    }
}

// 处理获取单个充电会话的逻辑
suspend fun getChargingSessionById(call: ApplicationCall) {
    try {
        val id = call.parameters["id"]?.toInt() ?: throw IllegalArgumentException("Invalid ID")
        val session = transaction {
            ChargingSessions.selectAll().where { ChargingSessions.id eq id }
                .map { row ->
                    ChargingSession(
                        id = row[ChargingSessions.id],
                        stationId = row[ChargingSessions.stationId],
                        userId = row[ChargingSessions.userId],
                        startTime = row[ChargingSessions.startTime],
                        endTime = row[ChargingSessions.endTime],
                        startPower = row[ChargingSessions.startPower],
                        endPower = row[ChargingSessions.endPower],
                        cost = row[ChargingSessions.cost],
                        status = ChargingSessionStatus.valueOf(row[ChargingSessions.status]),
                        createdAt = row[ChargingSessions.createdAt]
                    )
                }.singleOrNull()
        }

        if (session != null) {
            call.respond(ResponseUtil.success(session))
        } else {
            call.respond(ResponseUtil.notFound<String>("Charging session not found"))
        }
    } catch (e: Exception) {
        call.respond(ResponseUtil.badRequest<String>("Invalid ID"))
    }
}

// 处理更新充电会话的逻辑
suspend fun updateChargingSession(call: ApplicationCall) {
    try {
        val id = call.parameters["id"]?.toInt() ?: throw IllegalArgumentException("Invalid ID")
        val session = call.receive<ChargingSession>()
        val updated = transaction {
            ChargingSessions.update({ ChargingSessions.id eq id }) {
                it[endTime] = session.endTime
                it[endPower] = session.endPower
                it[cost] = session.cost
                it[status] = session.status.name
            } > 0
        }

        if (updated) {
            call.respond(ResponseUtil.success<Map<String, Any>>(mapOf("message" to "Charging session updated successfully")))
        } else {
            call.respond(ResponseUtil.notFound<String>("Charging session not found"))
        }
    } catch (e: Exception) {
        call.respond(ResponseUtil.badRequest<String>("Invalid data or ID"))
    }
}

// 处理获取指定充电桩的活动会话的逻辑
suspend fun getActiveSessionsByStationId(call: ApplicationCall) {
    try {
        val stationId = call.parameters["stationId"]?.toInt() ?: throw IllegalArgumentException("Invalid station ID")
        val sessions = transaction {
            ChargingSessions.selectAll().where {
                (ChargingSessions.stationId eq stationId) and
                        (ChargingSessions.status eq ChargingSessionStatus.ACTIVE.name)
            }.map { row ->
                ChargingSession(
                    id = row[ChargingSessions.id],
                    stationId = row[ChargingSessions.stationId],
                    userId = row[ChargingSessions.userId],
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
        call.respond(ResponseUtil.success(sessions))
    } catch (e: Exception) {
        call.respond(ResponseUtil.badRequest<String>("Invalid station ID"))
    }
}