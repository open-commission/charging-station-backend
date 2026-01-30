package `fun`.nebulacoding.handler

import `fun`.nebulacoding.schema.ChargingStation
import `fun`.nebulacoding.schema.ChargingStationStatus
import `fun`.nebulacoding.schema.ChargingStations
import `fun`.nebulacoding.util.ResponseUtil
import `fun`.nebulacoding.util.TimeUtil
import io.ktor.server.application.ApplicationCall
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import kotlinx.datetime.toKotlinLocalDateTime
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.SqlExpressionBuilder.greaterEq
import org.jetbrains.exposed.sql.SqlExpressionBuilder.lessEq
import org.jetbrains.exposed.sql.SqlExpressionBuilder.like
import org.jetbrains.exposed.sql.transactions.transaction
import java.time.LocalDateTime

// 处理获取所有充电桩的逻辑
suspend fun getAllChargingStations(call: ApplicationCall) {
    try {
        val id = call.request.queryParameters["id"]
        val name = call.request.queryParameters["name"]
        val location = call.request.queryParameters["location"]
        val status = call.request.queryParameters["status"]
        val minVoltage = call.request.queryParameters["minVoltage"]?.toDoubleOrNull()
        val maxVoltage = call.request.queryParameters["maxVoltage"]?.toDoubleOrNull()
        val minCurrent = call.request.queryParameters["minCurrent"]?.toDoubleOrNull()
        val maxCurrent = call.request.queryParameters["maxCurrent"]?.toDoubleOrNull()
        val minPower = call.request.queryParameters["minPower"]?.toDoubleOrNull()
        val maxPower = call.request.queryParameters["maxPower"]?.toDoubleOrNull()
        val minSmokeConcentration = call.request.queryParameters["minSmokeConcentration"]?.toDoubleOrNull()
        val maxSmokeConcentration = call.request.queryParameters["maxSmokeConcentration"]?.toDoubleOrNull()
        
        val stations = transaction {
            var query = ChargingStations.selectAll().where {
                // ID精确匹配
                (id?.toIntOrNull()?.let { ChargingStations.id eq it } ?: Op.TRUE) and
                // 名称模糊匹配
                (name?.let { ChargingStations.name like "%$it%" } ?: Op.TRUE) and
                // 位置模糊匹配
                (location?.let { ChargingStations.location like "%$it%" } ?: Op.TRUE) and
                // 状态精确匹配
                (status?.let { ChargingStations.status eq it } ?: Op.TRUE) and
                // 电压范围
                (minVoltage?.let { ChargingStations.voltage greaterEq it } ?: Op.TRUE) and
                (maxVoltage?.let { ChargingStations.voltage lessEq it } ?: Op.TRUE) and
                // 电流范围
                (minCurrent?.let { ChargingStations.current greaterEq it } ?: Op.TRUE) and
                (maxCurrent?.let { ChargingStations.current lessEq it } ?: Op.TRUE) and
                // 功率范围
                (minPower?.let { ChargingStations.power greaterEq it } ?: Op.TRUE) and
                (maxPower?.let { ChargingStations.power lessEq it } ?: Op.TRUE) and
                // 烟雾浓度范围
                (minSmokeConcentration?.let { ChargingStations.smokeConcentration greaterEq it } ?: Op.TRUE) and
                (maxSmokeConcentration?.let { ChargingStations.smokeConcentration lessEq it } ?: Op.TRUE)
            }
            
            query.map { row ->
                ChargingStation(
                    id = row[ChargingStations.id],
                    name = row[ChargingStations.name],
                    location = row[ChargingStations.location],
                    status = ChargingStationStatus.valueOf(row[ChargingStations.status]),
                    voltage = row[ChargingStations.voltage],
                    current = row[ChargingStations.current],
                    power = row[ChargingStations.power],
                    smokeConcentration = row[ChargingStations.smokeConcentration],
                    createdAt = row[ChargingStations.createdAt],
                    updatedAt = row[ChargingStations.updatedAt]
                )
            }
        }
        call.respond(ResponseUtil.success(stations))
    } catch (e: Exception) {
        e.printStackTrace()
        call.respond(ResponseUtil.error<String>(500, "Failed to retrieve charging stations: ${e.message}"))
    }
}

// 处理创建充电桩的逻辑
suspend fun createChargingStation(call: ApplicationCall) {
    try {
        val station = call.receive<ChargingStation>()
        val id = transaction {
            ChargingStations.insert {
                it[name] = station.name
                it[location] = station.location
                it[status] = station.status.name
                it[voltage] = station.voltage
                it[current] = station.current
                it[power] = station.power
                it[smokeConcentration] = station.smokeConcentration
                it[createdAt] = station.createdAt
                it[updatedAt] = station.updatedAt
            }[ChargingStations.id]
        }
        call.respond(ResponseUtil.created(mapOf("id" to id)))
    } catch (e: Exception) {
        e.printStackTrace()
        call.respond(ResponseUtil.badRequest<String>("Invalid charging station data"))
    }
}

// 处理获取单个充电桩的逻辑
suspend fun getChargingStationById(call: ApplicationCall) {
    try {
        val id = call.parameters["id"]?.toInt() ?: throw IllegalArgumentException("Invalid ID")
        val station = transaction {
            ChargingStations.selectAll().where { ChargingStations.id eq id }.map { row ->
                ChargingStation(
                    id = row[ChargingStations.id],
                    name = row[ChargingStations.name],
                    location = row[ChargingStations.location],
                    status = ChargingStationStatus.valueOf(row[ChargingStations.status]),
                    voltage = row[ChargingStations.voltage],
                    current = row[ChargingStations.current],
                    power = row[ChargingStations.power],
                    smokeConcentration = row[ChargingStations.smokeConcentration],
                    createdAt = row[ChargingStations.createdAt],
                    updatedAt = row[ChargingStations.updatedAt]
                )
            }.singleOrNull()
        }

        if (station != null) {
            call.respond(ResponseUtil.success(station))
        } else {
            call.respond(ResponseUtil.notFound<String>("Charging station not found"))
        }
    } catch (e: Exception) {
        call.respond(ResponseUtil.badRequest<String>("Invalid ID"))
    }
}

// 处理更新充电桩的逻辑
suspend fun updateChargingStation(call: ApplicationCall) {
    try {
        val id = call.parameters["id"]?.toInt() ?: throw IllegalArgumentException("Invalid ID")
        val station = call.receive<ChargingStation>()
        val updated = transaction {
            ChargingStations.update({ ChargingStations.id eq id }) {
                it[name] = station.name
                it[location] = station.location
                it[status] = station.status.name
                it[voltage] = station.voltage
                it[current] = station.current
                it[power] = station.power
                it[smokeConcentration] = station.smokeConcentration
                it[updatedAt] = LocalDateTime.now().toKotlinLocalDateTime()
            } > 0
        }

        if (updated) {
            call.respond(ResponseUtil.success<Map<String,Any>>(mapOf("message" to "Charging station updated successfully")))
        } else {
            call.respond(ResponseUtil.notFound<String>("Charging station not found"))
        }
    } catch (e: Exception) {
        e.printStackTrace()
        call.respond(ResponseUtil.badRequest<String>("Invalid data or ID"))
    }
}

// 处理删除充电桩的逻辑
suspend fun deleteChargingStation(call: ApplicationCall) {
    try {
        val id = call.parameters["id"]?.toInt() ?: throw IllegalArgumentException("Invalid ID")
        val deleted = transaction {
            ChargingStations.deleteWhere { ChargingStations.id.eq(id) } > 0
        }

        if (deleted) {
            call.respond(ResponseUtil.success<Map<String,Any>>(mapOf("message" to "Charging station deleted successfully")))
        } else {
            call.respond(ResponseUtil.notFound<String>("Charging station not found"))
        }
    } catch (e: Exception) {
        call.respond(ResponseUtil.badRequest<String>("Invalid ID"))
    }
}