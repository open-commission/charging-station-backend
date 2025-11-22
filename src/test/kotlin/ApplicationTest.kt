package `fun`.nebulacoding

import `fun`.nebulacoding.util.TcpBusClient
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.server.testing.*
import kotlinx.coroutines.delay
import kotlin.test.Test
import kotlin.test.assertEquals

class ApplicationTest {

    @Test
    fun testRoot() = testApplication {
        application {
            module()
        }
        client.get("/").apply {
            assertEquals(HttpStatusCode.OK, status)
        }
    }

    @Test
    fun testTCPClient() = testApplication {
        val client = TcpBusClient("127.0.0.1", 9000)

        client.connect()

        println("\n=== 示例1：订阅消息 ===")
        client.subscribe("device.status.666")

        println("\n=== 示例2：启动消息接收 ===")
        val job = client.startReceiving { topic, msg ->
            println("收到来自 [$topic] 的消息：$msg")
        }

        println("\n=== 示例3：发布消息 ===")
        repeat(3) { i ->
            client.publish("device.action.666", "Hello #$i from client")
            delay(1000)
        }

        println("\n=== 示例4：继续运行 5 秒钟 ===")

        delay(999999999999999)

        println("\n关闭客户端")
        job.cancel()
        client.close()
    }
}
