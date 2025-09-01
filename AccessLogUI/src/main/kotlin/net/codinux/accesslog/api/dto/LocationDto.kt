package net.codinux.accesslog.api.dto

data class LocationDto(
    val city: String? = null,
    val countryIsoCode: String,
    val country: String,

    val latitude: Double? = null,
    val longitude: Double? = null,

    val subdivisionCode: String? = null,
    val subdivisionName: String? = null,

    val autonomousSystem: AutonomousSystemDto? = null,
)