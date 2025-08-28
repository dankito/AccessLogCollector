package net.codinux.accesslog.dataaccess

import io.quarkus.hibernate.orm.panache.kotlin.PanacheRepository
import io.quarkus.panache.common.Sort
import jakarta.inject.Singleton
import jakarta.transaction.Transactional
import net.codinux.accesslog.api.dto.AccessLogEntryFilter
import net.codinux.accesslog.api.dto.GetDistributionsFilter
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


    fun getCountryDistribution(filter: GetDistributionsFilter): List<PropertyDistribution> =
        getPropertyDistribution("location.country", filter)

    fun getCityDistribution(filter: GetDistributionsFilter): List<PropertyDistribution> =
        getPropertyDistribution("location.city", filter)

    fun getIpDistribution(filter: GetDistributionsFilter): List<PropertyDistribution> =
        getPropertyDistribution("callerIpAddress", filter)

    fun getUserAgentDistribution(filter: GetDistributionsFilter): List<PropertyDistribution> =
        getPropertyDistribution("userAgent", filter)

    fun getPathDistribution(filter: GetDistributionsFilter): List<PropertyDistribution> =
        getPropertyDistribution("path", filter)

    // TODO: does not work, statusCode Long cannot be mapped to String PropertyDistribution.value
//    fun getStatusCodeDistribution(): List<PropertyDistribution> =
//        getPropertyDistribution("statusCode")

    @Transactional
    internal fun getPropertyDistribution(propertyName: String, filter: GetDistributionsFilter): List<PropertyDistribution> {
        var query = "SELECT $propertyName AS value, COUNT(*) as count FROM AccessLogEntryEntity"
        val parameters = mutableMapOf<String, Any>()

        if (filter.isAnyFilterSet) {
            query += " WHERE"
        }

        if (filter.excludedIPs.isNotEmpty()) {
            query += " callerIpAddress NOT IN :excludedIPs"
            parameters["excludedIPs"] = filter.excludedIPs
        }

        if (filter.excludedCountries.isNotEmpty()) {
            if (parameters.isNotEmpty()) query += " AND"
            query += " (location.country NOT IN :excludedCountries AND location.countryIsoCode NOT IN :excludedCountries)"
            parameters["excludedCountries"] = filter.excludedCountries
        }

        if (filter.excludedCities.isNotEmpty()) {
            if (parameters.isNotEmpty()) query += " AND"
            query += " location.city NOT IN :excludedCities"
            parameters["excludedCities"] = filter.excludedCities
        }

        if (filter.userAgentFilter != null) {
            if (parameters.isNotEmpty()) query += " AND"
            query += " LOWER(userAgent) LIKE :userAgent"
            parameters["userAgent"] = "%${filter.userAgentFilter!!.lowercase()}%"
        }

        query += " GROUP BY $propertyName ORDER BY count DESC LIMIT :top"
        parameters["top"] = filter.top

        return find(query, parameters)
            .project(PropertyDistribution::class.java)
            .list()
    }

    private val GetDistributionsFilter.isAnyFilterSet: Boolean
        get() = this.excludedIPs.isNotEmpty() || this.excludedCountries.isNotEmpty() || this.excludedCities.isNotEmpty()
                || this.userAgentFilter != null


}