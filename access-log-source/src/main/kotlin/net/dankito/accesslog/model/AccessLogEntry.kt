package net.dankito.accesslog.model

import net.dankito.datetime.Instant
import net.dankito.datetime.format.pattern.DateTimeComponentFormatter
import net.dankito.datetime.format.pattern.DateTimeFormatPatternParser

data class AccessLogEntry(
    val timestamp: Instant,

    val callerIpAddress: String,
    val userAgent: String? = null,
    val path: String,
    val statusCode: Int,

    val username: String? = null,
    val upstream: String? = null,
    val bytesSent: Long? = null,
) {
    companion object {
        private val toStringDateTimeFormatter = DateTimeFormatPatternParser.Default.parse("dd.MM.yyyy HH:mm:ss")
    }

    override fun toString() = timestamp.toLocalDateTimeAtSystemTimeZone().let { date ->
        "${DateTimeComponentFormatter.Default.format(date, toStringDateTimeFormatter)} $callerIpAddress $path ${userAgent ?: "-"}"
    }
}