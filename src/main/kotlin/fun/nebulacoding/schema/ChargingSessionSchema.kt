package `fun`.nebulacoding.schema

import `fun`.nebulacoding.util.TimeUtil
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.toKotlinLocalDateTime
import kotlinx.serialization.Serializable
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.kotlin.datetime.datetime

@Serializable
data class ChargingSession(
    val id: Int? = null, // 充电会话ID
    val stationId: Int, // 充电桩ID
    val userId: Int, // 用户ID
    val startTime: LocalDateTime = java.time.LocalDateTime.now().toKotlinLocalDateTime(), // 开始时间
    val endTime: LocalDateTime? = null, // 结束时间
    val startPower: Double, // 开始电量
    val endPower: Double? = null, // 结束电量
    val cost: Double? = null, // 费用
    val status: ChargingSessionStatus, // 会话状态
    val createdAt: LocalDateTime = java.time.LocalDateTime.now().toKotlinLocalDateTime() // 创建时间
)

enum class ChargingSessionStatus {
    ACTIVE,
    COMPLETED,
    INTERRUPTED
}

object ChargingSessions : Table() {
    val id = integer("id").autoIncrement() // 充电会话ID
    val stationId = integer("station_id") references ChargingStations.id // 充电桩ID
    val userId = integer("user_id") // 用户ID
    val startTime = datetime("start_time") // 开始时间
    val endTime = datetime("end_time").nullable() // 结束时间
    val startPower = double("start_power") // 开始电量
    val endPower = double("end_power").nullable() // 结束电量
    val cost = double("cost").nullable() // 费用
    val status = varchar("status", length = 20) // 会话状态
    val createdAt = datetime("created_at") // 创建时间
    
    override val primaryKey = PrimaryKey(id)
}