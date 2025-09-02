package net.codinux.accesslog.api.dto

import io.quarkus.runtime.annotations.RegisterForReflection
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.ws.rs.QueryParam
import org.eclipse.microprofile.openapi.annotations.media.Schema
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter
import org.jboss.resteasy.reactive.Separator
import java.time.Instant

// JAX-RS @BeanParam fields have to be mutable, therefore var instead of val, otherwise call to method fails.
@RegisterForReflection
data class AccessLogEntryFilter(
    @field:QueryParam("page")
    @field:Min(0)
    @field:Schema(description = "Page number (0-based)", minimum = "0", defaultValue = "0")
    var page: Int = 0,

    @field:QueryParam("pageSize")
    @field:Min(1)
    @field:Max(5000)
    @field:Schema(description = "Number of results per page", minimum = "1", maximum = "5000", defaultValue = "100")
    var pageSize: Int = DefaultPageSize,


    @field:QueryParam("from")
    @field:Schema(description = "The minimum timestamp access logs entries may have")
    var fromTime: Instant? = null,


    @field:QueryParam("matchIp")
    @field:Separator(",")
    @field:Parameter(description = "IPs to include", required = false, allowEmptyValue = true,)
    var ipsToMatch: List<String> = emptyList(),

    @field:QueryParam("matchCountry")
    @field:Separator(",")
    @field:Parameter(description = "Countries to include", required = false, allowEmptyValue = true)
    var countriesToMatch: List<String> = emptyList(),

    @field:QueryParam("matchCity")
    @field:Separator(",")
    @field:Parameter(description = "Cities to include", required = false, allowEmptyValue = true)
    var citiesToMatch: List<String> = emptyList(),

    @field:QueryParam("matchPath")
    @field:Separator(",")
    @field:Parameter(description = "Paths to include", required = false, allowEmptyValue = true)
    var pathsToMatch: List<String> = emptyList(),

    @field:QueryParam("matchNamespace")
    @field:Separator(",")
    @field:Parameter(description = "Namespaces to include", required = false, allowEmptyValue = true)
    var namespacesToMatch: List<String> = emptyList(),

    @field:QueryParam("matchService")
    @field:Separator(",")
    @field:Parameter(description = "Service names to include", required = false, allowEmptyValue = true)
    var servicesNamesToMatch: List<String> = emptyList(),

    @field:QueryParam("matchDomain")
    @field:Separator(",")
    @field:Parameter(description = "Requested domains to include", required = false, allowEmptyValue = true)
    var requestedDomainsToMatch: List<String> = emptyList(),

    @field:QueryParam("matchAutonomousSystem")
    @field:Separator(",")
    @field:Parameter(description = "Autonomous systems to include", required = false, allowEmptyValue = true)
    var autonomousSystemToMatch: List<String> = emptyList(),


    @field:QueryParam("excludeIp")
    @field:Separator(",")
    @field:Parameter(description = "IPs to exclude", required = false, allowEmptyValue = true)
    var excludedIps: List<String> = emptyList(),

    @field:QueryParam("excludeCountry")
    @field:Separator(",")
    @field:Parameter(description = "Countries to exclude", required = false, allowEmptyValue = true)
    var excludedCountries: List<String> = emptyList(),

    @field:QueryParam("excludeCity")
    @field:Separator(",")
    @field:Parameter(description = "Cities to exclude", required = false, allowEmptyValue = true)
    var excludedCities: List<String> = emptyList(),

    @field:QueryParam("excludePath")
    @field:Separator(",")
    @field:Parameter(description = "Paths to exclude", required = false, allowEmptyValue = true)
    var excludedPaths: List<String> = emptyList(),

    @field:QueryParam("excludeNamespace")
    @field:Separator(",")
    @field:Parameter(description = "Namespaces to exclude", required = false, allowEmptyValue = true)
    var excludedNamespaces: List<String> = emptyList(),

    @field:QueryParam("excludeService")
    @field:Separator(",")
    @field:Parameter(description = "Service names to exclude", required = false, allowEmptyValue = true)
    var excludedServicesNames: List<String> = emptyList(),

    @field:QueryParam("excludeDomain")
    @field:Separator(",")
    @field:Parameter(description = "Requested domains to exclude", required = false, allowEmptyValue = true)
    var excludedRequestedDomains: List<String> = emptyList(),

    @field:QueryParam("excludeAutonomousSystem")
    @field:Separator(",")
    @field:Parameter(description = "Autonomous systems to exclude", required = false, allowEmptyValue = true)
    var excludedAutonomousSystem: List<String> = emptyList(),


    @field:QueryParam("filterUserAgent")
    var userAgentFilter: String? = null,

    @field:QueryParam("excludeUserAgent")
    var excludeUserAgentFilter: String? = null,
) {
    companion object {
        const val DefaultPageSize = 100
    }

    override fun toString() = "Page $page of size $pageSize"
}