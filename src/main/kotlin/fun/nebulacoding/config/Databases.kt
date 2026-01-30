package `fun`.nebulacoding.config

import `fun`.nebulacoding.schema.AlarmConfigs
import `fun`.nebulacoding.schema.AlarmRecords
import `fun`.nebulacoding.schema.ChargingSessions
import `fun`.nebulacoding.schema.ChargingStations
import `fun`.nebulacoding.schema.PaymentRecords
import `fun`.nebulacoding.schema.Users
import `fun`.nebulacoding.util.DatabaseMigrationUtil
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.transactions.transaction

fun configureDatabases() {
    val database = "jdbc:h2:./data/db"
    val driver = "org.h2.Driver"
    val user = "sa"
    val password = ""

    Database.connect(
        url = database,
        driver = driver,
        user = user,
        password = password
    )

    transaction {
        // 先创建表（如果不存在）
        SchemaUtils.create(
            ChargingStations,
            ChargingSessions,
            PaymentRecords,
            Users,
            AlarmConfigs,
            AlarmRecords
        )

        // 执行数据库迁移
        DatabaseMigrationUtil.performMigrations()
        
        println("✅ 数据库已连接并检查完成，缺失的表已自动创建，数据库迁移已完成。")
    }
}