package `fun`.nebulacoding.config

import io.github.damir.denis.tudor.ktor.server.rabbitmq.RabbitMQ
import io.github.damir.denis.tudor.ktor.server.rabbitmq.dsl.*
import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob

fun Application.configureRabbitMQ() {
    // 可选：自定义协程作用域与异常处理
    val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
        println("RabbitMQ Exception: $throwable")
    }
    val rabbitMQScope = CoroutineScope(SupervisorJob() + exceptionHandler)

    // 安装 RabbitMQ 插件
    install(RabbitMQ) {
        uri = "amqp://nebula:wsfzc021225%40FWQ@192.168.100.100:5672"
        defaultConnectionName = "default"
        connectionAttempts = 5
        attemptDelay = 5
        dispatcherThreadPollSize = 3
        tlsEnabled = false
        scope = rabbitMQScope
    }

    // 队列与交换机绑定
    rabbitmq {
        queueBind {
            queue = "demo-queue"
            exchange = "demo-exchange"
            routingKey = "demo-routing-key"

            queueDeclare {
                queue = "demo-queue"      // ★ 必须显式设置队列名
                durable = true
                autoDelete = false
                exclusive = false
            }

            exchangeDeclare {
                exchange = "demo-exchange"  // ★ 必须显式声明交换机名
                type = "direct"
                durable = true
            }
        }
    }

    routing {

        // 发送消息
        get("/send") {
            repeat(5) { index ->
                rabbitmq {
                    basicPublish {
                        exchange = "demo-exchange"
                        routingKey = "demo-routing-key"

                        message { "Hello RabbitMQ! Random: $index" }

                        properties = basicProperties {
                            correlationId = "ktor-$index"
                            headers = mapOf("source" to "ktor")
                        }
                    }
                }
            }
            call.respond("Sent 5 messages to demo-queue")
        }


        // 消费消息
        get("/receive") {
            rabbitmq {
                basicConsume {
                    queue = "demo-queue"
                    autoAck = true
                    coroutinePollSize = 10

                    deliverCallback<String> { message ->
                        println("Received body: ${message.body}")
                        println("Delivery tag: ${message.envelope.deliveryTag}")
                        println("Routing key: ${message.envelope.routingKey}")
                    }
                }
            }
            call.respond("Started consuming messages from demo-queue. Check logs for output.")
        }
    }
}
