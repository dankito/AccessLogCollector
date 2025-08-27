package net.codinux.accesslog.service

import jakarta.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import net.codinux.accesslog.dataaccess.AccessLogEntryRepository
import net.codinux.accesslog.model.AllDistributions

@Singleton
class AccessLogStatisticsService(
    private val repository: AccessLogEntryRepository,
) {

    private val coroutineScope: CoroutineScope = CoroutineScope(Dispatchers.IO)


    fun getAllDistributions(): AllDistributions = runBlocking(coroutineScope.coroutineContext) {
        val country = async { getCountryDistribution() }
        val city = async { getCityDistribution() }
        val ip = async { getIpDistribution() }
        val userAgent = async { getUserAgentDistribution() }
        val path = async { getPathDistribution() }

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