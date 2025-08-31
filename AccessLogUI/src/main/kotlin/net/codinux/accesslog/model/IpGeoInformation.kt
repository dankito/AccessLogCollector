package net.codinux.accesslog.model

import net.codinux.geoip.database.Continent

data class IpGeoInformation(
    val city: String? = null,
    val country: String,
    val countryIsoCode: String,
    val continent: Continent? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
)