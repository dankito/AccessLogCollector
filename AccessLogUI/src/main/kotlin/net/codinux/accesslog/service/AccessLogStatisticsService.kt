package net.codinux.accesslog.service

import jakarta.inject.Singleton
import net.codinux.accesslog.dataaccess.AccessLogEntryRepository

@Singleton
class AccessLogStatisticsService(
    private val repository: AccessLogEntryRepository,
) {

    fun getCountryDistribution() = repository.getCountryDistribution()

    fun getCityDistribution() = repository.getCityDistribution()

    fun getIpDistribution() = repository.getIpDistribution()

    fun getUserAgentDistribution() = repository.getUserAgentDistribution()

    fun getPathDistribution() = repository.getPathDistribution()

//    fun getStatusCodeDistribution() = repository.getStatusCodeDistribution()

}