package net.codinux.accesslog.service

import jakarta.inject.Singleton
import net.codinux.accesslog.model.IpGeoInformation
import net.codinux.geoip.database.geolite2.GeoLite2LocalMaxMindGeoIpDatabase
import net.codinux.geoip.database.iplocate.IPLocateLocalMaxMindGeoIpDatabase
import net.codinux.log.logger
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import kotlin.io.path.Path
import kotlin.io.path.name
import kotlin.io.path.outputStream

@Singleton
class IpService {

    private val extractionDir by lazy { Files.createTempDirectory("GeoIpDatabases") }

    private val geoLite2Database by lazy { GeoLite2LocalMaxMindGeoIpDatabase(
        getResourcePath("databases/GeoLite2-Country.mmdb"),
        getResourcePath("databases/GeoLite2-ASN.mmdb"),
        getResourcePath("databases/GeoLite2-City.mmdb"),
    ) }


    private val ipLocateDatabase by lazy { IPLocateLocalMaxMindGeoIpDatabase(
        getResourcePath("databases/ip-to-country.mmdb"),
        getResourcePath("databases/ip-to-asn.mmdb")
    ) }

    private val log by logger()


    fun getGeoInformation(ipAddress: String): IpGeoInformation? {
        return try {
            val cityResponse = geoLite2Database.lookupCity(ipAddress)
            if (cityResponse != null) {
                return IpGeoInformation(cityResponse.country.countryName, cityResponse.country.countryIsoCode, cityResponse.cityName,
                    cityResponse.location?.latitude, cityResponse.location?.longitude)
            }

            val countryResponse = geoLite2Database.lookupCountry(ipAddress)
            if (countryResponse != null) {
                return IpGeoInformation(countryResponse.countryName, countryResponse.countryIsoCode)
            }

            val ipLocateCountryResponse = ipLocateDatabase.lookupCountry(ipAddress)
            if (ipLocateCountryResponse != null) {
                return IpGeoInformation(ipLocateCountryResponse.countryName, ipLocateCountryResponse.countryIsoCode)
            }

            null
        } catch (e: Throwable) {
            log.error(e) { "Could not get GeoIP information for IP $ipAddress" }
            null
        }
    }


    private fun getResourcePath(resourceFile: String): Path {
        val url = IpService::class.java.classLoader.getResource(resourceFile)!!

        return if (url.protocol == "jar" || url.protocol == "resource") {
            val destination = extractionDir.resolve(Path(resourceFile).name)
            IpService::class.java.classLoader.getResourceAsStream(resourceFile)!!.use { inputStream ->
                destination.outputStream().use {
                    inputStream.copyTo(it)
                }
            }
            destination
        } else {
            Paths.get(url.toURI())
        }
    }

}