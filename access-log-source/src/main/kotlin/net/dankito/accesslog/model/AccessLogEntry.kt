package net.dankito.accesslog.model

import net.dankito.datetime.Instant

data class AccessLogEntry(
    val timestamp: Instant,

    val callerIpAddress: String,
    val userAgent: String,
    val path: String,
    val responseStatus: Int,

    val username: String? = null,
    val upstream: String? = null,
    val bytesSent: Long? = null,
)