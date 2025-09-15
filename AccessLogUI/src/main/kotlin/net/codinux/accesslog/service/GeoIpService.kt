package net.codinux.accesslog.service

import jakarta.inject.Singleton
import net.codinux.accesslog.model.IpGeoInformation
import net.codinux.geoip.database.Continent
import net.codinux.geoip.database.LookupResult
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
class GeoIpService {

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
            val autonomousSystem = (ipLocateDatabase.lookupAsn(ipAddress).takeIf { it is LookupResult.Success }
                ?: geoLite2Database.lookupAsn(ipAddress)).valueOrNull

            val city = geoLite2Database.lookupCity(ipAddress).valueOrNull
            if (city != null) {
                return IpGeoInformation(city.name, city.country.name, city.country.isoCode,
                    lookupMissingGeoLite2Continent(city.country.continent,ipAddress),
                    city.location?.latitude, city.location?.longitude,
                    city.postalCode, city.firstLevelSubdivision, city.secondLevelSubdivision,
                    autonomousSystem)
            }

            val country = geoLite2Database.lookupCountry(ipAddress).valueOrNull
            if (country != null) {
                return IpGeoInformation(null, country.name, country.isoCode,
                    lookupMissingGeoLite2Continent(country.continent, ipAddress), autonomousSystem = autonomousSystem)
            }

            val ipLocateCountry = ipLocateDatabase.lookupCountry(ipAddress).valueOrNull
            if (ipLocateCountry != null) {
                return IpGeoInformation(null, ipLocateCountry.name, ipLocateCountry.isoCode, ipLocateCountry.continent,
                    autonomousSystem = autonomousSystem)
            }

            null
        } catch (e: Throwable) {
            log.error(e) { "Could not get GeoIP information for IP $ipAddress" }
            null
        }
    }

    private fun lookupMissingGeoLite2Continent(continent: Continent?, ipAddress: String): Continent? =
        continent ?: ipLocateDatabase.lookupCountry(ipAddress).valueOrNull?.continent


    private fun getResourcePath(resourceFile: String): Path {
        val url = GeoIpService::class.java.classLoader.getResource(resourceFile)!!

        return if (url.protocol == "jar" || url.protocol == "resource") {
            val destination = extractionDir.resolve(Path(resourceFile).name)
            GeoIpService::class.java.classLoader.getResourceAsStream(resourceFile)!!.use { inputStream ->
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