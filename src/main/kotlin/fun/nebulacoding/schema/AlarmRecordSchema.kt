package `fun`.nebulacoding.schema

import `fun`.nebulacoding.util.TimeUtil
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.toKotlinLocalDateTime
import kotlinx.serialization.Serializable
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.kotlin.datetime.datetime

@Serializable
data class AlarmRecord(
    val id: Int? = null, // 报警记录ID
    val alarmConfigId: Int, // 报警配置ID
    val chargingStationId: Int, // 充电桩ID
    val field: AlarmField, // 报警字段
    val threshold: Double, // 设定值
    val detectedValue: Double, // 检测值
    val alarmTime: LocalDateTime = java.time.LocalDateTime.now().toKotlinLocalDateTime(), // 报警时间
    val status: AlarmRecordStatus = AlarmRecordStatus.PENDING, // 处理状态
    val processedTime: LocalDateTime? = null, // 处理时间
    val processResult: String? = null, // 处理结果
    val createdAt: LocalDateTime = java.time.LocalDateTime.now().toKotlinLocalDateTime() // 创建时间
)

enum class AlarmRecordStatus {
    PENDING,    // 待处理
    PROCESSED,  // 已处理
    IGNORED     // 已忽略
}

object AlarmRecords : Table() {
    val id = integer("id").autoIncrement() // 报警记录ID
    val alarmConfigId = integer("alarm_config_id") references AlarmConfigs.id // 报警配置ID
    val chargingStationId = integer("charging_station_id") references ChargingStations.id // 充电桩ID
    val field = varchar("field", length = 20) // 报警字段
    val threshold = double("threshold") // 设定值
    val detectedValue = double("detected_value") // 检测值
    val alarmTime = datetime("alarm_time") // 报警时间
    val status = varchar("status", length = 20).default(AlarmRecordStatus.PENDING.name) // 处理状态
    val processedTime = datetime("processed_time").nullable() // 处理时间
    val processResult = varchar("process_result", length = 500).nullable() // 处理结果
    val createdAt = datetime("created_at") // 创建时间

    override val primaryKey = PrimaryKey(id)
}