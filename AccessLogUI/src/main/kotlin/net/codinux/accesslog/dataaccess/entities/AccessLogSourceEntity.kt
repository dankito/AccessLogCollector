package net.codinux.accesslog.dataaccess.entities

import jakarta.persistence.Cacheable
import jakarta.persistence.Embedded
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Id
import jakarta.persistence.Table
import net.dankito.accesslog.model.AccessLogFormat
import org.hibernate.annotations.Cache
import org.hibernate.annotations.CacheConcurrencyStrategy
import java.time.Instant

@Entity
@Table(name = "AccessLogSource")
@Cacheable
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
class AccessLogSourceEntity(
    @Id
    val name: String,
    @Enumerated(EnumType.STRING)
    val type: AccessLogSourceType,

    /**
     * E.g. Loki URL, the path of the log file, ...
     */
    var sourceUrl: String,
    /**
     * E.g. the LogQL for Loki or the filter to apply on log file entries.
     */
    var filter: String? = null,

    @Enumerated(EnumType.STRING)
    var accessLogFormat: AccessLogFormat = AccessLogFormat.CombinedLogFormat,

    val isInCriLogFormat: Boolean = false,
    val containsKlogLogLines: Boolean = false,

    @Embedded
    var authentication: AccessLogSourceAuthentication? = null,

    var lokiTenantId: String? = null,

    val fromTime: Instant? = null,
    val toTime: Instant? = null,
) {
    var lastRetrievedEntryTimestamp: Instant? = null

    var lastRetrievedEntryId: String? = null


    override fun toString() = "$type $name"
}