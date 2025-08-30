package net.dankito.accesslog.model

import net.dankito.datetime.Instant
import net.dankito.datetime.format.pattern.DateTimeComponentFormatter
import net.dankito.datetime.format.pattern.DateTimeFormatPatternParser

open class CommonLogFormat(
    /**
     * The IP address of the client (remote host) which made the request to the server.
     */
    val clientIpOrDomain: String,

    /**
     * The [RFC 1413 identity](https://en.wikipedia.org/wiki/Ident_Protocol) of the client  determined by identd on the clients machine.
     * This information is highly unreliable and should almost never be used except on tightly controlled internal networks.
     * Most web servers will not even attempt to determine this information.
     */
    val ident: String?,

    /**
     * The userid of the person requesting the document. Only set if HTTP basic auth is used.
     */
    val basicAuthUsername: String?,

    /**
     * The time that the request was received.
     */
    val timestamp: Instant,

    val httpMethod: String,
    val path: String,
    val httpVersion: String,

    /**
     * The HTTP status code returned to the client.
     */
    val responseStatusCode: Int,

    /**
     * The size of the object returned to the client, not including the response headers. If no content was returned to the client, this value will be "-".
     */
    val responseBodyBytes: Long?,

    val restOfLine: String? = null,
    val parsedLogLine: String,
) {
    companion object {
        private val toStringDateTimeFormat = DateTimeFormatPatternParser.Default.parse("dd.MM.yy HH:mm")
    }

    override fun toString() = timestamp.toLocalDateTimeAtSystemTimeZone().let { dateTime ->
        "$clientIpOrDomain ${DateTimeComponentFormatter.Default.format(dateTime, toStringDateTimeFormat)} $responseStatusCode $httpMethod $path"
    }
}