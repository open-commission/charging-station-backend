package `fun`.nebulacoding.schema

import `fun`.nebulacoding.util.TimeUtil
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.kotlin.datetime.datetime

@Serializable
data class User(
    val id: Int? = null,
    val username: String,
    val email: String,
    val phone: String,
    val fullName: String,
    val balance: Double = 0.0,
    val createdAt: LocalDateTime = TimeUtil.getCurrentTime(),
    val updatedAt: LocalDateTime = TimeUtil.getCurrentTime()
)

object Users : Table() {
    val id = integer("id").autoIncrement()
    val username = varchar("username", length = 50).uniqueIndex()
    val email = varchar("email", length = 100).uniqueIndex()
    val phone = varchar("phone", length = 20)
    val fullName = varchar("full_name", length = 100)
    val balance = double("balance").default(0.0)
    val createdAt = datetime("created_at")
    val updatedAt = datetime("updated_at")
    
    override val primaryKey = PrimaryKey(id)
}