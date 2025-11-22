package `fun`.nebulacoding.util

import kotlinx.coroutines.*
import java.io.*
import java.net.Socket
import java.util.concurrent.atomic.AtomicBoolean

class TcpBusClient(
    private val host: String,
    private val port: Int
) {
    private lateinit var socket: Socket
    private lateinit var reader: BufferedReader
    private lateinit var writer: BufferedWriter
    private val isRunning = AtomicBoolean(false)
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    /** 连接服务器 */
    suspend fun connect() = withContext(Dispatchers.IO) {
        socket = Socket(host, port)
        reader = BufferedReader(InputStreamReader(socket.getInputStream()))
        writer = BufferedWriter(OutputStreamWriter(socket.getOutputStream()))
        isRunning.set(true)
        println("✅ 已连接到消息总线 $host:$port")
    }

    /** 订阅主题 */
    suspend fun subscribe(topic: String) = sendCommand("SUB $topic")

    /** 发布消息 */
    suspend fun publish(topic: String, message: String) =
        sendCommand("PUB $topic $message")

    /** 内部发送命令 */
    private suspend fun sendCommand(text: String) = withContext(Dispatchers.IO) {
        if (!isRunning.get()) throw IllegalStateException("客户端未连接")
        writer.write(text)
        writer.write("\n")
        writer.flush()
    }

    /** 启动消息接收 */
    fun startReceiving(onMessage: (topic: String, msg: String) -> Unit): Job {
        return scope.launch {
            try {
                while (isRunning.get()) {
                    val line = reader.readLine() ?: break
                    if (line.startsWith("MSG ")) {
                        val parts = line.split(" ", limit = 3)
                        if (parts.size == 3) {
                            onMessage(parts[1], parts[2])
                        }
                    }
                }
            } catch (e: IOException) {
                if (isRunning.get()) {
                    println("接收出错: ${e.message}")
                } // 否则是主动关闭，不打印
            } finally {
                println("接收协程结束")
            }
        }
    }

    /** 安全关闭客户端 */
    fun close() {
        isRunning.set(false)
        try {
            socket.close()
        } catch (_: Exception) {}
        scope.cancel("客户端关闭")
        println("客户端已关闭")
    }
}
