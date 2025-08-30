package net.dankito.accesslog.model

import kotlin.time.Duration

data class UpstreamInfo(
    val requestLength: Long? = null,

    val requestDuration: Duration?,

    val upstreamName: String,

    val alternativeUpstreamName: String? = null,

    /**
     * Normally contains the IP:port of the backend.
     * Can be empty if the upstream responded via a cached result (e.g. proxy_cache), or if the connection
     * was made but no address was recorded (rare, mostly misconfig).
     */
    val upstreamAddress: String? = null,

    val upstreamResponseLength: Long? = null,

    val upstreamRequestDuration: Duration? = null,

    val upstreamHttpStatusCode: Int? = null,
)
