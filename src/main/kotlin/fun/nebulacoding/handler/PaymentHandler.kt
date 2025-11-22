package `fun`.nebulacoding.handler

import `fun`.nebulacoding.schema.PaymentRecord
import `fun`.nebulacoding.schema.PaymentRecords
import `fun`.nebulacoding.schema.PaymentType
import `fun`.nebulacoding.util.ResponseUtil
import io.ktor.server.application.ApplicationCall
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.transactions.transaction

// 处理获取所有支付记录的逻辑
suspend fun getAllPaymentRecords(call: ApplicationCall) {
    try {
        val payments = transaction {
            PaymentRecords.selectAll().map { row ->
                PaymentRecord(
                    id = row[PaymentRecords.id],
                    userId = row[PaymentRecords.userId],
                    sessionId = row[PaymentRecords.sessionId],
                    amount = row[PaymentRecords.amount],
                    type = PaymentType.valueOf(row[PaymentRecords.type]),
                    description = row[PaymentRecords.description],
                    createdAt = row[PaymentRecords.createdAt]
                )
            }
        }
        call.respond(ResponseUtil.success(payments))
    } catch (e: Exception) {
        call.respond(ResponseUtil.error<String>(500, "Failed to retrieve payment records"))
    }
}

// 处理创建支付记录的逻辑
suspend fun createPaymentRecord(call: ApplicationCall) {
    try {
        val record = call.receive<PaymentRecord>()
        val id = transaction {
            PaymentRecords.insert {
                it[userId] = record.userId
                it[sessionId] = record.sessionId
                it[amount] = record.amount
                it[type] = record.type.name
                it[description] = record.description
                it[createdAt] = record.createdAt
            }[PaymentRecords.id]
        }
        call.respond(ResponseUtil.created(mapOf("id" to id)))
    } catch (e: Exception) {
        call.respond(ResponseUtil.badRequest<String>("Invalid payment record data"))
    }
}

// 处理获取单个支付记录的逻辑
suspend fun getPaymentRecordById(call: ApplicationCall) {
    try {
        val id = call.parameters["id"]?.toInt() ?: throw IllegalArgumentException("Invalid ID")
        val record = transaction {
            PaymentRecords.selectAll().where { PaymentRecords.id eq id }.map { row ->
                PaymentRecord(
                    id = row[PaymentRecords.id],
                    userId = row[PaymentRecords.userId],
                    sessionId = row[PaymentRecords.sessionId],
                    amount = row[PaymentRecords.amount],
                    type = PaymentType.valueOf(row[PaymentRecords.type]),
                    description = row[PaymentRecords.description],
                    createdAt = row[PaymentRecords.createdAt]
                )
            }.singleOrNull()
        }

        if (record != null) {
            call.respond(ResponseUtil.success(record))
        } else {
            call.respond(ResponseUtil.notFound<String>("Payment record not found"))
        }
    } catch (e: Exception) {
        call.respond(ResponseUtil.badRequest<String>("Invalid ID"))
    }
}

// 处理根据用户ID获取支付记录的逻辑
suspend fun getPaymentRecordsByUserId(call: ApplicationCall) {
    try {
        val userId = call.parameters["userId"]?.toInt() ?: throw IllegalArgumentException("Invalid user ID")
        val records = transaction {
            PaymentRecords.selectAll().where { PaymentRecords.userId eq userId }.map { row ->
                PaymentRecord(
                    id = row[PaymentRecords.id],
                    userId = row[PaymentRecords.userId],
                    sessionId = row[PaymentRecords.sessionId],
                    amount = row[PaymentRecords.amount],
                    type = PaymentType.valueOf(row[PaymentRecords.type]),
                    description = row[PaymentRecords.description],
                    createdAt = row[PaymentRecords.createdAt]
                )
            }
        }
        call.respond(ResponseUtil.success(records))
    } catch (e: Exception) {
        call.respond(ResponseUtil.badRequest<String>("Invalid user ID"))
    }
}