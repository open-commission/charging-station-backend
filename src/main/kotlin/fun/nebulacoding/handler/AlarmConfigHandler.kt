package `fun`.nebulacoding.handler

import `fun`.nebulacoding.schema.AlarmConfig
import `fun`.nebulacoding.schema.AlarmConfigs
import `fun`.nebulacoding.schema.AlarmCondition
import `fun`.nebulacoding.schema.AlarmField
import `fun`.nebulacoding.util.ResponseUtil
import `fun`.nebulacoding.util.TimeUtil
import io.ktor.server.application.ApplicationCall
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import kotlinx.datetime.toKotlinLocalDateTime
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction
import java.time.LocalDateTime

// 处理获取所有报警配置的逻辑
suspend fun getAllAlarmConfigs(call: ApplicationCall) {
    try {
        val id = call.request.queryParameters["id"]
        val chargingStationId = call.request.queryParameters["chargingStationId"]
        val field = call.request.queryParameters["field"]
        val condition = call.request.queryParameters["condition"]
        val isEnabled = call.request.queryParameters["isEnabled"]
        val minThreshold = call.request.queryParameters["minThreshold"]?.toDoubleOrNull()
        val maxThreshold = call.request.queryParameters["maxThreshold"]?.toDoubleOrNull()

        val configs = transaction {
            var query = AlarmConfigs.selectAll().where {
                // ID精确匹配
                (id?.toIntOrNull()?.let { AlarmConfigs.id eq it } ?: Op.TRUE) and
                        // 充电桩ID精确匹配
                        (chargingStationId?.toIntOrNull()?.let { AlarmConfigs.chargingStationId eq it } ?: Op.TRUE) and
                        // 字段类型精确匹配
                        (field?.let { AlarmConfigs.field eq it } ?: Op.TRUE) and
                        // 条件类型精确匹配
                        (condition?.let { AlarmConfigs.condition eq it } ?: Op.TRUE) and
                        // 是否启用精确匹配
                        (isEnabled?.toBooleanStrictOrNull()?.let { AlarmConfigs.isEnabled eq it } ?: Op.TRUE) and
                        // 阈值范围
                        (minThreshold?.let { AlarmConfigs.threshold greaterEq it } ?: Op.TRUE) and
                        (maxThreshold?.let { AlarmConfigs.threshold lessEq it } ?: Op.TRUE)
            }

            query.map { row ->
                AlarmConfig(
                    id = row[AlarmConfigs.id],
                    chargingStationId = row[AlarmConfigs.chargingStationId],
                    field = AlarmField.valueOf(row[AlarmConfigs.field]),
                    condition = AlarmCondition.valueOf(row[AlarmConfigs.condition]),
                    threshold = row[AlarmConfigs.threshold],
                    isEnabled = row[AlarmConfigs.isEnabled],
                    createdAt = row[AlarmConfigs.createdAt],
                    updatedAt = row[AlarmConfigs.updatedAt]
                )
            }
        }
        call.respond(ResponseUtil.success(configs))
    } catch (e: Exception) {
        call.respond(ResponseUtil.error<String>(500, "Failed to retrieve alarm configs: ${e.message}"))
    }
}

// 处理创建报警配置的逻辑
suspend fun createAlarmConfig(call: ApplicationCall) {
    try {
        val config = call.receive<AlarmConfig>()
        val id = transaction {
            AlarmConfigs.insert {
                it[chargingStationId] = config.chargingStationId
                it[field] = config.field.name
                it[condition] = config.condition.name
                it[threshold] = config.threshold
                it[isEnabled] = config.isEnabled
                it[createdAt] = config.createdAt
                it[updatedAt] = config.updatedAt
            }[AlarmConfigs.id]
        }
        call.respond(ResponseUtil.created(mapOf("id" to id)))
    } catch (e: Exception) {
        call.respond(ResponseUtil.badRequest<String>("Invalid alarm config data"))
    }
}

// 处理获取单个报警配置的逻辑
suspend fun getAlarmConfigById(call: ApplicationCall) {
    try {
        val id = call.parameters["id"]?.toInt() ?: throw IllegalArgumentException("Invalid ID")
        val config = transaction {
            AlarmConfigs.selectAll().where { AlarmConfigs.id eq id }.map { row ->
                AlarmConfig(
                    id = row[AlarmConfigs.id],
                    chargingStationId = row[AlarmConfigs.chargingStationId],
                    field = AlarmField.valueOf(row[AlarmConfigs.field]),
                    condition = AlarmCondition.valueOf(row[AlarmConfigs.condition]),
                    threshold = row[AlarmConfigs.threshold],
                    isEnabled = row[AlarmConfigs.isEnabled],
                    createdAt = row[AlarmConfigs.createdAt],
                    updatedAt = row[AlarmConfigs.updatedAt]
                )
            }.singleOrNull()
        }

        if (config != null) {
            call.respond(ResponseUtil.success(config))
        } else {
            call.respond(ResponseUtil.notFound<String>("Alarm config not found"))
        }
    } catch (e: Exception) {
        call.respond(ResponseUtil.badRequest<String>("Invalid ID"))
    }
}

// 处理更新报警配置的逻辑
suspend fun updateAlarmConfig(call: ApplicationCall) {
    try {
        val id = call.parameters["id"]?.toInt() ?: throw IllegalArgumentException("Invalid ID")
        val config = call.receive<AlarmConfig>()
        val updated = transaction {
            AlarmConfigs.update({ AlarmConfigs.id eq id }) {
                it[chargingStationId] = config.chargingStationId
                it[field] = config.field.name
                it[condition] = config.condition.name
                it[threshold] = config.threshold
                it[isEnabled] = config.isEnabled
                it[updatedAt] = LocalDateTime.now().toKotlinLocalDateTime()
            } > 0
        }

        if (updated) {
            call.respond(ResponseUtil.success<Map<String, Any>>(mapOf("message" to "Alarm config updated successfully")))
        } else {
            call.respond(ResponseUtil.notFound<String>("Alarm config not found"))
        }
    } catch (e: Exception) {
        call.respond(ResponseUtil.badRequest<String>("Invalid data or ID"))
    }
}

// 处理删除报警配置的逻辑
suspend fun deleteAlarmConfig(call: ApplicationCall) {
    try {
        val id = call.parameters["id"]?.toInt() ?: throw IllegalArgumentException("Invalid ID")
        val deleted = transaction {
            AlarmConfigs.deleteWhere { AlarmConfigs.id.eq(id) } > 0
        }

        if (deleted) {
            call.respond(ResponseUtil.success<Map<String, Any>>(mapOf("message" to "Alarm config deleted successfully")))
        } else {
            call.respond(ResponseUtil.notFound<String>("Alarm config not found"))
        }
    } catch (e: Exception) {
        call.respond(ResponseUtil.badRequest<String>("Invalid ID"))
    }
}