package net.codinux.accesslog.dataaccess.entities

import com.fasterxml.jackson.annotation.JsonIgnore
import jakarta.persistence.*
import java.time.Instant

@Entity
@Table(name = "AccessLogEntry", indexes = [
    Index(columnList = "timestamp", name = "timestamp_index"),
    Index(columnList = "clientIpOrDomain", name = "clientIpOrDomain_index"),
    Index(columnList = "userAgent", name = "userAgent_index"),

    Index(columnList = "requestedPath", name = "requestedPath_index"),
    Index(columnList = "requestedDomain", name = "requestedDomain_index"),
    Index(columnList = "responseStatusCode", name = "responseStatusCode_index"),

    Index(name = "location_city_index", columnList = "city"),
    Index(name = "location_country_index", columnList = "country"),
    Index(name = "location_country_iso_code_index", columnList = "countryIsoCode"),
    Index(name = "location_continent_index", columnList = "continent"),

    Index(name = "upstream_ingress_namespace_index", columnList = "upstreamIngressNamespace"),
    Index(name = "upstream_service_name_index", columnList = "upstreamServiceName"),
])
class AccessLogEntryEntity(
    val timestamp: Instant,

    val clientIpOrDomain: String,
    @Column(length = 512)
    val userAgent: String? = null,

    @Column(length = 16) // longest known HTTP method to me is 'BASELINE-CONTROL' from RFC 3253 Versioning Extensions
    val httpMethod: String,
    // TODO: differentiate between fullPath and path'Template' = path without query parameters, so that index does not grow too large?
    @Column(length = 4_096) // there is no universal max URL path length; 4,096 = Nginx default path limit
    val requestedPath: String,
    @Column(length = 10)
    val httpVersion: String,

    @Column(length = 4_096)
    val httpReferer: String? = null,

    val username: String? = null,
    val requestedDomain: String? = null,

    val requestLength: Long? = null,
    val requestDurationMicroseconds: Int? = null,
    val requestId: String? = null,

    @Embedded
    val upstream: UpstreamEntity? = null,

    val responseStatusCode: Int,
    val responseBodyBytes: Long? = null,

    @Embedded
    val location: Location? = null,

    @ManyToOne(fetch = FetchType.EAGER)
    val source: AccessLogSourceEntity,
) {

    @Id
    @GeneratedValue
    @JsonIgnore
    var id: Long? = null

}