package net.dankito.accesslog.model

import kotlin.time.Duration

data class UpstreamInfo(
    /**
     * The name of the upstream.
     * The format is `upstream-<namespace>-<service name>-<service port>`.
     *
     * Nginx Ingress: `$proxy_upstream_name`.
     */
    val upstreamName: String,

    /**
     * The name of the alternative upstream. Used when fallback upstream chosen.
     * The format is `upstream-<namespace>-<service name>-<service port>`.
     *
     * Nginx Ingress: `proxy_alternative_upstream_name`.
     */
    val alternativeUpstreamName: String? = null,

    /**
     * The IP address and port (or the path to the domain socket) of the upstream server.
     * If several servers were contacted during request processing, their addresses are separated by commas.
     *
     * Can be empty if the upstream responded via a cached result (e.g. proxy_cache), or if the connection
     * was made but no address was recorded (rare, mostly misconfig).
     *
     * Nginx Ingress: `$upstream_addr`
     */
    val upstreamAddress: String? = null,

    /**
     * The length of the response obtained from the upstream server.
     *
     * Nginx Ingress: `$upstream_response_length`
     */
    val upstreamResponseLength: Long? = null,

    /**
     * Time spent on receiving the response from the upstream server as seconds with millisecond resolution.
     *
     * Nginx Ingress: `$upstream_response_time`
     */
    val upstreamResponseDuration: Duration? = null,

    /**
     * Status code of the response obtained from the upstream server.
     *
     * Nginx Ingress: `$upstream_status`
     */
    val upstreamHttpStatusCode: Int? = null,
)
