package `fun`.nebulacoding.util

import java.time.LocalDateTime
import java.time.ZoneId


object TimeUtil {
    fun getCurrentTime(): LocalDateTime {
        val zoneId = ZoneId.systemDefault()
        val currentTime = LocalDateTime.now(zoneId)
        return currentTime
    }
}