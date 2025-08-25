package net.codinux.accesslog.dataaccess

import io.quarkus.hibernate.orm.panache.kotlin.PanacheRepository
import jakarta.inject.Singleton
import jakarta.transaction.Transactional
import net.codinux.accesslog.dataaccess.entities.AccessLogEntryEntity

@Singleton
class AccessLogEntryRepository : PanacheRepository<AccessLogEntryEntity> {

    @Transactional
    fun saveAll(entries: List<AccessLogEntryEntity>) =
        persist(entries)

    @Transactional
    fun getAll(): List<AccessLogEntryEntity> =
        listAll()

}