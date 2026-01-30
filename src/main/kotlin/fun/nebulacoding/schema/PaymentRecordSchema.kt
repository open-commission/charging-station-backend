package `fun`.nebulacoding.schema

import `fun`.nebulacoding.util.TimeUtil
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.toKotlinLocalDateTime
import kotlinx.serialization.Serializable
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.kotlin.datetime.datetime

@Serializable
data class PaymentRecord(
    val id: Int? = null, // 支付记录ID
    val userId: Int, // 用户ID
    val sessionId: Int? = null, // 会话ID
    val amount: Double, // 金额
    val type: PaymentType, // 类型
    val description: String, // 描述
    val createdAt: LocalDateTime = java.time.LocalDateTime.now().toKotlinLocalDateTime() // 创建时间
)

enum class PaymentType {
    CHARGE,
    RECHARGE,
    REFUND
}

object PaymentRecords : Table() {
    val id = integer("id").autoIncrement() // 支付记录ID
    val userId = integer("user_id") // 用户ID
    val sessionId = integer("session_id").nullable() // 会话ID
    val amount = double("amount") // 金额
    val type = varchar("type", length = 20) // 类型
    val description = varchar("description", length = 200) // 描述
    val createdAt = datetime("created_at") // 创建时间
    
    override val primaryKey = PrimaryKey(id)
}