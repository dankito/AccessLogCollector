package net.dankito.accesslog.source.parser

import net.codinux.log.logger
import net.dankito.accesslog.model.CommonLogFormat
import net.dankito.datetime.Instant
import net.dankito.datetime.LocalDate
import net.dankito.datetime.LocalTime
import net.dankito.datetime.Month
import net.dankito.datetime.OffsetDateTime
import net.dankito.datetime.UtcOffset

/**
 * Parses log lines in [Common Log Format](https://en.wikipedia.org/wiki/Common_Log_Format):
 * ```
 * host ident authuser timestamp request-line status bytes
 * ```
 *
 * For web server specific documentation see e.g.
 * - Apache: [https://httpd.apache.org/docs/2.2/logs.html#common](https://httpd.apache.org/docs/2.2/logs.html#common).
 */
open class CommonLogFormatParser {

    companion object {
        val CommonLogFormatRegex = Regex(
            """^(?<remoteHost>(?:\d{1,3}\.){3}\d{1,3})\s(?<ident>\S+)\s(?<authuser>\S+)\s\[(?<timestamp>[^\]]+)\]\s+"(?<requestLine>[^"]*)"\s+(?<status>\d{3})\s+(?<bytesSent>\d+|-)(?:\s+(?<remainder>.*))?""",
            RegexOption.MULTILINE
        )

        val CommonLogFormatLocalTimestampRegex = Regex("""(\d\d)/([A-Za-z]{3})/(\d{4}):(\d\d):(\d\d):(\d\d) \+(\d\d)(\d\d)""")

        val Default = CommonLogFormatParser()
    }


    protected val log by logger()


    open fun parse(logLine: String): CommonLogFormat? {
        val match = CommonLogFormatRegex.find(logLine) ?: return null

        val groups = match.groups

        val timestamp = parseLocalTime(groups["timestamp"]!!) ?: return null
        val (httpMethod, path, httpVersion) = parseRequestLine(groups["requestLine"]!!) ?: return null

        return CommonLogFormat(
            remoteHost = groups["remoteHost"]!!.value,
            ident = nullIfMissing(groups["ident"]),
            authenticatedUserName = nullIfMissing(groups["authuser"]),
            timestamp = timestamp,
            httpMethod = httpMethod,
            path = path,
            httpVersion = httpVersion,
            httpStatusCode = groups["status"]!!.value.toInt(),
            bytesSentToClient = nullIfMissing(groups["bytesSent"])?.toLong(),
            restOfLine = groups["remainder"]?.value,
        )
    }


    protected open fun parseRequestLine(group: MatchGroup): Triple<String, String, String>? =
        parseRequestLine(group.value)

    /**
     * Parse the request line part of Common Log Format like "GET /index.html HTTP/1.1" = "<HTTP method> <path> <HTTP version>".
     *
     * This implementation assumes that whitespaces in path are encoded. It splits the request line at ' ' and returns
     * `null` if this doesn't produce exactly three parts.
     */
    protected open fun parseRequestLine(requestLine: String): Triple<String, String, String>? {
        val parts = requestLine.split(' ')
        if (parts.size != 3) {
            return null
        }

        return Triple(parts[0], parts[1], parts[2].uppercase().substringAfter("HTTP/"))
    }


    protected open fun parseLocalTime(group: MatchGroup): Instant? =
        parseLocalTime(group.value)

    protected open fun parseLocalTime(localTime: String): Instant? {
        val match = CommonLogFormatLocalTimestampRegex.find(localTime) ?: return null
        val groups = match.groupValues

        val month = mapMonth(groups[2]) ?: return null
        val date = LocalDate(groups[3].toInt(), month, groups[1].toInt())
        val time = LocalTime(groups[4].toInt(), groups[5].toInt(), groups[6].toInt())

        val utcOffsetHours = groups[7].toInt()
        val utcOffsetMinutes = groups[8].toInt()
        val dateTime = OffsetDateTime(date, time, UtcOffset(utcOffsetHours, utcOffsetMinutes))

        return dateTime.dateTime.toInstantAtUtc()
    }

    protected open fun mapMonth(monthString: String): Month? = when (monthString) {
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


    protected fun nullIfMissing(group: MatchGroup?): String? =
        nullIfMissing(group?.value)

    protected fun nullIfMissing(value: String?): String? =
        value?.takeUnless { it == "-" }

}