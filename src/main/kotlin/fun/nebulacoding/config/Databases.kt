package `fun`.nebulacoding.config

import `fun`.nebulacoding.schema.AlarmConfigs
import `fun`.nebulacoding.schema.AlarmRecords
import `fun`.nebulacoding.schema.ChargingSessions
import `fun`.nebulacoding.schema.ChargingStations
import `fun`.nebulacoding.schema.PaymentRecords
import `fun`.nebulacoding.schema.Users
import io.ktor.server.application.*
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.transactions.transaction

fun Application.configureDatabases() {
    val database = environment.config.property("storage.jdbc.url").getString()
    val driver = environment.config.property("storage.jdbc.driver").getString()
    val user = environment.config.property("storage.jdbc.user").getString()
    val password = environment.config.property("storage.jdbc.password").getString()

    Database.connect(
        url = database,
        driver = driver,
        user = user,
        password = password
    )

    transaction {
        // 可一次性传入多个表对象
        SchemaUtils.create(
            ChargingStations,
            ChargingSessions,
            PaymentRecords,
            Users,
            AlarmConfigs,
            AlarmRecords
        )

        println("✅ 数据库已连接并检查完成，缺失的表已自动创建。")
    }
}