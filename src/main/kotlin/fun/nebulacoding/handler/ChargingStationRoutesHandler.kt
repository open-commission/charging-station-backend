package `fun`.nebulacoding.handler

import `fun`.nebulacoding.schema.ChargingStation
import `fun`.nebulacoding.schema.ChargingStationStatus
import `fun`.nebulacoding.schema.ChargingStations
import `fun`.nebulacoding.util.TimeUtil
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.ApplicationCall
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction

// 处理获取所有充电桩的逻辑
suspend fun getAllChargingStations(call: ApplicationCall) {
    try {
        val stations = transaction {
            ChargingStations.selectAll().map { row ->
                ChargingStation(
                    id = row[ChargingStations.id],
                    name = row[ChargingStations.name],
                    location = row[ChargingStations.location],
                    status = ChargingStationStatus.valueOf(row[ChargingStations.status]),
                    voltage = row[ChargingStations.voltage],
                    current = row[ChargingStations.current],
                    power = row[ChargingStations.power],
                    temperature = row[ChargingStations.temperature],
                    isFireDetected = row[ChargingStations.isFireDetected],
                    createdAt = row[ChargingStations.createdAt],
                    updatedAt = row[ChargingStations.updatedAt]
                )
            }
        }
        call.respond(HttpStatusCode.OK, stations)
    } catch (e: Exception) {
        e.printStackTrace()
        call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Failed to retrieve charging stations"))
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
                it[temperature] = station.temperature
                it[isFireDetected] = station.isFireDetected
                it[createdAt] = station.createdAt
                it[updatedAt] = station.updatedAt
            }[ChargingStations.id]
        }
        call.respond(HttpStatusCode.Created, mapOf("id" to id))
    } catch (e: Exception) {
        e.printStackTrace()
        call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid charging station data"))
    }
}

// 处理获取单个充电桩的逻辑
suspend fun getChargingStationById(call: ApplicationCall) {
    try {
        val id = call.parameters["id"]?.toInt() ?: throw IllegalArgumentException("Invalid ID")
        val station = ChargingStations.selectAll().where { ChargingStations.id eq id }.map { row ->
            ChargingStation(
                id = row[ChargingStations.id],
                name = row[ChargingStations.name],
                location = row[ChargingStations.location],
                status = ChargingStationStatus.valueOf(row[ChargingStations.status]),
                voltage = row[ChargingStations.voltage],
                current = row[ChargingStations.current],
                power = row[ChargingStations.power],
                temperature = row[ChargingStations.temperature],
                isFireDetected = row[ChargingStations.isFireDetected],
                createdAt = row[ChargingStations.createdAt],
                updatedAt = row[ChargingStations.updatedAt]
            )
        }.singleOrNull()

        if (station != null) {
            call.respond(HttpStatusCode.OK, station)
        } else {
            call.respond(HttpStatusCode.NotFound, mapOf("error" to "Charging station not found"))
        }
    } catch (e: Exception) {
        call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid ID"))
    }
}

// 处理更新充电桩的逻辑
suspend fun updateChargingStation(call: ApplicationCall) {
    try {
        val id = call.parameters["id"]?.toInt() ?: throw IllegalArgumentException("Invalid ID")
        val station = call.receive<ChargingStation>()
        val updated = ChargingStations.update({ ChargingStations.id eq id }) {
            it[name] = station.name
            it[location] = station.location
            it[status] = station.status.name
            it[voltage] = station.voltage
            it[current] = station.current
            it[power] = station.power
            it[temperature] = station.temperature
            it[isFireDetected] = station.isFireDetected
            it[updatedAt] = TimeUtil.getCurrentTime()
        } > 0

        if (updated) {
            call.respond(HttpStatusCode.OK, mapOf("message" to "Charging station updated successfully"))
        } else {
            call.respond(HttpStatusCode.NotFound, mapOf("error" to "Charging station not found"))
        }
    } catch (e: Exception) {
        call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid data or ID"))
    }
}

// 处理删除充电桩的逻辑
suspend fun deleteChargingStation(call: ApplicationCall) {
    try {
        val id = call.parameters["id"]?.toInt() ?: throw IllegalArgumentException("Invalid ID")
        val deleted = ChargingStations.deleteWhere { ChargingStations.id.eq(id) } > 0

        if (deleted) {
            call.respond(HttpStatusCode.OK, mapOf("message" to "Charging station deleted successfully"))
        } else {
            call.respond(HttpStatusCode.NotFound, mapOf("error" to "Charging station not found"))
        }
    } catch (e: Exception) {
        call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid ID"))
    }
}