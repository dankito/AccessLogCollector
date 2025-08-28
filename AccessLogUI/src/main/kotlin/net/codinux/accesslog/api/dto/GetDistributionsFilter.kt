package net.codinux.accesslog.api.dto

import io.quarkus.runtime.annotations.RegisterForReflection
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.ws.rs.QueryParam
import org.eclipse.microprofile.openapi.annotations.media.Schema
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter
import org.jboss.resteasy.reactive.Separator

@RegisterForReflection
class GetDistributionsFilter(
    @field:QueryParam("excludeIP")
    @field:Separator(",")
    @field:Parameter(
        description = "IPs to exclude",
        required = false,
        allowEmptyValue = true,
    )
    var excludedIPs: List<String> = emptyList(),

    @field:QueryParam("excludeCountry")
    @field:Separator(",")
    @field:Parameter(
        description = "Countries to exclude",
        required = false,
        allowEmptyValue = true,
        explode = org.eclipse.microprofile.openapi.annotations.enums.Explode.TRUE
    )
    var excludedCountries: List<String> = emptyList(),

    @field:QueryParam("excludeCity")
    @field:Separator(",")
    @field:Parameter(
        description = "Cities to exclude",
        required = false,
        allowEmptyValue = true,
        explode = org.eclipse.microprofile.openapi.annotations.enums.Explode.TRUE
    )
    var excludedCities: List<String> = emptyList(),

    @field:QueryParam("filterUserAgent")
    var userAgentFilter: String? = null,

    @field:QueryParam("top")
    @field:Min(1)
    @field:Max(1000)
    @field:Schema(description = "Return at maximum n values per distribution", minimum = "1", defaultValue = "10", maximum = "1000")
    var top: Int = 10,
) {
    override fun toString() = "top=$top, excludedIPs=$excludedIPs, excludedCountries=$excludedCountries, excludedCities=$excludedCities, userAgentFilter=$userAgentFilter"
}