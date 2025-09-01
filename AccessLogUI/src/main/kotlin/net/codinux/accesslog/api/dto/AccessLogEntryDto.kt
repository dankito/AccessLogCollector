package net.codinux.accesslog.api.dto

import net.codinux.accesslog.dataaccess.entities.AccessLogSourceType
import java.time.Instant

data class AccessLogEntryDto(
    val timestamp: Instant,

    val clientIpOrDomain: String,
    val userAgent: String? = null,

    val httpMethod: String,
    val requestedPath: String,
//    val httpVersion: String, // not of interest to UI right now

    val username: String? = null,
    val requestedDomain: String? = null,

//    val requestLength: Long? = null,
//    val requestDurationMicroseconds: Int? = null,
//    val requestId: String? = null,

    val upstream: UpstreamDto? = null,

    val responseStatusCode: Int,
    val responseBodyBytes: Long? = null,

    val location: LocationDto? = null,

    val source: String,
    val sourceType: AccessLogSourceType
)