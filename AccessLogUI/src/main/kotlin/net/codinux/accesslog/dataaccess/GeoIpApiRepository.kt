package net.codinux.accesslog.dataaccess

import jakarta.inject.Singleton
import net.codinux.geoip.database.ProviderGeoIpInformation
import net.codinux.geoip.rest.client.GeoIpRestApiClient
import net.dankito.web.client.WebClient
import net.dankito.web.client.WebClientResult
import org.eclipse.microprofile.config.inject.ConfigProperty

@Singleton
class GeoIpApiRepository(
    @ConfigProperty(name = "access-log.geoip.endpoint")
    apiEndpoint: String?,
    webClient: WebClient,
) {

    private val client: GeoIpRestApiClient? = apiEndpoint?.let { GeoIpRestApiClient(apiEndpoint, webClient) }


    suspend fun getBestAvailableGeoIpInformation(ipAddress: String): WebClientResult<ProviderGeoIpInformation>? =
        client?.getBestAvailableGeoIpInformation(ipAddress)

}