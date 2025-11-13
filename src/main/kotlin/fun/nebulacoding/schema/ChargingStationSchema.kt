package `fun`.nebulacoding.schema

import `fun`.nebulacoding.util.TimeUtil
import kotlinx.coroutines.Dispatchers
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.kotlin.datetime.datetime
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction
import org.jetbrains.exposed.sql.transactions.transaction



@Serializable
data class ChargingStation(
    val id: Int? = null,
    val name: String,
    val location: String,
    val status: ChargingStationStatus,
    val voltage: Double,
    val current: Double,
    val power: Double,
    val temperature: Double,
    val isFireDetected: Boolean = false,
    val createdAt: LocalDateTime = TimeUtil.getCurrentTime(),
    val updatedAt: LocalDateTime = TimeUtil.getCurrentTime()
)

@Serializable
data class ChargingSession(
    val id: Int? = null,
    val stationId: Int,
    val userId: Int,
    val rfidCardId: Int? = null,
    val startTime: LocalDateTime = TimeUtil.getCurrentTime(),
    val endTime: LocalDateTime? = null,
    val startPower: Double,
    val endPower: Double? = null,
    val cost: Double? = null,
    val status: ChargingSessionStatus,
    val createdAt: LocalDateTime = TimeUtil.getCurrentTime()
)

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

@Serializable
data class PaymentRecord(
    val id: Int? = null,
    val userId: Int,
    val sessionId: Int? = null,
    val amount: Double,
    val type: PaymentType,
    val description: String,
    val createdAt: LocalDateTime = TimeUtil.getCurrentTime()
)

enum class ChargingStationStatus {
    AVAILABLE,
    CHARGING,
    MAINTENANCE,
    OFFLINE,
    FAULT
}

enum class ChargingSessionStatus {
    ACTIVE,
    COMPLETED,
    INTERRUPTED
}

enum class PaymentType {
    CHARGE,
    RECHARGE,
    REFUND
}

class ChargingStationService(database: Database) {
    object ChargingStations : Table() {
        val id = integer("id").autoIncrement()
        val name = varchar("name", length = 100)
        val location = varchar("location", length = 200)
        val status = varchar("status", length = 20)
        val voltage = double("voltage")
        val current = double("current")
        val power = double("power")
        val temperature = double("temperature")
        val isFireDetected = bool("is_fire_detected").default(false)
        val createdAt = datetime("created_at")
        val updatedAt = datetime("updated_at")
        
        override val primaryKey = PrimaryKey(id)
    }
    
    object ChargingSessions : Table() {
        val id = integer("id").autoIncrement()
        val stationId = integer("station_id") references ChargingStations.id
        val userId = integer("user_id")
        val rfidCardId = integer("rfid_card_id").nullable()
        val startTime = datetime("start_time")
        val endTime = datetime("end_time").nullable()
        val startPower = double("start_power")
        val endPower = double("end_power").nullable()
        val cost = double("cost").nullable()
        val status = varchar("status", length = 20)
        val createdAt = datetime("created_at")
        
        override val primaryKey = PrimaryKey(id)
    }
    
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
    
    object PaymentRecords : Table() {
        val id = integer("id").autoIncrement()
        val userId = integer("user_id")
        val sessionId = integer("session_id").nullable()
        val amount = double("amount")
        val type = varchar("type", length = 20)
        val description = varchar("description", length = 200)
        val createdAt = datetime("created_at")
        
        override val primaryKey = PrimaryKey(id)
    }

    init {
        transaction(database) {
            SchemaUtils.create(
                ChargingStations,
                ChargingSessions,
                RFIDCards,
                Users,
                PaymentRecords
            )
        }
    }
    
    // Charging Station methods
    suspend fun createChargingStation(station: ChargingStation): Int = dbQuery {
        ChargingStations.insert {
            it[name] = station.name
            it[location] = station.location
            it[status] = station.status.name
            it[voltage] = station.voltage
            it[current] = station.current
            it[power] = station.power
            it[temperature] = station.temperature
            it[isFireDetected] = station.isFireDetected
            it[createdAt] = station.createdAt
            it[updatedAt] = station.updatedAt
        }[ChargingStations.id]
    }
    
    suspend fun getAllChargingStations(): List<ChargingStation> = dbQuery {
        ChargingStations.selectAll().map { rowToChargingStation(it) }
    }
    
    suspend fun getChargingStationById(id: Int): ChargingStation? = dbQuery {
        ChargingStations.select { ChargingStations.id eq id }.map { rowToChargingStation(it) }.singleOrNull()
    }
    
    suspend fun updateChargingStation(id: Int, station: ChargingStation): Boolean = dbQuery {
        ChargingStations.update({ ChargingStations.id eq id }) {
            it[name] = station.name
            it[location] = station.location
            it[status] = station.status.name
            it[voltage] = station.voltage
            it[current] = station.current
            it[power] = station.power
            it[temperature] = station.temperature
            it[isFireDetected] = station.isFireDetected
            it[updatedAt] = TimeUtil.getCurrentTime()
        } > 0
    }
    
    suspend fun deleteChargingStation(id: Int): Boolean = dbQuery {
        ChargingStations.deleteWhere { ChargingStations.id.eq(id) } > 0
    }
    
    // Charging Session methods
    suspend fun createChargingSession(session: ChargingSession): Int = dbQuery {
        ChargingSessions.insert {
            it[stationId] = session.stationId
            it[userId] = session.userId
            it[rfidCardId] = session.rfidCardId
            it[startTime] = session.startTime
            it[startPower] = session.startPower
            it[status] = session.status.name
            it[createdAt] = session.createdAt
        }[ChargingSessions.id]
    }
    
    suspend fun getAllChargingSessions(): List<ChargingSession> = dbQuery {
        ChargingSessions.selectAll().map { rowToChargingSession(it) }
    }
    
    suspend fun getChargingSessionById(id: Int): ChargingSession? = dbQuery {
        ChargingSessions.select { ChargingSessions.id eq id }.map { rowToChargingSession(it) }.singleOrNull()
    }
    
    suspend fun updateChargingSession(id: Int, session: ChargingSession): Boolean = dbQuery {
        ChargingSessions.update({ ChargingSessions.id eq id }) {
            it[endTime] = session.endTime
            it[endPower] = session.endPower
            it[cost] = session.cost
            it[status] = session.status.name
        } > 0
    }
    
    suspend fun getActiveSessionsByStationId(stationId: Int): List<ChargingSession> = dbQuery {
        ChargingSessions.select {
            (ChargingSessions.stationId eq stationId) and
                    (ChargingSessions.status eq ChargingSessionStatus.ACTIVE.name)
        }.map { rowToChargingSession(it) }
    }
    
    // RFID Card methods
    suspend fun createRFIDCard(card: RFIDCard): Int = dbQuery {
        RFIDCards.insert {
            it[cardNumber] = card.cardNumber
            it[userId] = card.userId
            it[balance] = card.balance
            it[isActive] = card.isActive
            it[createdAt] = card.createdAt
            it[updatedAt] = card.updatedAt
        }[RFIDCards.id]
    }
    
    suspend fun getAllRFIDCards(): List<RFIDCard> = dbQuery {
        RFIDCards.selectAll().map { rowToRFIDCard(it) }
    }
    
    suspend fun getRFIDCardById(id: Int): RFIDCard? = dbQuery {
        RFIDCards.select { RFIDCards.id eq id }.map { rowToRFIDCard(it) }.singleOrNull()
    }
    
    suspend fun getRFIDCardByNumber(cardNumber: String): RFIDCard? = dbQuery {
        RFIDCards.select { RFIDCards.cardNumber eq cardNumber }.map { rowToRFIDCard(it) }.singleOrNull()
    }
    
    suspend fun updateRFIDCard(id: Int, card: RFIDCard): Boolean = dbQuery {
        RFIDCards.update({ RFIDCards.id eq id }) {
            it[cardNumber] = card.cardNumber
            it[userId] = card.userId
            it[balance] = card.balance
            it[isActive] = card.isActive
            it[updatedAt] = TimeUtil.getCurrentTime()
        } > 0
    }
    
    suspend fun deleteRFIDCard(id: Int): Boolean = dbQuery {
        RFIDCards.deleteWhere { RFIDCards.id.eq(id) } > 0
    }
    
    // User methods
    suspend fun createUser(user: User): Int = dbQuery {
        Users.insert {
            it[username] = user.username
            it[email] = user.email
            it[phone] = user.phone
            it[fullName] = user.fullName
            it[balance] = user.balance
            it[createdAt] = user.createdAt
            it[updatedAt] = user.updatedAt
        }[Users.id]
    }
    
    suspend fun getAllUsers(): List<User> = dbQuery {
        Users.selectAll().map { rowToUser(it) }
    }
    
    suspend fun getUserById(id: Int): User? = dbQuery {
        Users.select { Users.id eq id }.map { rowToUser(it) }.singleOrNull()
    }
    
    suspend fun getUserByUsername(username: String): User? = dbQuery {
        Users.select { Users.username eq username }.map { rowToUser(it) }.singleOrNull()
    }
    
    suspend fun updateUser(id: Int, user: User): Boolean = dbQuery {
        Users.update({ Users.id eq id }) {
            it[username] = user.username
            it[email] = user.email
            it[phone] = user.phone
            it[fullName] = user.fullName
            it[balance] = user.balance
            it[updatedAt] = TimeUtil.getCurrentTime()
        } > 0
    }
    
    suspend fun deleteUser(id: Int): Boolean = dbQuery {
        Users.deleteWhere { Users.id.eq(id) } > 0
    }
    
    // Payment Record methods
    suspend fun createPaymentRecord(record: PaymentRecord): Int = dbQuery {
        PaymentRecords.insert {
            it[userId] = record.userId
            it[sessionId] = record.sessionId
            it[amount] = record.amount
            it[type] = record.type.name
            it[description] = record.description
            it[createdAt] = record.createdAt
        }[PaymentRecords.id]
    }
    
    suspend fun getAllPaymentRecords(): List<PaymentRecord> = dbQuery {
        PaymentRecords.selectAll().map { rowToPaymentRecord(it) }
    }
    
    suspend fun getPaymentRecordsByUserId(userId: Int): List<PaymentRecord> = dbQuery {
        PaymentRecords.select { PaymentRecords.userId eq userId }.map { rowToPaymentRecord(it) }
    }
    
    suspend fun getPaymentRecordById(id: Int): PaymentRecord? = dbQuery {
        PaymentRecords.select { PaymentRecords.id eq id }.map { rowToPaymentRecord(it) }.singleOrNull()
    }
    
    // Helper methods to convert ResultRow to data classes
    private fun rowToChargingStation(row: ResultRow): ChargingStation {
        return ChargingStation(
            id = row[ChargingStations.id],
            name = row[ChargingStations.name],
            location = row[ChargingStations.location],
            status = ChargingStationStatus.valueOf(row[ChargingStations.status]),
            voltage = row[ChargingStations.voltage],
            current = row[ChargingStations.current],
            power = row[ChargingStations.power],
            temperature = row[ChargingStations.temperature],
            isFireDetected = row[ChargingStations.isFireDetected],
            createdAt = row[ChargingStations.createdAt],
            updatedAt = row[ChargingStations.updatedAt]
        )
    }
    
    private fun rowToChargingSession(row: ResultRow): ChargingSession {
        return ChargingSession(
            id = row[ChargingSessions.id],
            stationId = row[ChargingSessions.stationId],
            userId = row[ChargingSessions.userId],
            rfidCardId = row[ChargingSessions.rfidCardId],
            startTime = row[ChargingSessions.startTime],
            endTime = row[ChargingSessions.endTime],
            startPower = row[ChargingSessions.startPower],
            endPower = row[ChargingSessions.endPower],
            cost = row[ChargingSessions.cost],
            status = ChargingSessionStatus.valueOf(row[ChargingSessions.status]),
            createdAt = row[ChargingSessions.createdAt]
        )
    }
    
    private fun rowToRFIDCard(row: ResultRow): RFIDCard {
        return RFIDCard(
            id = row[RFIDCards.id],
            cardNumber = row[RFIDCards.cardNumber],
            userId = row[RFIDCards.userId],
            balance = row[RFIDCards.balance],
            isActive = row[RFIDCards.isActive],
            createdAt = row[RFIDCards.createdAt],
            updatedAt = row[RFIDCards.updatedAt]
        )
    }
    
    private fun rowToUser(row: ResultRow): User {
        return User(
            id = row[Users.id],
            username = row[Users.username],
            email = row[Users.email],
            phone = row[Users.phone],
            fullName = row[Users.fullName],
            balance = row[Users.balance],
            createdAt = row[Users.createdAt],
            updatedAt = row[Users.updatedAt]
        )
    }
    
    private fun rowToPaymentRecord(row: ResultRow): PaymentRecord {
        return PaymentRecord(
            id = row[PaymentRecords.id],
            userId = row[PaymentRecords.userId],
            sessionId = row[PaymentRecords.sessionId],
            amount = row[PaymentRecords.amount],
            type = PaymentType.valueOf(row[PaymentRecords.type]),
            description = row[PaymentRecords.description],
            createdAt = row[PaymentRecords.createdAt]
        )
    }
    
    private suspend fun <T> dbQuery(block: suspend () -> T): T =
        newSuspendedTransaction(Dispatchers.IO) { block() }
}