package net.dankito.accesslog.source.parser

import net.codinux.log.logger
import net.dankito.accesslog.model.AccessLogEntry
import net.dankito.datetime.Instant
import net.dankito.datetime.LocalDate
import net.dankito.datetime.LocalTime
import net.dankito.datetime.Month
import net.dankito.datetime.OffsetDateTime
import net.dankito.datetime.UtcOffset

open class AccessLogParser {

    companion object {
        private val logRegex = Regex(
            """^([\d.]+) - (\S+) \[([^\]]+)] "(.*?) (.*?) (.*?)" (\d{3}) (\d+) "(.*?)" "(.*?)""""
        )

        private val localTimeRegex = Regex("""(\d\d)/([A-Za-z]{3})/(\d{4}):(\d\d):(\d\d):(\d\d) \+(\d\d)(\d\d)""")

        val Default = AccessLogParser()
    }


    protected val log by logger()


    open fun parse(logLine: String): AccessLogEntry? {
        // TODO: for now we assume a fixed access log format, the Nginx default log_format - we will fix this in the future
        val match = logRegex.find(logLine) ?: return null
        val groups = match.groupValues

        val timestamp = parseLocalTime(groups[3]) ?: return null

        return AccessLogEntry(
            timestamp = timestamp,

            callerIpAddress = groups[1],
            userAgent = groups[10].takeUnless { it == "-" },
            path = groups[5],
            statusCode = groups[7].toInt(),

            username = groups[2].takeUnless { it == "-" },
            upstream = null, // TODO
            bytesSent = groups[8].toLong(),
        )
    }


    protected open fun parseLocalTime(localTime: String): Instant? {
        val match = localTimeRegex.find(localTime) ?: return null
        val groups = match.groupValues

        val month = mapMonth(groups[2]) ?: return null
        val date = LocalDate(groups[3].toInt(), month, groups[1].toInt())
        val time = LocalTime(groups[4].toInt(), groups[5].toInt(), groups[6].toInt())

        val utcOffsetHours = groups[7].toInt()
        val utcOffsetMinutes = groups[8].toInt()
        val dateTime = OffsetDateTime(date, time, UtcOffset(utcOffsetHours, utcOffsetMinutes))

        return dateTime.dateTime.toInstantAtUtc()
    }

    private fun mapMonth(monthString: String): Month? = when (monthString) {
        "Jan" -> Month.January
        "Feb" -> Month.February
        "Mar" -> Month.March
        "Apr" -> Month.April
        "May" -> Month.May
        "Jun" -> Month.June
        "Jul" -> Month.July
        "Aug" -> Month.August
        "Sep" -> Month.September
        "Oct" -> Month.October
        "Nov" -> Month.November
        "Dec" -> Month.December
        else -> {
            log.error { "Invalid value '$monthString' encountered for month" }
            null
        }
    }

}