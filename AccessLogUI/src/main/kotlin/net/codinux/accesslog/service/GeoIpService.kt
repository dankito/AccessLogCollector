package net.codinux.accesslog.service

import jakarta.inject.Singleton
import net.codinux.accesslog.dataaccess.GeoIpApiRepository
import net.codinux.accesslog.model.IpGeoInformation
import net.codinux.log.logger

@Singleton
class GeoIpService(
    private val repository: GeoIpApiRepository
) {

    private var warningApiEndpointNotSetLogged = false

    private val log by logger()


    suspend fun getGeoInformation(ipAddress: String): IpGeoInformation? {
        val result = repository.getBestAvailableGeoIpInformation(ipAddress)
            ?.mapBodyOnSuccess { geoIp ->
                val city = geoIp.city
                val country = geoIp.country ?: city?.country

                if (country != null) {
                    IpGeoInformation(city?.name, country.name, country.isoCode,
                        country.continent,
                        city?.location?.latitude, city?.location?.longitude,
                        city?.postalCode, city?.firstLevelSubdivision, city?.secondLevelSubdivision,
                        geoIp.asn)
                } else {
                    null
                }
            }

        if (result == null) {
            if (warningApiEndpointNotSetLogged == false) {
                warningApiEndpointNotSetLogged = true
                log.warn { "Could not call GeoIP REST API. Did you set config property access-log.geoip.endpoint?" }
            }
        } else if (result.successful == false) {
            log.error(result.error) { "Could not get GeoIP information for IP $ipAddress" }
        }

        return result?.body
    }

}