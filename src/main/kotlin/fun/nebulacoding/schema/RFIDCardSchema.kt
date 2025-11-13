package `fun`.nebulacoding.schema

import `fun`.nebulacoding.util.TimeUtil
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.kotlin.datetime.datetime

@Serializable
data class RFIDCard(
    val id: Int? = null,
    val cardNumber: String,
    val userId: Int,
    val balance: Double,
    val isActive: Boolean = true,
    val createdAt: LocalDateTime = TimeUtil.getCurrentTime(),
    val updatedAt: LocalDateTime = TimeUtil.getCurrentTime()
)

object RFIDCards : Table() {
    val id = integer("id").autoIncrement()
    val cardNumber = varchar("card_number", length = 50).uniqueIndex()
    val userId = integer("user_id")
    val balance = double("balance")
    val isActive = bool("is_active").default(true)
    val createdAt = datetime("created_at")
    val updatedAt = datetime("updated_at")
    
    override val primaryKey = PrimaryKey(id)
}