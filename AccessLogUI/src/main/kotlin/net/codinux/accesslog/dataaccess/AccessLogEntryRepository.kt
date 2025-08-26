package net.codinux.accesslog.dataaccess

import io.quarkus.hibernate.orm.panache.kotlin.PanacheRepository
import io.quarkus.panache.common.Sort
import jakarta.inject.Singleton
import jakarta.transaction.Transactional
import net.codinux.accesslog.api.dto.AccessLogEntryFilter
import net.codinux.accesslog.dataaccess.entities.AccessLogEntryEntity
import net.codinux.accesslog.model.PropertyDistribution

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


    fun getCountryDistribution(): List<PropertyDistribution> =
        getPropertyDistribution("country")

    fun getCityDistribution(): List<PropertyDistribution> =
        getPropertyDistribution("city")

    fun getIpDistribution(): List<PropertyDistribution> =
        getPropertyDistribution("ip")

    fun getUserAgentDistribution(): List<PropertyDistribution> =
        getPropertyDistribution("userAgent")

    fun getPathDistribution(): List<PropertyDistribution> =
        getPropertyDistribution("path")

    // TODO: does not work, statusCode Long cannot be mapped to String PropertyDistribution.value
//    fun getStatusCodeDistribution(): List<PropertyDistribution> =
//        getPropertyDistribution("statusCode")

    @Transactional
    internal fun getPropertyDistribution(propertyName: String): List<PropertyDistribution> =
        find("#AccessLogEntry.${propertyName}Distribution")
            .project(PropertyDistribution::class.java)
            .list()

}