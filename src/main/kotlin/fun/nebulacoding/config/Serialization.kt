package `fun`.nebulacoding.config

import com.fasterxml.jackson.core.JsonGenerator
import com.fasterxml.jackson.databind.JsonSerializer
import com.fasterxml.jackson.databind.SerializationFeature
import com.fasterxml.jackson.databind.SerializerProvider
import com.fasterxml.jackson.databind.module.SimpleModule
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule
import com.fasterxml.jackson.module.kotlin.KotlinModule
import io.ktor.serialization.jackson.*
import io.ktor.server.application.*
import io.ktor.server.plugins.contentnegotiation.*
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.toJavaLocalDateTime
import java.time.format.DateTimeFormatter

class LocalDateTimeKotlinxSerializer : JsonSerializer<LocalDateTime>() {
    private val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

    override fun serialize(
        value: LocalDateTime,
        gen: JsonGenerator,
        serializers: SerializerProvider
    ) {
        // 转换为 java.time.LocalDateTime 再格式化输出
        val javaTime = value.toJavaLocalDateTime()
        gen.writeString(javaTime.format(formatter))
    }
}

fun Application.configureSerialization() {
    install(ContentNegotiation) {
        jackson {
            // 支持 Kotlin 特性
            registerModule(KotlinModule.Builder().build())

            // 支持 Java 8 日期/时间类型 (LocalDateTime, LocalTime, ZonedDateTime)
            registerModule(JavaTimeModule())

            val module = SimpleModule()
            module.addSerializer(LocalDateTime::class.java, LocalDateTimeKotlinxSerializer())
            registerModule(module)

            // 格式化输出 JSON
            enable(SerializationFeature.INDENT_OUTPUT)

            // 不将日期序列化为时间戳，改为 ISO-8601 格式
            disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)

        }
    }
}
