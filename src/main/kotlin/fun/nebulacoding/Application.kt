package `fun`.nebulacoding

import `fun`.nebulacoding.config.configureDatabases
import `fun`.nebulacoding.config.configureHTTP
import `fun`.nebulacoding.config.configureRabbitMQ
import `fun`.nebulacoding.config.configureSecurity
import `fun`.nebulacoding.config.configureSerialization
import `fun`.nebulacoding.config.configureSockets
import `fun`.nebulacoding.config.configureRouting
import io.ktor.server.application.*

fun main(args: Array<String>) {
    io.ktor.server.cio.EngineMain.main(args)
}

fun Application.module() {
    configureHTTP()
    configureSecurity()
    configureSerialization()
    configureDatabases()
    configureSockets()
    configureRouting()
//    configureRabbitMQ()
}