package `fun`.nebulacoding.schema

import `fun`.nebulacoding.util.TimeUtil
import kotlinx.coroutines.Dispatchers
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.kotlin.datetime.datetime
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction

@Serializable
data class ChargingStation(
    val id: Int? = null,
    val name: String,
    val location: String,
    val status: ChargingStationStatus,
    val voltage: Double,
    val current: Double,
    val power: Double,
    val temperature: Double,
    val isFireDetected: Boolean = false,
    val createdAt: LocalDateTime = TimeUtil.getCurrentTime(),
    val updatedAt: LocalDateTime = TimeUtil.getCurrentTime()
)

enum class ChargingStationStatus {
    AVAILABLE,
    CHARGING,
    MAINTENANCE,
    OFFLINE,
    FAULT
}

object ChargingStations : Table() {
    val id = integer("id").autoIncrement()
    val name = varchar("name", length = 100)
    val location = varchar("location", length = 200)
    val status = varchar("status", length = 20)
    val voltage = double("voltage")
    val current = double("current")
    val power = double("power")
    val temperature = double("temperature")
    val isFireDetected = bool("is_fire_detected").default(false)
    val createdAt = datetime("created_at")
    val updatedAt = datetime("updated_at")

    override val primaryKey = PrimaryKey(id)
}