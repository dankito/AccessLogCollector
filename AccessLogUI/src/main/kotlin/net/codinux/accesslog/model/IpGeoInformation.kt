package net.codinux.accesslog.model

data class IpGeoInformation(
    val country: String,
    val countryIsoCode: String,
    val city: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
)