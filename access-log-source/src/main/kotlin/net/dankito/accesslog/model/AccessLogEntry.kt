package net.dankito.accesslog.model

import net.dankito.datetime.Instant
import net.dankito.datetime.format.pattern.DateTimeComponentFormatter
import net.dankito.datetime.format.pattern.DateTimeFormatPatternParser
import kotlin.time.Duration

data class AccessLogEntry(
    /**
     * The time that the request was received.
     * Mostly parsed from Common Log Format Local timestamp, e.g. `29/Aug/2025:15:40:22 +0000`.
     *
     * Nginx: `$time_local` (`$time_iso8601`)
     * Apache: `%t`
     */
    val timestamp: Instant,

    /**
     * The IP address of the client (remote host) which made the request to the server.
     * Only in rare cases reverse DNS lookup is enabled the domain of the client.
     *
     * Nginx: `$remote_addr`
     * Apache: `%h`
     */
    val clientIpOrDomain: String,

    /**
     * The HTTP method like `GET`, `POST`, `DELETE`.
     *
     * Parsed from request line (e.g. "GET /index.html HTTP/1.1"):
     * Nginx: `$request`
     * Apache: `%r`
     */
    val httpMethod: String,
    /**
     * The path part of URL that has been requested like `/index.html`, `/api/v1/users`.
     *
     * Parsed from request line (e.g. "GET /index.html HTTP/1.1"):
     * Nginx: `$request`
     * Apache: `%r`
     */
    val requestedPath: String,
    /**
     * The HTTP version `1.1`, `2.0`.
     *
     * Parsed from request line (e.g. "GET /index.html HTTP/1.1"):
     * Nginx: `$request`
     * Apache: `%r`
     */
    val httpVersion: String,

    /**
     * Value of User-Agent HTTP request header. This is the identifying information that the client reports about itself.
     *
     * Nginx: `$http_user_agent`
     * Apache: `%{User-agent}i`
     */
    val userAgent: String? = null,
    /**
     * The "Referer" (sic) HTTP request header = The URL which linked the user to your site. (Optional)
     *
     * Nginx: `$http_referer`
     * Apache: `%{Referer}i`
     */
    val httpReferer: String?,

    /**
     * Username from Basic authentication. Only set if basic auth is used.
     *
     * Nginx: `$remote_user`
     * Apache: %u
     */
    val basicAuthUsername: String?,

    /**
     * The [RFC 1413 identity](https://en.wikipedia.org/wiki/Ident_Protocol) of the client  determined by identd on the clients machine.
     * This information is highly unreliable and should almost never be used except on tightly controlled internal networks.
     * Most web servers will not even attempt to determine this information.
     *
     * Nginx: Always missing, there's even no variable for it.
     * Apache: `%l`
     */
    val ident: String? = null,

    /**
     * The HTTP status code returned to the client, e.g. `200`, `404`.
     *
     * Nginx: `$status`
     * Apache: `%>s`
     */
    val responseStatusCode: Int,

    /**
     * Number of bytes sent to client, not counting the response header.
     *
     * Is null in cases like
     * - no body has been returned to client,
     * - the request is aborted before any response is sent,
     * - an error occurs before response body is generated (e.g. TLS handshake failure, request blocked, malformed header).
     *
     * Nginx: `$body_bytes_sent`
     * Apache: `%b`
     */
    val responseBodyBytes: Long? = null,

    /**
     * Number of bytes of the received request including request line, header, and request body.
     * Not available for all web servers (e.g. missing in Common Log Format and Combined Log Format).
     *
     * Nginx: `$request_length`
     * Apache: Not available
     */
    val requestLength: Long? = null,

    /**
     * Time elapsed since first byte read from the client to last byte sent.
     * Not available for all web servers (e.g. missing in Common Log Format and Combined Log Format).
     *
     * Nginx: `$request_time`
     * Apache: Not available
     */
    val requestDuration: Duration? = null,

    /**
     * The value of the X-Request-ID HTTP header. If the header is not set, a randomly generated ID.
     * Not available for all web servers.
     *
     * Nginx Ingress: `$req_id`
     */
    val requestId: String? = null,

    /**
     * Domain of the called URL, rarely available.
     *
     * Nginx: `$host` (`$hostname`)
     */
    val requestedDomain: String? = null,

    /**
     * When used as a proxy, information about the upstream. Currently only used for Nginx Ingress.
     */
    val upstream: UpstreamInfo? = null,

    val restOfLine: String? = null,
    val parsedLogLine: String,
) {
    companion object {
        private val toStringDateTimeFormatter = DateTimeFormatPatternParser.Default.parse("dd.MM.yyyy HH:mm:ss")
    }

    override fun toString() = timestamp.toLocalDateTimeAtSystemTimeZone().let { date ->
        "${DateTimeComponentFormatter.Default.format(date, toStringDateTimeFormatter)} $clientIpOrDomain $requestedPath ${userAgent ?: "-"}"
    }
}