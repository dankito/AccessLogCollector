package net.codinux.accesslog.dataaccess

import io.quarkus.hibernate.orm.panache.kotlin.PanacheRepository
import io.quarkus.panache.common.Sort
import jakarta.inject.Singleton
import jakarta.transaction.Transactional
import net.codinux.accesslog.api.dto.AccessLogEntryFilter
import net.codinux.accesslog.api.dto.GetDistributionsfilter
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


    fun getCountryDistribution(filter: GetDistributionsfilter): List<PropertyDistribution> =
        getPropertyDistribution("location.country", filter)

    fun getCityDistribution(filter: GetDistributionsfilter): List<PropertyDistribution> =
        getPropertyDistribution("location.city", filter)

    fun getIpDistribution(filter: GetDistributionsfilter): List<PropertyDistribution> =
        getPropertyDistribution("callerIpAddress", filter)

    fun getUserAgentDistribution(filter: GetDistributionsfilter): List<PropertyDistribution> =
        getPropertyDistribution("userAgent", filter)

    fun getPathDistribution(filter: GetDistributionsfilter): List<PropertyDistribution> =
        getPropertyDistribution("path", filter)

    // TODO: does not work, statusCode Long cannot be mapped to String PropertyDistribution.value
//    fun getStatusCodeDistribution(): List<PropertyDistribution> =
//        getPropertyDistribution("statusCode")

    @Transactional
    internal fun getPropertyDistribution(propertyName: String, filter: GetDistributionsfilter = GetDistributionsfilter()): List<PropertyDistribution> {
        val parameters = mutableMapOf("top" to filter.top)

        val query = find("SELECT $propertyName AS value, COUNT(*) as count FROM AccessLogEntryEntity GROUP BY $propertyName ORDER BY count DESC LIMIT :top", parameters)

        return query.project(PropertyDistribution::class.java)
            .list()
    }


}