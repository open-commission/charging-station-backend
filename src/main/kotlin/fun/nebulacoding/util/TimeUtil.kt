package `fun`.nebulacoding.util

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.Clock
import kotlin.time.ExperimentalTime


object TimeUtil {
    @OptIn(ExperimentalTime::class)
    fun getCurrentTime(): LocalDateTime {
        val currentMoment = Clock.System.now()
        val datetimeInSystemZone = currentMoment.toLocalDateTime(TimeZone.currentSystemDefault())
        return datetimeInSystemZone
    }
}