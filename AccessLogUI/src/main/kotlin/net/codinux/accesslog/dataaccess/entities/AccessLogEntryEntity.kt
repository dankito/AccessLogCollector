package net.codinux.accesslog.dataaccess.entities

import com.fasterxml.jackson.annotation.JsonIgnore
import jakarta.persistence.Column
import jakarta.persistence.Embedded
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.Id
import jakarta.persistence.Index
import jakarta.persistence.ManyToOne
import jakarta.persistence.NamedQueries
import jakarta.persistence.NamedQuery
import jakarta.persistence.Table
import java.time.Instant

@Entity
@Table(name = "AccessLogEntry", indexes = [
    Index(columnList = "timestamp", name = "timestamp_index"),
    Index(columnList = "callerIpAddress", name = "callerIpAddress_index"),
    Index(columnList = "userAgent", name = "userAgent_index"),
    Index(columnList = "path", name = "path_index"),
    Index(columnList = "statusCode", name = "statusCode_index"),

    Index(name = "location_country_index", columnList = "country"),
    Index(name = "location_country_iso_code_index", columnList = "countryIsoCode"),
    Index(name = "location_city_index", columnList = "city"),
])
@NamedQueries(
    NamedQuery(name = "AccessLogEntry.countryDistribution", query =
        "SELECT location.country AS value, COUNT(*) as count FROM AccessLogEntryEntity GROUP BY location.country ORDER BY count DESC"),
    NamedQuery(name = "AccessLogEntry.cityDistribution", query =
        "SELECT location.city AS value, COUNT(*) as count FROM AccessLogEntryEntity GROUP BY location.city ORDER BY count DESC"),
    NamedQuery(name = "AccessLogEntry.ipDistribution", query =
        "SELECT callerIpAddress AS value, COUNT(*) as count FROM AccessLogEntryEntity GROUP BY callerIpAddress ORDER BY count DESC"),
    NamedQuery(name = "AccessLogEntry.userAgentDistribution", query =
        "SELECT userAgent AS value, COUNT(*) as count FROM AccessLogEntryEntity GROUP BY userAgent ORDER BY count DESC"),
    NamedQuery(name = "AccessLogEntry.pathDistribution", query =
        "SELECT path AS value, COUNT(*) as count FROM AccessLogEntryEntity GROUP BY path ORDER BY count DESC"),
    NamedQuery(name = "AccessLogEntry.statusCodeDistribution", query =
        "SELECT statusCode AS value, COUNT(*) as count FROM AccessLogEntryEntity GROUP BY statusCode ORDER BY count DESC"),
)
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