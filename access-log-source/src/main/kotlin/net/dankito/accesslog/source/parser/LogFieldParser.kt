package net.dankito.accesslog.source.parser

import net.codinux.log.logger
import net.dankito.datetime.Instant
import net.dankito.datetime.LocalDate
import net.dankito.datetime.LocalDateTime
import net.dankito.datetime.LocalTime
import net.dankito.datetime.Month
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

open class LogFieldParser {

    companion object {
        val CommonLogFormatLocalTimestampRegex = Regex("""(\d\d)/([A-Za-z]{3})/(\d{4}):(\d\d):(\d\d):(\d\d) ([+-])(\d\d)(\d\d)""")

        val Default = LogFieldParser()
    }


    private val log by logger()


    open fun parseRequestLine(group: MatchGroup): Triple<String, String, String>? =
        parseRequestLine(group.value)

    /**
     * Parse the request line part of Common Log Format like "GET /index.html HTTP/1.1" = "<HTTP method> <path> <HTTP version>".
     *
     * This implementation assumes that whitespaces in path are encoded. It splits the request line at ' ' and returns
     * `null` if this doesn't produce exactly three parts.
     */
    open fun parseRequestLine(requestLine: String): Triple<String, String, String>? {
        val parts = requestLine.split(' ')
        if (parts.size != 3) {
            return null
        }

        return Triple(parts[0], parts[1], parts[2].uppercase().substringAfter("HTTP/"))
    }


    open fun parseCommonLogFormatLocalTime(group: MatchGroup): Instant? =
        parseCommonLogFormatLocalTime(group.value)

    open fun parseCommonLogFormatLocalTime(localTime: String): Instant? {
        val match = CommonLogFormatLocalTimestampRegex.find(localTime) ?: return null
        val groups = match.groupValues

        val month = mapMonth(groups[2]) ?: return null
        val date = LocalDate(groups[3].toInt(), month, groups[1].toInt())
        val time = LocalTime(groups[4].toInt(), groups[5].toInt(), groups[6].toInt())

        val utcOffsetSign = if (groups[7] == "-") -1 else 1
        val utcOffsetHours = groups[8].toInt() * utcOffsetSign
        val utcOffsetMinutes = groups[9].toInt()

        return LocalDateTime(date, time).toInstantAtUtc()
            .minusHours(utcOffsetHours.toLong()).minusMinutes(utcOffsetMinutes.toLong() * utcOffsetSign)
    }

    open fun mapMonth(monthString: String): Month? = when (monthString) {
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

    fun parseDuration(group: MatchGroup?): Duration? =
        parseDuration(group?.value)

    fun parseDuration(durationString: String?): Duration? = nullIfMissing(durationString)?.let {
        val (seconds, milliseconds) = it.split('.', limit = 2).map { it.toInt() }
        (seconds * 1_000 + milliseconds).milliseconds
    }


    open fun nullIfMissing(group: MatchGroup?): String? =
        nullIfMissing(group?.value)

    open fun nullIfMissing(value: String?): String? =
        value?.takeUnless { it == "-" }

}