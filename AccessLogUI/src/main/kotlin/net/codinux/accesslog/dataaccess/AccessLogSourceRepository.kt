package net.codinux.accesslog.dataaccess

import io.quarkus.hibernate.orm.panache.kotlin.PanacheRepositoryBase
import io.quarkus.panache.common.Parameters
import jakarta.inject.Singleton
import jakarta.transaction.Transactional
import net.codinux.accesslog.dataaccess.entities.AccessLogSourceEntity
import net.dankito.datetime.Instant
import net.dankito.datetime.toJavaInstant

@Singleton
class AccessLogSourceRepository : PanacheRepositoryBase<AccessLogSourceEntity, String> {

    @Transactional
    fun updateLastRetrievedEntryTimestamp(source: AccessLogSourceEntity, lastRetrievedEntryTimestamp: Instant) {
        update("SET lastRetrievedEntryTimestamp = :timestamp WHERE name = :name",
            Parameters.with("timestamp", lastRetrievedEntryTimestamp.toJavaInstant()).and("name", source.name))
    }

    @Transactional
    fun updateLastRetrievedEntryId(source: AccessLogSourceEntity, lastRetrievedEntryId: String) {
        update("SET lastRetrievedEntryId = :id WHERE name = :name",
            Parameters.with("id", lastRetrievedEntryId).and("name", source.name))
    }

}