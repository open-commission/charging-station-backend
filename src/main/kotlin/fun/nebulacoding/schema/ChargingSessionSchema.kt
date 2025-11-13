package `fun`.nebulacoding.schema

import `fun`.nebulacoding.util.TimeUtil
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.kotlin.datetime.datetime

@Serializable
data class ChargingSession(
    val id: Int? = null,
    val stationId: Int,
    val userId: Int,
    val rfidCardId: Int? = null,
    val startTime: LocalDateTime = TimeUtil.getCurrentTime(),
    val endTime: LocalDateTime? = null,
    val startPower: Double,
    val endPower: Double? = null,
    val cost: Double? = null,
    val status: ChargingSessionStatus,
    val createdAt: LocalDateTime = TimeUtil.getCurrentTime()
)

enum class ChargingSessionStatus {
    ACTIVE,
    COMPLETED,
    INTERRUPTED
}

object ChargingSessions : Table() {
    val id = integer("id").autoIncrement()
    val stationId = integer("station_id") references ChargingStations.id
    val userId = integer("user_id")
    val rfidCardId = integer("rfid_card_id").nullable()
    val startTime = datetime("start_time")
    val endTime = datetime("end_time").nullable()
    val startPower = double("start_power")
    val endPower = double("end_power").nullable()
    val cost = double("cost").nullable()
    val status = varchar("status", length = 20)
    val createdAt = datetime("created_at")
    
    override val primaryKey = PrimaryKey(id)
}