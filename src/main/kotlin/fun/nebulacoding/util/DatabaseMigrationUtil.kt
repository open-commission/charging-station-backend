package `fun`.nebulacoding.util

import `fun`.nebulacoding.schema.Users
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.statements.StatementType
import org.jetbrains.exposed.sql.transactions.transaction
import java.util.*

object DatabaseMigrationUtil {
    /**
     * 检查并执行数据库迁移
     */
    fun performMigrations() {
        transaction {
            // 检查uuid列是否已经存在
            var columnExists = false
            try {
                // 尝试查询系统表来确定列是否存在
                exec("SELECT uuid FROM users WHERE 1=0", explicitStatementType = StatementType.SELECT)
                columnExists = true
            } catch (e: Exception) {
                // 如果查询失败，说明列可能不存在
                columnExists = false
            }
            
            // 如果uuid列不存在，则添加它
            if (!columnExists) {
                try {
                    exec("ALTER TABLE users ADD COLUMN uuid VARCHAR(100) UNIQUE DEFAULT ''", explicitStatementType = StatementType.UPDATE)
                    println("✅ 已成功添加uuid列")
                } catch (ex: Exception) {
                    if (ex.message?.contains("already exists") == true || ex.message?.contains("duplicate") == true) {
                        println("✅ uuid列已存在，跳过创建")
                    } else {
                        println("⚠️ 添加uuid列时出错: ${ex.message}")
                        throw ex
                    }
                }
            } else {
                println("✅ uuid列已存在，跳过创建")
            }
            
            // 为现有的没有uuid值的用户分配UUID
            Users.update({ (Users.uuid.isNull()) or (Users.uuid eq "") }) {
                it[uuid] = UUID.randomUUID().toString()
            }
            
            println("✅ 数据库迁移完成：已添加uuid列并为现有用户分配UUID")
            
            // 注意：由于Exposed框架限制，直接删除列比较困难，建议通过数据库迁移脚本来完成
            // 实际部署时，可以使用如下SQL语句手动删除：
            // ALTER TABLE users DROP COLUMN password;
        }
    }
}