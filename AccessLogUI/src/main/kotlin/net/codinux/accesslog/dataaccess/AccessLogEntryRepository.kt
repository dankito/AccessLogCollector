package net.codinux.accesslog.dataaccess

import io.quarkus.hibernate.orm.panache.kotlin.PanacheQuery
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

    companion object {
        private val AccessLogsDefaultSorting = Sort.descending("timestamp")
    }


    @Transactional
    fun saveAll(entries: List<AccessLogEntryEntity>) =
        persist(entries)

    @Transactional
    fun find(filter: AccessLogEntryFilter): List<AccessLogEntryEntity> =
        createQuery(filter)
            .page(filter.page, filter.pageSize)
            .list()

    private fun createQuery(filter: AccessLogEntryFilter): PanacheQuery<AccessLogEntryEntity> =
        if (filter.isAnyFilterSet) {
            val (query, parameters) = createQueryStringAndParams(filter)

            find(query, AccessLogsDefaultSorting, parameters)
        } else {
            findAll(AccessLogsDefaultSorting)
        }

    private fun createQueryStringAndParams(filter: AccessLogEntryFilter): Pair<String, Map<String, Any>> {
        var query = ""
        val parameters = mutableMapOf<String, Any>()

        if (filter.fromTime != null) {
            query += " timestamp >= :fromTime"
            parameters["fromTime"] = filter.fromTime!!
        }

        if (filter.ipsToMatch.isNotEmpty()) {
            if (parameters.isNotEmpty()) query += " AND"
            query += " clientIpOrDomain IN :ipsToMatch"
            parameters["ipsToMatch"] = filter.ipsToMatch
        }

        if (filter.countriesToMatch.isNotEmpty()) {
            if (parameters.isNotEmpty()) query += " AND"
            query += " (LOWER(location.country) IN :countriesToMatch OR LOWER(location.countryIsoCode) IN :countriesToMatch)"
            parameters["countriesToMatch"] = caseInsensitive(filter.countriesToMatch)
        }

        if (filter.citiesToMatch.isNotEmpty()) {
            if (parameters.isNotEmpty()) query += " AND"
            query += " LOWER(location.city) IN :citiesToMatch"
            parameters["citiesToMatch"] = caseInsensitive(filter.citiesToMatch)
        }

        if (filter.pathsToMatch.isNotEmpty()) {
            if (parameters.isNotEmpty()) query += " AND"
            query += " requestedPath LIKE :pathsToMatch"
            parameters["pathsToMatch"] = filter.pathsToMatch.first().let { "%$it%" } // TODO: currently we only support one path filter
        }

        if (filter.namespacesToMatch.isNotEmpty()) {
            if (parameters.isNotEmpty()) query += " AND"
            query += " LOWER(upstream.upstreamIngressNamespace) IN :namespacesToMatch"
            parameters["namespacesToMatch"] = caseInsensitive(filter.namespacesToMatch)
        }

        if (filter.servicesNamesToMatch.isNotEmpty()) {
            if (parameters.isNotEmpty()) query += " AND"
            query += " LOWER(upstream.upstreamServiceName) IN :servicesNamesToMatch"
            parameters["servicesNamesToMatch"] = caseInsensitive(filter.servicesNamesToMatch)
        }

        if (filter.requestedDomainsToMatch.isNotEmpty()) {
            if (parameters.isNotEmpty()) query += " AND"
            query += " LOWER(requestedDomain) IN :requestedDomainsToMatch"
            parameters["requestedDomainsToMatch"] = caseInsensitive(filter.requestedDomainsToMatch)
        }

        if (filter.autonomousSystemToMatch.isNotEmpty()) {
            if (parameters.isNotEmpty()) query += " AND"
            query += " (LOWER(location.autonomousSystem.name) LIKE :autonomousSystemToMatch OR LOWER(location.autonomousSystem.organization) LIKE :autonomousSystemToMatch)"
            parameters["autonomousSystemToMatch"] = caseInsensitive(filter.autonomousSystemToMatch).first().let { "%$it%" } // TODO: currently we only support one autonomous system filter
        }


        if (filter.excludedIps.isNotEmpty()) {
            if (parameters.isNotEmpty()) query += " AND"
            query += " clientIpOrDomain NOT IN :excludedIps"
            parameters["excludedIps"] = filter.excludedIps
        }

        if (filter.excludedCountries.isNotEmpty()) {
            if (parameters.isNotEmpty()) query += " AND"
            query += " (LOWER(location.country) NOT IN :excludedCountries AND LOWER(location.countryIsoCode) NOT IN :excludedCountries)"
            parameters["excludedCountries"] = caseInsensitive(filter.excludedCountries)
        }

        if (filter.excludedCities.isNotEmpty()) {
            if (parameters.isNotEmpty()) query += " AND"
            query += " LOWER(location.city) NOT IN :excludedCities"
            parameters["excludedCities"] = caseInsensitive(filter.excludedCities)
        }

        if (filter.excludedPaths.isNotEmpty()) {
            if (parameters.isNotEmpty()) query += " AND"
            query += " requestedPath NOT LIKE :excludedPaths"
            parameters["excludedPaths"] = filter.excludedPaths.first().let { "%$it%" } // TODO: currently we only support one path filter
        }

        if (filter.excludedNamespaces.isNotEmpty()) {
            if (parameters.isNotEmpty()) query += " AND"
            query += " LOWER(upstream.upstreamIngressNamespace) NOT IN :excludedNamespaces"
            parameters["excludedNamespaces"] = caseInsensitive(filter.excludedNamespaces)
        }

        if (filter.excludedServicesNames.isNotEmpty()) {
            if (parameters.isNotEmpty()) query += " AND"
            query += " LOWER(upstream.upstreamServiceName) NOT IN :excludeServicesNames"
            parameters["excludeServicesNames"] = caseInsensitive(filter.excludedServicesNames)
        }

        if (filter.excludedRequestedDomains.isNotEmpty()) {
            if (parameters.isNotEmpty()) query += " AND"
            query += " LOWER(requestedDomain) NOT IN :excludeRequestedDomains"
            parameters["excludeRequestedDomains"] = caseInsensitive(filter.excludedRequestedDomains)
        }

        if (filter.excludedAutonomousSystem.isNotEmpty()) {
            if (parameters.isNotEmpty()) query += " AND"
            query += " (LOWER(location.autonomousSystem.name) NOT LIKE :excludedAutonomousSystem AND LOWER(location.autonomousSystem.organization) NOT LIKE :excludedAutonomousSystem)"
            parameters["excludedAutonomousSystem"] = caseInsensitive(filter.excludedAutonomousSystem).first().let { "%$it%" } // TODO: currently we only support one autonomous system filter
        }


        if (filter.userAgentFilter != null) {
            if (parameters.isNotEmpty()) query += " AND"
            query += " LOWER(userAgent) LIKE :userAgent"
            parameters["userAgent"] = "%${filter.userAgentFilter!!.lowercase()}%"
        }

        if (filter.excludeUserAgentFilter != null) {
            if (parameters.isNotEmpty()) query += " AND"
            query += " LOWER(userAgent) NOT LIKE :excludeUserAgent"
            parameters["excludeUserAgent"] = "%${filter.excludeUserAgentFilter!!.lowercase()}%"
        }


        return query to parameters
    }

    private val AccessLogEntryFilter.isAnyFilterSet: Boolean
        get() = this.fromTime != null
                || this.ipsToMatch.isNotEmpty() || this.countriesToMatch.isNotEmpty() || this.citiesToMatch.isNotEmpty() || this.pathsToMatch.isNotEmpty()
                || this.namespacesToMatch.isNotEmpty() || this.servicesNamesToMatch.isNotEmpty()
                || this.requestedDomainsToMatch.isNotEmpty() || this.autonomousSystemToMatch.isNotEmpty()
                || this.excludedIps.isNotEmpty() || this.excludedCountries.isNotEmpty() || this.excludedCities.isNotEmpty() || this.excludedPaths.isNotEmpty()
                || this.excludedNamespaces.isNotEmpty() || this.excludedServicesNames.isNotEmpty()
                || this.excludedRequestedDomains.isNotEmpty() || this.excludedAutonomousSystem.isNotEmpty()
                || this.userAgentFilter != null || this.excludeUserAgentFilter != null


    fun getCountryDistribution(filter: GetDistributionsFilter): List<PropertyDistribution> =
        getPropertyDistribution("location.country", filter)

    fun getCityDistribution(filter: GetDistributionsFilter): List<PropertyDistribution> =
        getPropertyDistribution("location.city", filter)

    fun getIpDistribution(filter: GetDistributionsFilter): List<PropertyDistribution> =
        getPropertyDistribution("clientIpOrDomain", filter)

    fun getUserAgentDistribution(filter: GetDistributionsFilter): List<PropertyDistribution> =
        getPropertyDistribution("userAgent", filter)

    fun getPathDistribution(filter: GetDistributionsFilter): List<PropertyDistribution> =
        getPropertyDistribution("requestedPath", filter)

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
            query += " clientIpOrDomain NOT IN :excludedIPs"
            parameters["excludedIPs"] = filter.excludedIPs
        }

        if (filter.excludedCountries.isNotEmpty()) {
            if (parameters.isNotEmpty()) query += " AND"
            query += " (LOWER(location.country) NOT IN :excludedCountries AND LOWER(location.countryIsoCode) NOT IN :excludedCountries)"
            parameters["excludedCountries"] = caseInsensitive(filter.excludedCountries)
        }

        if (filter.excludedCities.isNotEmpty()) {
            if (parameters.isNotEmpty()) query += " AND"
            query += " LOWER(location.city) NOT IN :excludedCities"
            parameters["excludedCities"] = caseInsensitive(filter.excludedCities)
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


    private fun caseInsensitive(values: List<String>) = values.map { it.lowercase() }


}