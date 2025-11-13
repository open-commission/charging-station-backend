package `fun`.nebulacoding.handler

import `fun`.nebulacoding.schema.RFIDCard
import `fun`.nebulacoding.schema.RFIDCards
import `fun`.nebulacoding.util.TimeUtil
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.ApplicationCall
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq

// 处理获取所有RFID卡的逻辑
suspend fun getAllRFIDCards(call: ApplicationCall) {
    try {
        val cards = RFIDCards.selectAll().map { row ->
            RFIDCard(
                id = row[RFIDCards.id],
                cardNumber = row[RFIDCards.cardNumber],
                userId = row[RFIDCards.userId],
                balance = row[RFIDCards.balance],
                isActive = row[RFIDCards.isActive],
                createdAt = row[RFIDCards.createdAt],
                updatedAt = row[RFIDCards.updatedAt]
            )
        }
        call.respond(HttpStatusCode.OK, cards)
    } catch (e: Exception) {
        call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Failed to retrieve RFID cards"))
    }
}

// 处理创建RFID卡的逻辑
suspend fun createRFIDCard(call: ApplicationCall) {
    try {
        val card = call.receive<RFIDCard>()
        val id = RFIDCards.insert {
            it[cardNumber] = card.cardNumber
            it[userId] = card.userId
            it[balance] = card.balance
            it[isActive] = card.isActive
            it[createdAt] = card.createdAt
            it[updatedAt] = card.updatedAt
        }[RFIDCards.id]
        call.respond(HttpStatusCode.Created, mapOf("id" to id))
    } catch (e: Exception) {
        call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid RFID card data"))
    }
}

// 处理获取单个RFID卡的逻辑
suspend fun getRFIDCardById(call: ApplicationCall) {
    try {
        val id = call.parameters["id"]?.toInt() ?: throw IllegalArgumentException("Invalid ID")
        val card = RFIDCards.selectAll().where { RFIDCards.id eq id }.map { row ->
            RFIDCard(
                id = row[RFIDCards.id],
                cardNumber = row[RFIDCards.cardNumber],
                userId = row[RFIDCards.userId],
                balance = row[RFIDCards.balance],
                isActive = row[RFIDCards.isActive],
                createdAt = row[RFIDCards.createdAt],
                updatedAt = row[RFIDCards.updatedAt]
            )
        }.singleOrNull()
        
        if (card != null) {
            call.respond(HttpStatusCode.OK, card)
        } else {
            call.respond(HttpStatusCode.NotFound, mapOf("error" to "RFID card not found"))
        }
    } catch (e: Exception) {
        call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid ID"))
    }
}

// 处理更新RFID卡的逻辑
suspend fun updateRFIDCard(call: ApplicationCall) {
    try {
        val id = call.parameters["id"]?.toInt() ?: throw IllegalArgumentException("Invalid ID")
        val card = call.receive<RFIDCard>()
        val updated = RFIDCards.update({ RFIDCards.id eq id }) {
            it[cardNumber] = card.cardNumber
            it[userId] = card.userId
            it[balance] = card.balance
            it[isActive] = card.isActive
            it[updatedAt] = TimeUtil.getCurrentTime()
        } > 0
        
        if (updated) {
            call.respond(HttpStatusCode.OK, mapOf("message" to "RFID card updated successfully"))
        } else {
            call.respond(HttpStatusCode.NotFound, mapOf("error" to "RFID card not found"))
        }
    } catch (e: Exception) {
        call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid data or ID"))
    }
}

// 处理删除RFID卡的逻辑
suspend fun deleteRFIDCard(call: ApplicationCall) {
    try {
        val id = call.parameters["id"]?.toInt() ?: throw IllegalArgumentException("Invalid ID")
        val deleted = RFIDCards.deleteWhere { RFIDCards.id.eq(id) } > 0
        
        if (deleted) {
            call.respond(HttpStatusCode.OK, mapOf("message" to "RFID card deleted successfully"))
        } else {
            call.respond(HttpStatusCode.NotFound, mapOf("error" to "RFID card not found"))
        }
    } catch (e: Exception) {
        call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid ID"))
    }
}

// 处理根据卡号获取RFID卡的逻辑
suspend fun getRFIDCardByNumber(call: ApplicationCall) {
    try {
        val cardNumber = call.parameters["cardNumber"] ?: throw IllegalArgumentException("Invalid card number")
        val card = RFIDCards.selectAll().where { RFIDCards.cardNumber eq cardNumber }.map { row ->
            RFIDCard(
                id = row[RFIDCards.id],
                cardNumber = row[RFIDCards.cardNumber],
                userId = row[RFIDCards.userId],
                balance = row[RFIDCards.balance],
                isActive = row[RFIDCards.isActive],
                createdAt = row[RFIDCards.createdAt],
                updatedAt = row[RFIDCards.updatedAt]
            )
        }.singleOrNull()
        
        if (card != null) {
            call.respond(HttpStatusCode.OK, card)
        } else {
            call.respond(HttpStatusCode.NotFound, mapOf("error" to "RFID card not found"))
        }
    } catch (e: Exception) {
        call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid card number"))
    }
}