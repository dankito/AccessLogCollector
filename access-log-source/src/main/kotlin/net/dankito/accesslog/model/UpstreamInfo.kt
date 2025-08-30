package net.dankito.accesslog.model

import kotlin.time.Duration

data class UpstreamInfo(
    val requestLength: Long? = null,

    val requestDuration: Duration?,

    val upstreamName: String,

    val alternativeUpstreamName: String? = null,

    val upstreamAddress: String,

    val upstreamResponseLength: Long? = null,

    val upstreamRequestDuration: Duration,

    val upstreamHttpStatusCode: Int,
)
