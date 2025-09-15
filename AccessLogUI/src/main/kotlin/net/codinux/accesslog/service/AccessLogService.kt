package net.codinux.accesslog.service

import io.quarkus.runtime.ShutdownEvent
import io.quarkus.runtime.Startup
import jakarta.annotation.PostConstruct
import jakarta.enterprise.event.Observes
import jakarta.inject.Singleton
import jakarta.transaction.Transactional
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import net.codinux.accesslog.api.dto.AccessLogEntryDto
import net.codinux.accesslog.api.dto.AccessLogEntryFilter
import net.codinux.accesslog.dataaccess.AccessLogEntryRepository
import net.codinux.accesslog.dataaccess.entities.AccessLogEntryEntity
import net.codinux.accesslog.service.mapper.AccessLogEntryMapper
import net.codinux.accesslog.service.mapper.AccessLogFilterParser
import net.codinux.accesslog.service.model.AccessLogSourceWithEntity
import net.codinux.log.logger
import net.dankito.accesslog.model.GetAccessLogEntriesResult
import net.dankito.accesslog.model.GetAccessLogOptions
import net.dankito.accesslog.source.AccessLogSourceWithContinuousRetrieval
import net.dankito.accesslog.source.ContinuouslyRetrievingSource
import net.dankito.datetime.toKmpInstant
import net.dankito.web.client.WebClient
import java.time.Instant
import java.util.concurrent.CopyOnWriteArrayList

@Startup
@Singleton
class AccessLogService(
    private val geoIpService: GeoIpService,
    private val sourceService: AccessLogSourceService,
    private val repository: AccessLogEntryRepository,
    private val filterParser: AccessLogFilterParser,
    private val mapper: AccessLogEntryMapper,
    private val webClient: WebClient,
) {

    private val continuouslyRetrievingSources = CopyOnWriteArrayList<ContinuouslyRetrievingSource>()

    private val accessLogsRetrievedListeners = CopyOnWriteArrayList<(GetAccessLogEntriesResult) -> Unit>()

    private val coroutineScope = CoroutineScope(Dispatchers.IO)

    private val log by logger()


    @PostConstruct
    fun init() {
        readNewAccessLogsOfAllSources()
    }

    internal fun onStop(@Observes event: ShutdownEvent) {
        continuouslyRetrievingSources.forEach {
            it.stop("Shutting down application")
        }
        log.info { "Closed ${continuouslyRetrievingSources.size} WebSocket(s)." }
    }

    fun addAccessLogsRetrievedListener(listener: (GetAccessLogEntriesResult) -> Unit) =
        accessLogsRetrievedListeners.add(listener)


    fun getAccessLogs(filter: String, page: Int? = null, pageSize: Int? = null, fromTime: Instant? = null): List<AccessLogEntryDto> =
        getAccessLogs(filterParser.parse(filter, page, pageSize, fromTime))

    fun getAccessLogs(filter: AccessLogEntryFilter): List<AccessLogEntryDto> =
        repository.find(filter).map { mapper.mapAccessLogEntryToDto(it) }


    fun readNewAccessLogsOfAllSources() = try {
        val sources = getSources()
        sources.forEach { source ->
            coroutineScope.launch {
                readNewAccessLogsOfSource(source)
            }
        }
    } catch (e: Throwable) {
        log.error(e) { "Could not read access logs" }
    }

    private suspend fun readNewAccessLogsOfSource(source: AccessLogSourceWithEntity) {
        try {
            val result = readNewAccessLogsOfSourceOneShot(source)
            if (result.successful) {
                log.info { "Saving ${result.accessLogEntries.size} access logs from source '$source' ..." }

                saveRetrievedDataAndNotifyListener(source, result)

                log.info { "Retrieved and saved ${result.accessLogEntries.size} new access logs from source '$source' up to ${result.endTimestamp ?: result.endId}." } // log after transactional saveRetrievedData() ended

                if (source.source is AccessLogSourceWithContinuousRetrieval) {
                    val options = GetAccessLogOptions(result.endTimestamp, result.endId)
                    continuouslyRetrieveAccessLogs(source.source, source, options)
                }
            }
        } catch (e: Throwable) {
            log.error(e) { "Could not read and save access logs of source '$source'" }
        }
    }

    private suspend fun readNewAccessLogsOfSourceOneShot(source: AccessLogSourceWithEntity): GetAccessLogEntriesResult =
        source.source.getAccessLogAsync(GetAccessLogOptions(
            source.entity.lastRetrievedEntryTimestamp?.toKmpInstant(), source.entity.lastRetrievedEntryId))

    private fun continuouslyRetrieveAccessLogs(sourceWithContinuousRetrieval: AccessLogSourceWithContinuousRetrieval, source: AccessLogSourceWithEntity, options: GetAccessLogOptions) {
        log.info { "Continuously retrieving access logs for '$source' from ${options.lastRetrievedEntryTimestamp ?: options.lastRetrievedEntryId}." }

        sourceWithContinuousRetrieval.getAccessLogsContinuously(options) { chunk ->
            if (chunk.successful && chunk.accessLogEntries.isNotEmpty()) {
                saveRetrievedDataAndNotifyListener(source, chunk)
            }
        }?.let { continuouslyRetrievingSources.add(it) }
    }

    internal fun saveRetrievedDataAndNotifyListener(source: AccessLogSourceWithEntity, result: GetAccessLogEntriesResult) {
        val accessLogs = result.accessLogEntries.map {
            val geoInformation = runBlocking { geoIpService.getGeoInformation(it.clientIpOrDomain) }
            mapper.mapAccessLogEntry(it, geoInformation, source.entity)
        }

        saveRetrievedData(source, result, accessLogs)

        accessLogsRetrievedListeners.toList().forEach { it(result) }
    }

    @Transactional
    internal fun saveRetrievedData(source: AccessLogSourceWithEntity, result: GetAccessLogEntriesResult, accessLogs: List<AccessLogEntryEntity>) {
        repository.saveAll(accessLogs)
        sourceService.updateLastRetrievedEntryData(source.entity, result)
    }


    @Transactional
    fun getSources(): List<AccessLogSourceWithEntity> {
        val sources = sourceService.getSources()

        return sources.map {
            AccessLogSourceWithEntity(it.name, mapper.mapSource(it, webClient), it)
        }
    }

}