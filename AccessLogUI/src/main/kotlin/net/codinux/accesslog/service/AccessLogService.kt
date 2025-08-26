package net.codinux.accesslog.service

import jakarta.inject.Singleton
import jakarta.transaction.Transactional
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import net.codinux.accesslog.dataaccess.AccessLogEntryRepository
import net.codinux.accesslog.dataaccess.AccessLogSourceRepository
import net.codinux.accesslog.dataaccess.entities.AccessLogEntryEntity
import net.codinux.accesslog.dataaccess.entities.AccessLogSourceAuthentication
import net.codinux.accesslog.dataaccess.entities.AccessLogSourceType
import net.codinux.accesslog.model.IpGeoInformation
import net.codinux.log.logger
import net.dankito.accesslog.model.AccessLogEntry
import net.dankito.accesslog.model.GetAccessLogOptions
import net.dankito.accesslog.source.AccessLogSource

@Singleton
class AccessLogService(
    private val ipService: IpService,
    private val repository: AccessLogEntryRepository,
    private val sourceRepository: AccessLogSourceRepository,
) {

    private val coroutineScope = CoroutineScope(Dispatchers.IO)

    private val log by logger()


    fun getAccessLogs(): List<AccessLogEntryEntity> =
        repository.getAll()//.map { map(it) }


    fun readNewAccessLogsOfAllSources() = try {
        val sources = getSources()
        sources.forEach { source ->
            coroutineScope.launch {
                try {
                    val accessLogs = readAccessLogsOfSource(source)
                    saveAccessLogs(source, accessLogs)

                    log.info { "Retrieved and saved ${accessLogs.size} new access logs from source '$source'." }
                } catch (e: Throwable) {
                    log.error(e) { "Could not read access logs of source '$source'" }
                }
            }
        }
    } catch (e: Throwable) {
        log.error(e) { "Could not read access logs" }
    }

    private suspend fun readAccessLogsOfSource(source: AccessLogSource) =
        // TODO: make options configurable
        source.getAccessLogAsync(GetAccessLogOptions(true, true))

    private fun saveAccessLogs(source: AccessLogSource, accessLogs: List<AccessLogEntry>) = try {
        repository.saveAll(accessLogs.map {
            val geoInformation = ipService.getGeoInformation(it.callerIpAddress)
            map(it, geoInformation, source)
        })
    } catch (e: Throwable) {
        log.error(e) { "Could not save ${accessLogs.size} access logs entries for source '$source'." }
    }


    private fun map(entry: AccessLogEntry, geo: IpGeoInformation?, source: AccessLogSource) = AccessLogEntryEntity(
        entry.timestamp.toJavaInstant(),
        entry.callerIpAddress, entry.userAgent, entry.path, entry.statusCode,
        entry.username, entry.upstream, entry.bytesSent,
        geo?.country, geo?.countryIsoCode, geo?.city,
        geo?.latitude, geo?.longitude,
    )

    private fun map(entry: AccessLogEntryEntity) = AccessLogEntry(
        entry.timestamp.toKmpInstant(),
        entry.callerIpAddress, entry.userAgent, entry.path, entry.statusCode,
        entry.username, entry.username, entry.bytesSent
    )


    @Transactional
    fun getSources(): List<AccessLogSource> {
        val sources = sourceRepository.listAll()

        return sources.map { mapSource(it) }
    }

    private fun mapSource(source: net.codinux.accesslog.dataaccess.entities.AccessLogSource): AccessLogSource = when (source.type) {
        AccessLogSourceType.Loki -> LokiAccessLogSource(LokiEndpoint(
            source.name, source.sourceUrl, source.filter!!,
            mapSourceAuthentication(source),
            source.lokiTenantId,
        ))
    }

    private fun mapSourceAuthentication(source: net.codinux.accesslog.dataaccess.entities.AccessLogSource): BasicAuthAuthentication? =
        source.authentication?.let {
            if (it.basicAuthUsername != null && it.basicAuthPassword != null) {
                BasicAuthAuthentication(it.basicAuthUsername!!, it.basicAuthPassword!!)
            } else {
                null
            }
        }

    fun saveNewLokiAccessLogSource(lokiEndpoint: LokiEndpoint) {
        val source = net.codinux.accesslog.dataaccess.entities.AccessLogSource(
            lokiEndpoint.name, AccessLogSourceType.Loki,
            lokiEndpoint.baseUrl, lokiEndpoint.accessLogLogQL,
            (lokiEndpoint.authentication as? BasicAuthAuthentication)?.let { AccessLogSourceAuthentication(it.username, it.password) },
            lokiEndpoint.tenantId,
        )

        saveSource(source)
    }

    @Transactional
    fun saveSource(source: net.codinux.accesslog.dataaccess.entities.AccessLogSource) {
        sourceRepository.persist(source)
    }

}