package `fun`.nebulacoding.schema

import `fun`.nebulacoding.util.TimeUtil
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.kotlin.datetime.datetime

@Serializable
data class PaymentRecord(
    val id: Int? = null,
    val userId: Int,
    val sessionId: Int? = null,
    val amount: Double,
    val type: PaymentType,
    val description: String,
    val createdAt: LocalDateTime = TimeUtil.getCurrentTime()
)

enum class PaymentType {
    CHARGE,
    RECHARGE,
    REFUND
}

object PaymentRecords : Table() {
    val id = integer("id").autoIncrement()
    val userId = integer("user_id")
    val sessionId = integer("session_id").nullable()
    val amount = double("amount")
    val type = varchar("type", length = 20)
    val description = varchar("description", length = 200)
    val createdAt = datetime("created_at")
    
    override val primaryKey = PrimaryKey(id)
}