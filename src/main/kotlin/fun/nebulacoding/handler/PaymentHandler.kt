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
        val id = call.request.queryParameters["id"]
        val userId = call.request.queryParameters["userId"]
        val sessionId = call.request.queryParameters["sessionId"]
        val type = call.request.queryParameters["type"]
        val minAmount = call.request.queryParameters["minAmount"]?.toDoubleOrNull()
        val maxAmount = call.request.queryParameters["maxAmount"]?.toDoubleOrNull()
        val description = call.request.queryParameters["description"]
        
        val payments = transaction {
            var query = PaymentRecords.selectAll().where {
                // ID精确匹配
                (id?.toIntOrNull()?.let { PaymentRecords.id eq it } ?: Op.TRUE) and
                // 用户ID精确匹配
                (userId?.toIntOrNull()?.let { PaymentRecords.userId eq it } ?: Op.TRUE) and
                // 会话ID精确匹配
                (sessionId?.toIntOrNull()?.let { PaymentRecords.sessionId eq it } ?: Op.TRUE) and
                // 类型精确匹配
                (type?.let { PaymentRecords.type eq it } ?: Op.TRUE) and
                // 金额范围
                (minAmount?.let { PaymentRecords.amount greaterEq it } ?: Op.TRUE) and
                (maxAmount?.let { PaymentRecords.amount lessEq it } ?: Op.TRUE) and
                // 描述模糊匹配
                (description?.let { PaymentRecords.description like "%$it%" } ?: Op.TRUE)
            }
            
            query.map { row ->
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
        call.respond(ResponseUtil.error<String>(500, "Failed to retrieve payment records: ${e.message}"))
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