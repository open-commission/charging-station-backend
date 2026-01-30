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
import kotlinx.datetime.toKotlinLocalDateTime
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction

// 处理获取所有报警记录的逻辑
suspend fun getAllAlarmRecords(call: ApplicationCall) {
    try {
        val id = call.request.queryParameters["id"]
        val alarmConfigId = call.request.queryParameters["alarmConfigId"]
        val chargingStationId = call.request.queryParameters["chargingStationId"]
        val field = call.request.queryParameters["field"]
        val status = call.request.queryParameters["status"]
        val minThreshold = call.request.queryParameters["minThreshold"]?.toDoubleOrNull()
        val maxThreshold = call.request.queryParameters["maxThreshold"]?.toDoubleOrNull()
        val minDetectedValue = call.request.queryParameters["minDetectedValue"]?.toDoubleOrNull()
        val maxDetectedValue = call.request.queryParameters["maxDetectedValue"]?.toDoubleOrNull()
        
        val records = transaction {
            var query = AlarmRecords.selectAll().where {
                // ID精确匹配
                (id?.toIntOrNull()?.let { AlarmRecords.id eq it } ?: Op.TRUE) and
                // 报警配置ID精确匹配
                (alarmConfigId?.toIntOrNull()?.let { AlarmRecords.alarmConfigId eq it } ?: Op.TRUE) and
                // 充电桩ID精确匹配
                (chargingStationId?.toIntOrNull()?.let { AlarmRecords.chargingStationId eq it } ?: Op.TRUE) and
                // 字段类型精确匹配
                (field?.let { AlarmRecords.field eq it } ?: Op.TRUE) and
                // 状态精确匹配
                (status?.let { AlarmRecords.status eq it } ?: Op.TRUE) and
                // 阈值范围
                (minThreshold?.let { AlarmRecords.threshold greaterEq it } ?: Op.TRUE) and
                (maxThreshold?.let { AlarmRecords.threshold lessEq it } ?: Op.TRUE) and
                // 检测值范围
                (minDetectedValue?.let { AlarmRecords.detectedValue greaterEq it } ?: Op.TRUE) and
                (maxDetectedValue?.let { AlarmRecords.detectedValue lessEq it } ?: Op.TRUE)
            }
            
            query.map { row ->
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
        call.respond(ResponseUtil.error<String>(500, "Failed to retrieve alarm records: ${e.message}"))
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
                it[processedTime] = record.processedTime ?: TimeUtil.getCurrentTime().toKotlinLocalDateTime()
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