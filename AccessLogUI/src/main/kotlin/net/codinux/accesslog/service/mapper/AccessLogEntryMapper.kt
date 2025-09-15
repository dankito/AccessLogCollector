package net.codinux.accesslog.service.mapper

import jakarta.inject.Singleton
import net.codinux.accesslog.api.dto.AccessLogEntryDto
import net.codinux.accesslog.api.dto.AutonomousSystemDto
import net.codinux.accesslog.api.dto.LocationDto
import net.codinux.accesslog.api.dto.UpstreamDto
import net.codinux.accesslog.dataaccess.entities.AccessLogEntryEntity
import net.codinux.accesslog.dataaccess.entities.AccessLogSourceEntity
import net.codinux.accesslog.dataaccess.entities.AccessLogSourceType
import net.codinux.accesslog.dataaccess.entities.AutonomousSystemEntity
import net.codinux.accesslog.dataaccess.entities.Location
import net.codinux.accesslog.dataaccess.entities.UpstreamEntity
import net.codinux.accesslog.model.IpGeoInformation
import net.codinux.geoip.database.AutonomousSystem
import net.dankito.accesslog.model.AccessLogEntry
import net.dankito.accesslog.model.UpstreamInfo
import net.dankito.accesslog.source.AccessLogSource
import net.dankito.accesslog.source.loki.LokiAccessLogSource
import net.dankito.accesslog.source.loki.LokiSourceConfig
import net.dankito.datetime.toJavaInstant
import net.dankito.web.client.WebClient
import net.dankito.web.client.auth.BasicAuthAuthentication

@Singleton
class AccessLogEntryMapper {

    fun mapAccessLogEntry(entry: AccessLogEntry, geo: IpGeoInformation?, source: AccessLogSourceEntity) = AccessLogEntryEntity(
        entry.timestamp.toJavaInstant(),
        entry.clientIpOrDomain, entry.userAgent,
        entry.httpMethod, entry.requestedPath, entry.httpVersion,
        entry.httpReferer,
        entry.basicAuthUsername, entry.requestedDomain,
        entry.requestLength, entry.requestDuration?.inWholeMicroseconds?.toInt(), entry.requestId,
        mapUpstream(entry.upstream),
        entry.responseStatusCode, entry.responseBodyBytes,
        mapLocation(geo),
        source,
    )

    private fun mapUpstream(upstream: UpstreamInfo?): UpstreamEntity? = upstream?.let { UpstreamEntity(
        it.upstreamName, it.alternativeUpstreamName,
        it.upstreamAddress,
        it.upstreamResponseStatusCode, it.upstreamResponseBytes, it.upstreamResponseDuration?.inWholeMicroseconds?.toInt(),
        it.ingressNamespace, it.serviceName, it.servicePort
    ) }

    private fun mapLocation(geo: IpGeoInformation?): Location? = geo?.let { Location(
        geo.city, geo.countryIsoCode, geo.country, geo.continent?.name,
        geo.latitude, geo.longitude,
        geo.postalCode,
        geo.leastSpecificSubdivision?.isoCode, geo.leastSpecificSubdivision?.name,
        geo.mostSpecificSubdivision?.isoCode, geo.mostSpecificSubdivision?.name,
        mapAutonomousSystemEntity(geo.autonomousSystem),
    ) }

    private fun mapAutonomousSystemEntity(autonomousSystem: AutonomousSystem?): AutonomousSystemEntity? = autonomousSystem?.let {
        AutonomousSystemEntity(it.autonomousSystemNumber, it.name, it.organization, it.domain)
    }


    fun mapAccessLogEntryToDto(entry: AccessLogEntryEntity) = AccessLogEntryDto(
        entry.timestamp,
        entry.clientIpOrDomain, entry.userAgent,
        entry.httpMethod, entry.requestedPath,
        entry.username, entry.requestedDomain,
//        entry.requestLength, entry.requestDurationMicroseconds, entry.requestId,
        UpstreamDto(entry.upstream?.upstreamIngressNamespace, entry.upstream?.upstreamServiceName),
        entry.responseStatusCode, entry.responseBodyBytes,
        mapLocationToDto(entry.location),
        entry.source.name, entry.source.type,
    )

    private fun mapLocationToDto(location: Location?): LocationDto? = location?.let {
        LocationDto(it.city, it.countryIsoCode, it.country, it.latitude, it.longitude,
            mapSubdivisionCode(it), mapSubdivisionName(it),
            mapAutonomousSystem(it.autonomousSystem),
        )
    }

    private fun mapSubdivisionCode(location: Location): String? = location.leastSpecificSubdivisionIsoCode?.let { leastSpecific ->
        if (location.mostSpecificSubdivisionIsoCode == null || leastSpecific == location.mostSpecificSubdivisionIsoCode) {
            leastSpecific
        } else {
            "$leastSpecific-${location.mostSpecificSubdivisionIsoCode}"
        }
    }

    private fun mapSubdivisionName(location: Location): String? = location.leastSpecificSubdivisionName?.let { leastSpecific ->
        if (location.mostSpecificSubdivisionName == null || leastSpecific == location.mostSpecificSubdivisionName) {
            leastSpecific
        } else {
            "$leastSpecific, ${location.mostSpecificSubdivisionName}"
        }
    }

    private fun mapAutonomousSystem(autonomousSystem: AutonomousSystemEntity?): AutonomousSystemDto? = autonomousSystem?.let {
        AutonomousSystemDto(it.name, it.organization, it.domain)
    }


    fun mapSource(source: AccessLogSourceEntity, webClient: WebClient): AccessLogSource = when (source.type) {
        AccessLogSourceType.Loki -> LokiAccessLogSource(LokiSourceConfig(
            source.name, source.sourceUrl, source.filter!!,
            source.accessLogFormat, source.isInCriLogFormat, source.containsKlogLogLines,
            mapSourceAuthentication(source),
            source.lokiTenantId,
            source.fromTime, source.toTime,
        ), webClient)
    }

    private fun mapSourceAuthentication(source: AccessLogSourceEntity): BasicAuthAuthentication? =
        source.authentication?.let {
            if (it.basicAuthUsername != null && it.basicAuthPassword != null) {
                BasicAuthAuthentication(it.basicAuthUsername!!, it.basicAuthPassword!!)
            } else {
                null
            }
        }

}