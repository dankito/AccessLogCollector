package net.codinux.accesslog.dataaccess.entities

import com.fasterxml.jackson.annotation.JsonIgnore
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.Id
import jakarta.persistence.Index
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import java.time.Instant

@Entity
@Table(name = "AccessLogEntry", indexes = [
    Index(columnList = "timestamp", name = "timestamp_index"),
    Index(columnList = "callerIpAddress", name = "callerIpAddress_index"),
    Index(columnList = "userAgent", name = "userAgent_index"),
    Index(columnList = "path", name = "path_index"),
    Index(columnList = "statusCode", name = "statusCode_index"),
])
class AccessLogEntryEntity(
    val timestamp: Instant,

    val callerIpAddress: String,
    @Column(length = 512)
    val userAgent: String? = null,
    @Column(length = 4_096) // there is no universal max URL path length; 4,096 = Nginx default path limit
    val path: String,
    val statusCode: Int,

    val username: String? = null,
    val upstream: String? = null,
    val bytesSent: Long? = null,

    val country: String? = null,
    val countryIsoCode: String? = null,
    val city: String? = null,

    val latitude: Double? = null,
    val longitude: Double? = null,

    @ManyToOne(fetch = FetchType.EAGER)
    val source: AccessLogSourceEntity,
) {

    constructor() : this(Instant.MIN, "", null, "", Int.MIN_VALUE, source = AccessLogSourceEntity())


    @Id
    @GeneratedValue
    @JsonIgnore
    var id: Long? = null

}