package net.codinux.accesslog.api.dto

import net.codinux.accesslog.dataaccess.entities.AccessLogSourceType
import java.time.Instant

data class AccessLogEntryDto(
    val timestamp: Instant,

    val callerIpAddress: String,
    val userAgent: String? = null,
    val path: String,
    val statusCode: Int,

    val username: String? = null,
    val upstream: String? = null,
    val bytesSent: Long? = null,

    val location: LocationDto? = null,

    val source: String,
    val sourceType: AccessLogSourceType
)