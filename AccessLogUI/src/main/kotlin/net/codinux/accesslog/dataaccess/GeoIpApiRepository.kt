package net.codinux.accesslog.dataaccess

import io.quarkus.cache.CacheKey
import io.quarkus.cache.CacheResult
import jakarta.inject.Singleton
import kotlinx.coroutines.runBlocking
import net.codinux.geoip.database.ProviderGeoIpInformation
import net.codinux.geoip.rest.client.GeoIpRestApiClient
import net.dankito.web.client.WebClient
import net.dankito.web.client.WebClientResult
import org.eclipse.microprofile.config.inject.ConfigProperty

@Singleton
open class GeoIpApiRepository(
    @ConfigProperty(name = "access-log.geoip.endpoint")
    apiEndpoint: String?,
    webClient: WebClient,
) {

    private val client: GeoIpRestApiClient? = apiEndpoint?.let { GeoIpRestApiClient(apiEndpoint, webClient) }


    @CacheResult(cacheName = "geoip")
    open fun getBestAvailableGeoIpInformation(@CacheKey ipAddress: String): WebClientResult<ProviderGeoIpInformation>? = runBlocking {
        client?.getBestAvailableGeoIpInformation(ipAddress)
    }

}