package `fun`.nebulacoding.schema

import `fun`.nebulacoding.util.TimeUtil
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.toKotlinLocalDateTime
import kotlinx.serialization.Serializable
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.kotlin.datetime.datetime

@Serializable
data class User(
    val id: Int? = null, // 用户ID
    val username: String, // 用户名
    val uuid: String, // SSO UUID
    val email: String, // 邮箱
    val phone: String, // 电话
    val fullName: String, // 姓名
    val role: UserRole = UserRole.USER, // 权限角色
    val balance: Double = 0.0, // 余额
    val createdAt: LocalDateTime = java.time.LocalDateTime.now().toKotlinLocalDateTime(), // 创建时间
    val updatedAt: LocalDateTime = java.time.LocalDateTime.now().toKotlinLocalDateTime() // 更新时间
)

enum class UserRole {
    ADMIN,  // 管理员
    USER    // 普通用户
}

object Users : Table() {
    val id = integer("id").autoIncrement() // 用户ID
    val username = varchar("username", length = 50).uniqueIndex() // 用户名
    val uuid = varchar("uuid", length = 100).uniqueIndex() // SSO UUID
    val email = varchar("email", length = 100).uniqueIndex() // 邮箱
    val phone = varchar("phone", length = 20) // 电话
    val fullName = varchar("full_name", length = 100) // 姓名
    val role = varchar("role", length = 20).default(UserRole.USER.name) // 权限角色
    val balance = double("balance").default(0.0) // 余额
    val createdAt = datetime("created_at") // 创建时间
    val updatedAt = datetime("updated_at") // 更新时间
    
    override val primaryKey = PrimaryKey(id)
}