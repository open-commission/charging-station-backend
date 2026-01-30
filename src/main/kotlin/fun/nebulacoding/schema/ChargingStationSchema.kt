package `fun`.nebulacoding.schema

import `fun`.nebulacoding.util.TimeUtil
import kotlinx.coroutines.Dispatchers
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.toKotlinLocalDateTime
import kotlinx.serialization.Serializable
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.kotlin.datetime.datetime
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction

@Serializable
data class ChargingStation(
    val id: Int? = null, // 充电桩ID
    val name: String, // 充电桩名称
    val location: String, // 充电桩位置
    val status: ChargingStationStatus, // 充电桩状态
    val voltage: Double, // 电压
    val current: Double, // 电流
    val power: Double, // 功率
    val smokeConcentration: Double, // 烟雾浓度
    val createdAt: LocalDateTime = java.time.LocalDateTime.now().toKotlinLocalDateTime(), // 创建时间
    val updatedAt: LocalDateTime = java.time.LocalDateTime.now().toKotlinLocalDateTime() // 更新时间
)

enum class ChargingStationStatus {
    AVAILABLE,
    CHARGING,
    MAINTENANCE,
    OFFLINE,
    FAULT
}

object ChargingStations : Table() {
    val id = integer("id").autoIncrement() // 充电桩ID
    val name = varchar("name", length = 100) // 充电桩名称
    val location = varchar("location", length = 200) // 充电桩位置
    val status = varchar("status", length = 20) // 充电桩状态
    val voltage = double("voltage") // 电压
    val current = double("current") // 电流
    val power = double("power") // 功率
    val smokeConcentration = double("smoke_concentration") // 烟雾浓度
    val createdAt = datetime("created_at") // 创建时间
    val updatedAt = datetime("updated_at") // 更新时间

    override val primaryKey = PrimaryKey(id)
}