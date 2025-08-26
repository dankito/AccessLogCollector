package net.codinux.accesslog.dataaccess.entities

import jakarta.persistence.Embeddable

@Embeddable
class Location(
    val city: String? = null,
    val countryIsoCode: String? = null,
    val country: String? = null,

    val latitude: Double? = null,
    val longitude: Double? = null,
) {
    override fun toString() = "${city ?: "-"} ${country ?: countryIsoCode ?: "-"}"
}