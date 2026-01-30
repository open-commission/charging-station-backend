package `fun`.nebulacoding.schema

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.toKotlinLocalDateTime
import kotlinx.serialization.Serializable
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.kotlin.datetime.datetime

@Serializable
data class AlarmConfig(
    val id: Int? = null, // 报警配置ID
    val chargingStationId: Int, // 充电桩ID
    val field: AlarmField, // 检测字段
    val condition: AlarmCondition, // 条件
    val threshold: Double, // 设定值
    val isEnabled: Boolean = true, // 是否启用
    val createdAt: LocalDateTime = java.time.LocalDateTime.now().toKotlinLocalDateTime(), // 创建时间
    val updatedAt: LocalDateTime = java.time.LocalDateTime.now().toKotlinLocalDateTime() // 更新时间
)

enum class AlarmField {
    VOLTAGE,      // 电压
    CURRENT,      // 电流
    POWER,        // 功率
    SMOKE_CONCENTRATION  // 烟雾浓度
}

enum class AlarmCondition {
    GREATER_THAN,  // 大于
    LESS_THAN,     // 小于
    EQUALS         // 等于
}

object AlarmConfigs : Table() {
    val id = integer("id").autoIncrement() // 报警配置ID
    val chargingStationId = integer("charging_station_id") references ChargingStations.id // 充电桩ID
    val field = varchar("field", length = 20) // 检测字段
    val condition = varchar("condition", length = 20) // 条件
    val threshold = double("threshold") // 设定值
    val isEnabled = bool("is_enabled").default(true) // 是否启用
    val createdAt = datetime("created_at") // 创建时间
    val updatedAt = datetime("updated_at") // 更新时间

    override val primaryKey = PrimaryKey(id)
}