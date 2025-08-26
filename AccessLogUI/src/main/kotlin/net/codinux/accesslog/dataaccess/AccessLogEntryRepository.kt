package net.codinux.accesslog.dataaccess

import io.quarkus.hibernate.orm.panache.kotlin.PanacheRepository
import io.quarkus.panache.common.Sort
import jakarta.inject.Singleton
import jakarta.transaction.Transactional
import net.codinux.accesslog.api.dto.AccessLogEntryFilter
import net.codinux.accesslog.dataaccess.entities.AccessLogEntryEntity

@Singleton
class AccessLogEntryRepository : PanacheRepository<AccessLogEntryEntity> {

    @Transactional
    fun saveAll(entries: List<AccessLogEntryEntity>) =
        persist(entries)

    @Transactional
    fun find(filter: AccessLogEntryFilter): List<AccessLogEntryEntity> =
        findAll(Sort.descending("timestamp"))
            .page(filter.page, filter.pageSize)
            .list()

}