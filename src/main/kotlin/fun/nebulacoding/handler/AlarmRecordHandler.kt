package `fun`.nebulacoding.handler

import `fun`.nebulacoding.schema.AlarmRecord
import `fun`.nebulacoding.schema.AlarmRecords
import `fun`.nebulacoding.schema.AlarmField
import `fun`.nebulacoding.schema.AlarmRecordStatus
import `fun`.nebulacoding.util.ResponseUtil
import `fun`.nebulacoding.util.TimeUtil
import io.ktor.server.application.ApplicationCall
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction

// 处理获取所有报警记录的逻辑
suspend fun getAllAlarmRecords(call: ApplicationCall) {
    try {
        val records = transaction {
            AlarmRecords.selectAll().map { row ->
                AlarmRecord(
                    id = row[AlarmRecords.id],
                    alarmConfigId = row[AlarmRecords.alarmConfigId],
                    chargingStationId = row[AlarmRecords.chargingStationId],
                    field = AlarmField.valueOf(row[AlarmRecords.field]),
                    threshold = row[AlarmRecords.threshold],
                    detectedValue = row[AlarmRecords.detectedValue],
                    alarmTime = row[AlarmRecords.alarmTime],
                    status = AlarmRecordStatus.valueOf(row[AlarmRecords.status]),
                    processedTime = row[AlarmRecords.processedTime],
                    processResult = row[AlarmRecords.processResult],
                    createdAt = row[AlarmRecords.createdAt]
                )
            }
        }
        call.respond(ResponseUtil.success(records))
    } catch (e: Exception) {
        call.respond(ResponseUtil.error<String>(500, "Failed to retrieve alarm records"))
    }
}

// 处理创建报警记录的逻辑
suspend fun createAlarmRecord(call: ApplicationCall) {
    try {
        val record = call.receive<AlarmRecord>()
        val id = transaction {
            AlarmRecords.insert {
                it[alarmConfigId] = record.alarmConfigId
                it[chargingStationId] = record.chargingStationId
                it[field] = record.field.name
                it[threshold] = record.threshold
                it[detectedValue] = record.detectedValue
                it[alarmTime] = record.alarmTime
                it[status] = record.status.name
                it[processedTime] = record.processedTime
                it[processResult] = record.processResult
                it[createdAt] = record.createdAt
            }[AlarmRecords.id]
        }
        call.respond(ResponseUtil.created(mapOf("id" to id)))
    } catch (e: Exception) {
        call.respond(ResponseUtil.badRequest<String>("Invalid alarm record data"))
    }
}

// 处理获取单个报警记录的逻辑
suspend fun getAlarmRecordById(call: ApplicationCall) {
    try {
        val id = call.parameters["id"]?.toInt() ?: throw IllegalArgumentException("Invalid ID")
        val record = transaction {
            AlarmRecords.selectAll().where { AlarmRecords.id eq id }.map { row ->
                AlarmRecord(
                    id = row[AlarmRecords.id],
                    alarmConfigId = row[AlarmRecords.alarmConfigId],
                    chargingStationId = row[AlarmRecords.chargingStationId],
                    field = AlarmField.valueOf(row[AlarmRecords.field]),
                    threshold = row[AlarmRecords.threshold],
                    detectedValue = row[AlarmRecords.detectedValue],
                    alarmTime = row[AlarmRecords.alarmTime],
                    status = AlarmRecordStatus.valueOf(row[AlarmRecords.status]),
                    processedTime = row[AlarmRecords.processedTime],
                    processResult = row[AlarmRecords.processResult],
                    createdAt = row[AlarmRecords.createdAt]
                )
            }.singleOrNull()
        }

        if (record != null) {
            call.respond(ResponseUtil.success(record))
        } else {
            call.respond(ResponseUtil.notFound<String>("Alarm record not found"))
        }
    } catch (e: Exception) {
        call.respond(ResponseUtil.badRequest<String>("Invalid ID"))
    }
}

// 处理更新报警记录的逻辑（用于处理报警）
suspend fun updateAlarmRecord(call: ApplicationCall) {
    try {
        val id = call.parameters["id"]?.toInt() ?: throw IllegalArgumentException("Invalid ID")
        val record = call.receive<AlarmRecord>()
        val updated = transaction {
            AlarmRecords.update({ AlarmRecords.id eq id }) {
                it[status] = record.status.name
                it[processedTime] = record.processedTime ?: TimeUtil.getCurrentTime()
                it[processResult] = record.processResult
            } > 0
        }

        if (updated) {
            call.respond(ResponseUtil.success<Map<String,Any>>(mapOf("message" to "Alarm record updated successfully")))
        } else {
            call.respond(ResponseUtil.notFound<String>("Alarm record not found"))
        }
    } catch (e: Exception) {
        call.respond(ResponseUtil.badRequest<String>("Invalid data or ID"))
    }
}

// 处理删除报警记录的逻辑
suspend fun deleteAlarmRecord(call: ApplicationCall) {
    try {
        val id = call.parameters["id"]?.toInt() ?: throw IllegalArgumentException("Invalid ID")
        val deleted = transaction {
            AlarmRecords.deleteWhere { AlarmRecords.id.eq(id) } > 0
        }

        if (deleted) {
            call.respond(ResponseUtil.success<Map<String,Any>>(mapOf("message" to "Alarm record deleted successfully")))
        } else {
            call.respond(ResponseUtil.notFound<String>("Alarm record not found"))
        }
    } catch (e: Exception) {
        call.respond(ResponseUtil.badRequest<String>("Invalid ID"))
    }
}