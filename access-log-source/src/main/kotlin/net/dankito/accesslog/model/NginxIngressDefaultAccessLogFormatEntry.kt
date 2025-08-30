package net.dankito.accesslog.model

import net.dankito.datetime.Instant
import kotlin.time.Duration

data class NginxIngressDefaultAccessLogFormatEntry(
    /**
     * $remote_addr
     * Client’s IP address.
     */
    val remoteHost: String,

    /**
     * $remote_user
     * Username from Basic authentication (if any).
     * E.g. `alice` or `-` if not authenticated.
     */
    val basicAuthUsername: String? = null,

    /**
     * $time_local
     * Local timestamp in Common Log Format.
     * E.g. `29/Aug/2025:15:40:22 +0000`.
     */
    val timestamp: Instant,

    val httpMethod: String,
    val path: String,
    val httpVersion: String,

    /**
     * $status
     * HTTP response status code.
     * E.g. `200`.
     */
    val httpStatusCode: Int,

    /**
     * $body_bytes_sent
     * Number of bytes sent to client (excluding headers).
     */
    val bytesSentToClient: Long? = null,

    val httpReferer: String? = null,

    val userAgent: String? = null,

    val requestLength: Long? = null,

    val requestDuration: Duration?,

    val upstreamName: String,

    val alternativeUpstreamName: String? = null,

    val upstreamAddress: String,

    val upstreamResponseLength: Long? = null,

    val upstreamRequestDuration: Duration,

    val upstreamHttpStatusCode: Int,

    val requestId: String,

    val restOfLine: String? = null,
    val parsedLogLine: String,
)
