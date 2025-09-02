package net.dankito.accesslog.source.parser

import net.codinux.log.logger
import net.dankito.datetime.Instant
import net.dankito.datetime.LocalDate
import net.dankito.datetime.LocalDateTime
import net.dankito.datetime.LocalTime
import net.dankito.datetime.Month
import java.net.URI
import java.net.URISyntaxException
import java.net.URLDecoder
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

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

        // there are curious request lines in log like
        // "\x16\x03\x01\x00\xEE\x01\x00\x00\xEA\x03\x03\xDD\xF9]\x95\xE8\xD2QR/I\xCFS\xF6\xE21<6Qz)\x1B}\xEF\xC4\xEF\xF3,y\xF5\xEA\xC97 y\x03\x1C\xA8\xC4\xBE}\xCC\x18 \xECd\xBCY\xD2"
        // -> filter these out
        if (isNotAHttpMethod(parts[0])) {
            // i had two options: dropping the line or setting HTTP method and version to empty string and showing the
            // whole line as 'path'. I decided for ladder so that user can see what kind of traffic in his/her network is
            return Triple("<INVALID>", requestLine, "<INVALID>")
        }

        return Triple(parts[0], decodeQueryParameter(parts[1]), parts[2].uppercase().substringAfter("HTTP/"))
    }

    private fun isNotAHttpMethod(method: String): Boolean =
        // longest known HTTP method to me is 'BASELINE-CONTROL' from RFC 3253 Versioning Extensions
        method.length > 16 || method.any { it.isUpperCase() == false }


    open fun decodeQueryParameter(requestedPath: String): String = try {
        val uri = URI(requestedPath)

        if (uri.query != null) {
            uri.path + "?" + URLDecoder.decode(uri.query, Charsets.UTF_8)
        } else {
            requestedPath
        }
    } catch (e: Throwable) {
        if (e !is URISyntaxException) {
            log.error(e) { "Could not decode query parameters: $requestedPath" }
        }
        requestedPath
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

    fun parseDuration(durationString: String?): Duration? = nullIfMissing(durationString)?.trim()?.let {
        if (it.contains('.')) { // seconds separated from microseconds by dot, like "5.113"
            val (seconds, milliseconds) = it.split('.', limit = 2).map { it.toInt() }
            (seconds * 1_000 + milliseconds).milliseconds
        } else { // no microseconds part, only seconds, like "0"
            it.toInt().seconds
        }
    }


    open fun nullIfMissing(group: MatchGroup?): String? =
        nullIfMissing(group?.value)

    open fun nullIfMissing(value: String?): String? =
        value?.takeUnless { it == "-" || it.isBlank() }

}