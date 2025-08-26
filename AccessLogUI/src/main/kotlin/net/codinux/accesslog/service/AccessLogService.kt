package net.codinux.accesslog.service

import jakarta.inject.Singleton
import jakarta.transaction.Transactional
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import net.codinux.accesslog.api.dto.AccessLogEntryDto
import net.codinux.accesslog.api.dto.AccessLogEntryFilter
import net.codinux.accesslog.dataaccess.AccessLogEntryRepository
import net.codinux.accesslog.dataaccess.AccessLogSourceRepository
import net.codinux.accesslog.dataaccess.entities.AccessLogSourceAuthentication
import net.codinux.accesslog.dataaccess.entities.AccessLogSourceEntity
import net.codinux.accesslog.dataaccess.entities.AccessLogSourceType
import net.codinux.accesslog.service.mapper.AccessLogEntryMapper
import net.codinux.accesslog.service.model.AccessLogSourceWithEntity
import net.codinux.log.logger
import net.dankito.accesslog.model.AccessLogEntry
import net.dankito.accesslog.model.GetAccessLogOptions
import net.dankito.accesslog.source.AccessLogSource
import net.dankito.accesslog.source.loki.LokiEndpoint
import net.dankito.web.client.auth.BasicAuthAuthentication

@Singleton
class AccessLogService(
    private val ipService: IpService,
    private val repository: AccessLogEntryRepository,
    private val sourceRepository: AccessLogSourceRepository,
    private val mapper: AccessLogEntryMapper,
) {

    private val coroutineScope = CoroutineScope(Dispatchers.IO)

    private val log by logger()


    fun getAccessLogs(filter: AccessLogEntryFilter): List<AccessLogEntryDto> =
        repository.find(filter).map { mapper.mapAccessLogEntryToDto(it) }


    fun readNewAccessLogsOfAllSources() = try {
        val sources = getSources()
        sources.forEach { source ->
            coroutineScope.launch {
                try {
                    val accessLogs = readAccessLogsOfSource(source.source)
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

    private fun saveAccessLogs(source: AccessLogSourceWithEntity, accessLogs: List<AccessLogEntry>) = try {
        repository.saveAll(accessLogs.map {
            val geoInformation = ipService.getGeoInformation(it.callerIpAddress)
            mapper.mapAccessLogEntry(it, geoInformation, source.entity)
        })
    } catch (e: Throwable) {
        log.error(e) { "Could not save ${accessLogs.size} access logs entries for source '$source'." }
    }


    @Transactional
    fun getSources(): List<AccessLogSourceWithEntity> {
        val sources = sourceRepository.listAll()

        return sources.map {
            AccessLogSourceWithEntity(it.name, mapper.mapSource(it), it)
        }
    }

    fun saveNewLokiAccessLogSource(lokiEndpoint: LokiEndpoint) {
        val source = AccessLogSourceEntity(
            lokiEndpoint.name, AccessLogSourceType.Loki,
            lokiEndpoint.baseUrl, lokiEndpoint.accessLogLogQL,
            (lokiEndpoint.authentication as? BasicAuthAuthentication)?.let { AccessLogSourceAuthentication(it.username, it.password) },
            lokiEndpoint.tenantId,
        )

        saveSource(source)
    }

    @Transactional
    fun saveSource(source: AccessLogSourceEntity) {
        sourceRepository.persist(source)
    }

}