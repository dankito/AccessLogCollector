package net.codinux.accesslog.service

import jakarta.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import net.codinux.accesslog.api.dto.GetDistributionsFilter
import net.codinux.accesslog.dataaccess.AccessLogEntryRepository
import net.codinux.accesslog.model.AllDistributions

@Singleton
class AccessLogStatisticsService(
    private val repository: AccessLogEntryRepository,
) {

    private val coroutineScope: CoroutineScope = CoroutineScope(Dispatchers.IO)


    fun getAllDistributions(filter: GetDistributionsFilter): AllDistributions = runBlocking(coroutineScope.coroutineContext) {
        val country = async { getCountryDistribution(filter) }
        val city = async { getCityDistribution(filter) }
        val ip = async { getIpDistribution(filter) }
        val userAgent = async { getUserAgentDistribution(filter) }
        val path = async { getPathDistribution(filter) }

        AllDistributions(country.await(), city.await(), ip.await(),
            userAgent.await(), path.await())
    }


    fun getCountryDistribution(filter: GetDistributionsFilter) = repository.getCountryDistribution(filter)

    fun getCityDistribution(filter: GetDistributionsFilter) = repository.getCityDistribution(filter)

    fun getIpDistribution(filter: GetDistributionsFilter) = repository.getIpDistribution(filter)

    fun getUserAgentDistribution(filter: GetDistributionsFilter) = repository.getUserAgentDistribution(filter)

    fun getPathDistribution(filter: GetDistributionsFilter) = repository.getPathDistribution(filter)

//    fun getStatusCodeDistribution() = repository.getStatusCodeDistribution()

}