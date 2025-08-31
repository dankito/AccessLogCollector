package net.codinux.accesslog.dataaccess.entities

import jakarta.persistence.Embeddable

@Embeddable
class Location(
    val city: String? = null,
    val countryIsoCode: String,
    val country: String,
    val continent: String? = null,

    val latitude: Double? = null,
    val longitude: Double? = null,

    val postalCode: String? = null,

    val leastSpecificSubdivisionIsoCode: String? = null,
    val leastSpecificSubdivisionName: String? = null,
    val mostSpecificSubdivisionIsoCode: String? = null,
    val mostSpecificSubdivisionName: String? = null,

    val autonomousSystem: AutonomousSystemEntity? = null,
) {
    override fun toString() = "${city ?: "-"} ${country ?: countryIsoCode ?: "-"}"
}