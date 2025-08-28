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
        val country = async { getCountryDistribution(filter) }
        val city = async { getCityDistribution(filter) }
        val ip = async { getIpDistribution(filter) }
        val userAgent = async { getUserAgentDistribution(filter) }
        val path = async { getPathDistribution(filter) }

        AllDistributions(country.await(), city.await(), ip.await(),
            userAgent.await(), path.await())
    }


    fun getCountryDistribution(filter: GetDistributionsfilter) = repository.getCountryDistribution(filter)

    fun getCityDistribution(filter: GetDistributionsfilter) = repository.getCityDistribution(filter)

    fun getIpDistribution(filter: GetDistributionsfilter) = repository.getIpDistribution(filter)

    fun getUserAgentDistribution(filter: GetDistributionsfilter) = repository.getUserAgentDistribution(filter)

    fun getPathDistribution(filter: GetDistributionsfilter) = repository.getPathDistribution(filter)

//    fun getStatusCodeDistribution() = repository.getStatusCodeDistribution()

}