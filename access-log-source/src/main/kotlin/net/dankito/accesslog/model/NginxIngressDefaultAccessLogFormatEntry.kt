package net.dankito.accesslog.model

import net.dankito.datetime.Instant
import kotlin.time.Duration

data class NginxIngressDefaultAccessLogFormatEntry(
    /**
     * $remote_addr
     * Client’s IP address.
     */
    val clientIpOrDomain: String,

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
    val path: String,
    /**
     * The HTTP version `1.1`, `2.0`.
     *
     * Parsed from request line (e.g. "GET /index.html HTTP/1.1"):
     * Nginx: `$request`
     * Apache: `%r`
     */
    val httpVersion: String,

    /**
     * $status
     * HTTP response status code.
     * E.g. `200`.
     */
    val responseStatusCode: Int,

    /**
     * $body_bytes_sent
     * Number of bytes sent to client, not counting the response header.
     *
     * Is null in cases like
     * - no body has been returned to client,
     * - the request is aborted before any response is sent,
     * - an error occurs before response body is generated (e.g. TLS handshake failure, request blocked, malformed header).
     */
    val responseBodyBytes: Long? = null,

    val httpReferer: String? = null,

    val userAgent: String? = null,

    /**
     * Number of bytes of the received request including request line, header, and request body.
     *
     * Nginx: `$request_length`
     */
    val requestBytes: Long,

    /**
     * Time elapsed since first byte read from the client to last byte sent.
     *
     * Nginx: `$request_time`
     */
    val requestDuration: Duration,

    /**
     * The value of the X-Request-ID HTTP header. If the header is not set, a randomly generated ID.
     *
     * Nginx Ingress: `$req_id`
     */
    val requestId: String,

    /**
     * Domain of the called URL, rarely available.
     *
     * Nginx: `$host` (`hostname`)
     */
    val hostName: String? = null,

    /**
     * Information about the upstream.
     */
    val upstream: UpstreamInfo? = null,

    val restOfLine: String? = null,
    val parsedLogLine: String,
)
