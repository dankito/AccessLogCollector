package net.codinux.accesslog.model

import net.codinux.geoip.database.AutonomousSystem
import net.codinux.geoip.database.Continent
import net.codinux.geoip.database.Subdivision

data class IpGeoInformation(
    val city: String? = null,
    val country: String,
    val countryIsoCode: String,
    val continent: Continent? = null,

    val latitude: Double? = null,
    val longitude: Double? = null,

    val postalCode: String? = null,

    val leastSpecificSubdivision: Subdivision? = null,
    val mostSpecificSubdivision: Subdivision? = null,

    val autonomousSystem: AutonomousSystem? = null,
)