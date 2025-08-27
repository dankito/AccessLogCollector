package net.codinux.accesslog.service

import jakarta.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import net.codinux.accesslog.api.dto.GetDistributionsfilter
import net.codinux.accesslog.dataaccess.AccessLogEntryRepository
import net.codinux.accesslog.model.AllDistributions

@Singleton
class AccessLogStatisticsService(
    private val repository: AccessLogEntryRepository,
) {

    private val coroutineScope: CoroutineScope = CoroutineScope(Dispatchers.IO)


    fun getAllDistributions(filter: GetDistributionsfilter): AllDistributions = runBlocking(coroutineScope.coroutineContext) {
        val country = async { getCountryDistribution().take(filter.top) }
        val city = async { getCityDistribution().take(filter.top) }
        val ip = async { getIpDistribution().take(filter.top) }
        val userAgent = async { getUserAgentDistribution().take(filter.top) }
        val path = async { getPathDistribution().take(filter.top) }

        AllDistributions(country.await(), city.await(), ip.await(),
            userAgent.await(), path.await())
    }


    fun getCountryDistribution() = repository.getCountryDistribution()

    fun getCityDistribution() = repository.getCityDistribution()

    fun getIpDistribution() = repository.getIpDistribution()

    fun getUserAgentDistribution() = repository.getUserAgentDistribution()

    fun getPathDistribution() = repository.getPathDistribution()

//    fun getStatusCodeDistribution() = repository.getStatusCodeDistribution()

}